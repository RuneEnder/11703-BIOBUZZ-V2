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
    private Pose endPose = poseFactory.of(RobotConstants.PARK_POSE.x(), RobotConstants.PARK_POSE.y(), Math.toDegrees(RobotConstants.PARK_POSE.heading()));
    private final Pose midPose = poseFactory.of(8.5, 70.75, 0);

    private final Pose midPoseLowerControlPoint = poseFactory.of(13.4364, 26.6457, 0);
    private final Pose midPoseUpperControlPoint = poseFactory.of(11.3218, 118.2771, 0);

    private final Pose gardenPos1 = poseFactory.of(24, 7, 180);
    private final Pose gardenPos2 = poseFactory.of(9, 7, 180);
    private final Pose flowerPosNorth = poseFactory.of(16.2,46.66667,180);
    private final Pose flowerPosWest = poseFactory.of(46.66667,125.75,90);



    double garden1ToGarden2Delay = 1000;
    double shootingTime = 2000;
    double intakeOnDelay = 200;

    public Robot robot;
    GamepadController gamepadController;


    private Path startToMidPath(boolean isUpper) {
        return curve(startPose, (isUpper ? midPoseUpperControlPoint : midPoseLowerControlPoint), midPose).linear(startPose, midPose);
    }

    private Path midToEndPath(boolean isUpper) {
        return curve(midPose, (isUpper ? midPoseUpperControlPoint : midPoseLowerControlPoint), endPose).linear(midPose, endPose);
    }

    private Path startToEndPath() {
        return line(startPose, endPose).linear(startPose, endPose);
    }

    private Path shootLowerToWestFlowerPath() {
        return line(shootPose_Lower, flowerPosWest).linear(shootPose_Lower, flowerPosWest);
    }


    private Path shootUpperToNorthFlowerPath() {
        return line(shootPose_Upper, flowerPosNorth).linear(shootPose_Upper, flowerPosNorth);
    }

    private Path northFlowerToShootUpperPath() {
        return line(flowerPosNorth, shootPose_Upper).linear(flowerPosNorth, shootPose_Upper);
    }

    private Path garden2ToShootLower() {
        return line(gardenPos2, shootPose_Lower).linear(gardenPos2, shootPose_Lower);
    }

    private Path garden1ToGarden2Path() {
        return line(gardenPos1, gardenPos2).linear(gardenPos1, gardenPos2);
    }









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




    private Command flowerRoutine() {
        return sequential(
                waitMs(1000)
        );
    }

    private Command gardenRoutine() {
        return sequential(
                instant(() -> robot.isIntakeActive = true),

                waitMs(intakeOnDelay),

                follow(follower, garden1ToGarden2Path()),

                waitMs(garden1ToGarden2Delay),

                instant(() -> robot.isIntakeActive = false)
        );
    }




    private Command autoRoutine() {
        return conditional(
            () -> (robot.autonomousPollenShot == 0),

            // TRUE: Shoot 0 pollen
            conditional (
                    () -> ((samePose(startPose, RobotConstants.IN_FRONT_OF_HIVE_POSE) && !samePose(endPose, RobotConstants.IN_FRONT_OF_HIVE_POSE)) || (!samePose(startPose, RobotConstants.IN_FRONT_OF_HIVE_POSE) && samePose(endPose, RobotConstants.IN_FRONT_OF_HIVE_POSE))),

                    // TRUE: Must go far spot
                    followSafe(startPose, endPose),

                    // FALSE: close spot
                    follow(follower, startToEndPath())
            ),

            // FALSE: Shoot multiple pollen
            sequential(
                followSafe(startPose, shootPose_Lower),
                shootRoutine(),

                conditional(
                    () -> (robot.autonomousPollenShot == 1),

                    // TRUE: 4 pollen auto
                    followSafe(shootPose_Lower, robot.autonomousEndPose),

                    // FALSE: 20 pollen auto
                    sequential(
                        follow(follower, shootLowerToWestFlowerPath()),
                        flowerRoutine(),
                        followSafe(flowerPosWest, shootPose_Upper),
                        shootRoutine(),
                        follow(follower, shootUpperToNorthFlowerPath()),
                        flowerRoutine(),
                        follow(follower, northFlowerToShootUpperPath()),
                        shootRoutine(),
                        followSafe(shootPose_Upper, gardenPos1),
                        gardenRoutine(),
                        follow(follower, garden2ToShootLower()),
                        shootRoutine(),
                        followSafe(shootPose_Lower, robot.autonomousEndPose)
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



    private Command followSafe(Pose pose1, Pose pose2) {
        return conditional(
                () -> ((pose1.y() <= 70.75 && pose2.y() >= 70.75) || (pose1.y() >= 70.75 && pose2.y() <= 70.75)),

                // TRUE: opposite sides of field
                sequential(
                    follow(follower, curve(pose1, (pose1.y() >= 70.75 ? midPoseUpperControlPoint : midPoseLowerControlPoint), pose2).linear(pose1, pose2)),
                    follow(follower, curve(pose1, (pose1.y() >= 70.75 ? midPoseUpperControlPoint : midPoseLowerControlPoint), pose2).linear(pose1, pose2))
                ),

                // FALSE: same side of field
                follow(follower, line(pose1, pose2).linear(pose1, pose2))
        );
    }

}