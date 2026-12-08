package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import com.pedropathing.follower.Follower;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.utils.commands.GamepadController;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.paths.Path;

import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.ivy.Command;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;

import static com.pedropathing.ivy.commands.Commands.*;

@Autonomous
public class MainAuto extends OpMode {
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private Pose startPose = poseFactory.of(RobotConstants.PARK_POSE.x(), RobotConstants.PARK_POSE.y(), Math.toDegrees(RobotConstants.PARK_POSE.heading()));
    private final Pose shootPose_Upper = poseFactory.of(58, 118, -90);
    private final Pose shootPose_Lower = poseFactory.of(58, 23, 90);
    private Pose shootPose = shootPose_Upper;
    private Pose endPose = poseFactory.of(RobotConstants.PARK_POSE.x(), RobotConstants.PARK_POSE.y(), Math.toDegrees(RobotConstants.PARK_POSE.heading()));
    private final Pose midPose = poseFactory.of(8.5, 70.75, 0);

    private final Pose midPoseLowerControlPoint = poseFactory.of(13.4364, 26.6457, 0);
    private final Pose midPoseUpperControlPoint = poseFactory.of(11.3218, 118.2771, 0);

    private final Pose pickupPos1 = poseFactory.of(24, 7, 180);
    private final Pose pickupPos2 = poseFactory.of(9, 7, 180);

    double pickup1ToPickup2_Delay = 1000;
    double shootingTime = 2000;

    double intakeOnDelay = 200;

    public Robot robot;
    GamepadController gamepadController;


    private Path startToShootPath() {
        return line(startPose, shootPose).linear(startPose, shootPose);
    }

    private Path startToMidPath(boolean isUpper) {
        return curve(startPose, (isUpper ? midPoseUpperControlPoint : midPoseLowerControlPoint), midPose).linear(startPose, midPose);
    }

    private Path midToShootPath(boolean isUpper) {
        return curve(midPose, (isUpper ? midPoseUpperControlPoint : midPoseLowerControlPoint), shootPose).linear(midPose, shootPose);
    }

    private Path shootToMidPath(boolean isUpper) {
        return curve(shootPose, (isUpper ? midPoseUpperControlPoint : midPoseLowerControlPoint), midPose).linear(shootPose, midPose);
    }
    private Path midToEndPath(boolean isUpper) {
        return curve(midPose, (isUpper ? midPoseUpperControlPoint : midPoseLowerControlPoint), endPose).linear(midPose, endPose);
    }


    private Path shootToEndPath() {
        return line(shootPose, endPose).linear(shootPose, endPose);
    }

    private Path startToEndPath() {
        return line(startPose, endPose).linear(startPose, endPose);
    }

    private Path shootToPickup1Path() { return line(shootPose, pickupPos1).linear(shootPose, pickupPos1); }
    private Path midToPickup1Path() {
        return curve(midPose, (midPoseLowerControlPoint), pickupPos1).linear(midPose, pickupPos1);
    }

    private Path pickup1ToPickup2Path() { return line(pickupPos1, pickupPos2).linear(pickupPos1, pickupPos2); }
    private Path pickup2ToShoot() { return line(pickupPos2, shootPose).linear(pickupPos2, shootPose); }
    private Path pickup2ToMidPath() { return curve(pickupPos2, (midPoseLowerControlPoint), midPose).linear(pickupPos2, midPose); }





    private Command shootRoutine() {
        return sequential(

                instant(() -> {
                    robot.isOuttakeActive = true;
                    robot.isIntakeActive = true;
                }),

                waitMs(shootingTime),

                instant(() -> {
                    robot.isOuttakeActive = false;
                    robot.isIntakeActive = false;
                })

        );
    }


    private Command followShootToEndPath() {
        return conditional (
                () -> ((samePose(shootPose, shootPose_Lower) && !samePose(endPose, RobotConstants.IN_FRONT_OF_HIVE_POSE)) || (samePose(shootPose, shootPose_Upper) && samePose(endPose, RobotConstants.IN_FRONT_OF_HIVE_POSE))),

                sequential(
                    follow(follower, shootToMidPath(shootPose.y() > 70.75)),
                    waitMs(200),
                    follow(follower, midToEndPath(endPose.y() > 70.75))
                ),

                follow(follower, shootToEndPath())
        );
    }





    private Command followPickupPath() {
        return sequential(
            conditional(
                () -> (samePose(shootPose, shootPose_Lower)),

                // TRUE: Is bottom half of field
                follow(follower, shootToPickup1Path()),

                // FALSE: Is top half of field
                sequential(
                        follow(follower, shootToMidPath(true)),
                        follow(follower, midToPickup1Path())
                )
            ),

            instant(() -> robot.isIntakeActive = true),

            waitMs(intakeOnDelay),

            follow(follower, pickup1ToPickup2Path()),

            waitMs(pickup1ToPickup2_Delay),

            instant(() -> robot.isIntakeActive = false),

            conditional(
                () -> (samePose(shootPose, shootPose_Lower)),

                // TRUE: Is bottom half of field
                follow(follower, pickup2ToShoot()),

                // FALSE: Is top half of field
                sequential(
                        follow(follower, pickup2ToMidPath()),
                        follow(follower, midToShootPath(true))
                )
            )

        );
    }


    private Command autoRoutine() {
        return conditional(
                () -> (robot.autonomousPollenShot == 0),

                // TRUE: Shoot 0 pollen
                conditional (
                        () -> ((samePose(startPose, RobotConstants.IN_FRONT_OF_HIVE_POSE) && !samePose(endPose, RobotConstants.IN_FRONT_OF_HIVE_POSE)) || (!samePose(startPose, RobotConstants.IN_FRONT_OF_HIVE_POSE) && samePose(endPose, RobotConstants.IN_FRONT_OF_HIVE_POSE))),

                        sequential(
                                follow(follower, startToMidPath(startPose.y() > 70.75)),
                                waitMs(200),
                                follow(follower, midToEndPath(endPose.y() > 70.75))
                        ),

                        follow(follower, startToEndPath())
                ),


                // FALSE: Shoot nonzero amount
                conditional(
                        () -> robot.autonomousWillShootAtCloseHive,

                        // TRUE: Shoot at the close side
                        sequential(
                                follow(follower, startToShootPath()),
                                shootRoutine(),
                                conditional(
                                        () -> (robot.autonomousPollenShot == 8),

                                        // TRUE: 8 ball auto
                                        sequential(
                                                followPickupPath(),
                                                shootRoutine(),
                                                followShootToEndPath()
                                        ),


                                        // FALSE: 4 ball auto
                                        followShootToEndPath()
                                )
                        ),


                        // FALSE: Go to the far side
                        sequential(
                                follow(follower, startToMidPath(startPose.y() > 70.75)),
                                follow(follower, midToShootPath(shootPose.y() > 70.75)),
                                shootRoutine(),
                                conditional(
                                        () -> (robot.autonomousPollenShot == 8),

                                        // TRUE: 8 ball auto
                                        sequential(
                                                followPickupPath(),
                                                shootRoutine(),
                                                followShootToEndPath()
                                        ),


                                        // FALSE: 4 ball auto
                                        followShootToEndPath()
                                )
                        )
                )
        );
    }


    @Override
    public void init() {
        Scheduler.reset();

        robot = new Robot(hardwareMap, telemetry);
        gamepadController = new GamepadController(gamepad1, gamepad2);

        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        follower.update();
    }


    @Override
    public void init_loop() {
        robot.RunMenu(gamepadController, true);

        Pose selectedStartPose = robot.startPose;

        if (selectedStartPose != null &&
                (selectedStartPose.x() != startPose.x() ||
                        selectedStartPose.y() != startPose.y() ||
                        selectedStartPose.heading() != startPose.heading())) {

            startPose = selectedStartPose;
            follower.setPose(startPose);
        }




        if (robot.autonomousWillShootAtCloseHive && robot.startingPosition.equals(Robot.StartingPosition.IN_FRONT_OF_HIVE)) {
            shootPose = shootPose_Lower;
        } else if (!robot.autonomousWillShootAtCloseHive && robot.startingPosition.equals(Robot.StartingPosition.IN_FRONT_OF_HIVE)) {
            shootPose = shootPose_Upper;
        } else if (robot.autonomousWillShootAtCloseHive && !robot.startingPosition.equals(Robot.StartingPosition.IN_FRONT_OF_HIVE)) {
            shootPose = shootPose_Upper;
        } else if (!robot.autonomousWillShootAtCloseHive && !robot.startingPosition.equals(Robot.StartingPosition.IN_FRONT_OF_HIVE)) {
            shootPose = shootPose_Lower;
        }


        Pose selectedEndPose = robot.autonomousEndPose;

        if (selectedEndPose != null &&
                (selectedEndPose.x() != endPose.x() ||
                        selectedEndPose.y() != endPose.y() ||
                        selectedEndPose.heading() != endPose.heading())) {

            endPose = selectedEndPose;
        }

    }


    @Override
    public void start() {
        schedule(autoRoutine());
    }


    @Override
    public void loop() {
        follower.update();

        robot.runRobot(gamepadController, true);

        Scheduler.execute();

        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading",
                Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());

        telemetry.update();
    }

    private boolean samePose(Pose a, Pose b) {
        if (a == null || b == null) return false;

        return Math.abs(a.x() - b.x()) < 0.01 &&
                Math.abs(a.y() - b.y()) < 0.01 &&
                Math.abs(a.heading() - b.heading()) < 0.01;
    }
}