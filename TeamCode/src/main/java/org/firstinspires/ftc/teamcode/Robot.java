package org.firstinspires.ftc.teamcode;

import androidx.annotation.NonNull;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.mechaninisms.Drivetrain;
import org.firstinspires.ftc.teamcode.mechaninisms.FlowerMech;
import org.firstinspires.ftc.teamcode.mechaninisms.Intake;
import org.firstinspires.ftc.teamcode.mechaninisms.Transfer;
import org.firstinspires.ftc.teamcode.mechaninisms.shooter.Outtake;
import org.firstinspires.ftc.teamcode.mechaninisms.shooter.Rotatinator;
import org.firstinspires.ftc.teamcode.mechaninisms.shooter.Stopper;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.utils.commands.AllianceColor;
import org.firstinspires.ftc.teamcode.utils.commands.GamepadController;

public class Robot {
    private Telemetry telemetry;
    public RobotConstants constants = new RobotConstants();
    public AllianceColor allianceColor = AllianceColor.Blue;
    public enum StartingPosition {
        IN_FRONT_OF_HIVE,
        PARK,
        CORNER
    }

    public StartingPosition startingPosition = StartingPosition.PARK;
    public Pose startPose = RobotConstants.PARK_POSE;
    public Pose autonomousEndPose = RobotConstants.PARK_POSE;
    public int autonomousPollenShot = 2;
    private static HardwareMap hardwareMap;
    public static Drivetrain drive;
    public static Intake intake;
    public static Outtake outtake;
    public static Transfer transfer;
    public static Rotatinator rotatinator;
    public static FlowerMech flowerMech;
    public static Stopper stopper;
    public Follower follower;

    public boolean isIntakeActive = false;
    public boolean isTransferActive = false;
    public boolean isOuttakeActive = false;
    public boolean isFlowerMechDown = false;
    public boolean isStopperOut = true;
    public boolean isRotatinatorActive = true;

    private int stageOfMenu = 0;







    public Robot(HardwareMap hardwareMapRef, Telemetry telemetryRef) {
        hardwareMap = hardwareMapRef;
        telemetry = telemetryRef;
        constants.build();

        Pose pose = new Pose(0, 0, 0);

        follower = Constants.create(hardwareMap);
        follower.setPose(pose); //CHANGE BACK TO startPose
        follower.update();

        drive = new Drivetrain(hardwareMap);
        intake = new Intake(hardwareMap, this);
        outtake = new Outtake(hardwareMap,this);
        transfer = new Transfer(hardwareMap, this);
        rotatinator = new Rotatinator(hardwareMap, follower);
        flowerMech = new FlowerMech(hardwareMap, this);
        stopper = new Stopper(hardwareMap, this);
    }






    // What does @NonNull do? Removing it breaks stuff atm.
    public void runRobot(@NonNull GamepadController gamepadController, boolean isAutonomous) {
        if (!isAutonomous) {
            drive.runDrive(gamepadController.strafe(), gamepadController.drive(), gamepadController.turn());
        }
        follower.update();
        intake.runIntake(gamepadController.toggleIntakeButton(), gamepadController.toggleReverseIntakeButton());
        outtake.runOuttake(gamepadController.toggleOuttakeButton(), gamepadController.toggleReverseOuttakeButton());
        transfer.runTransfer(gamepadController.toggleReverseIntakeButton());
        flowerMech.runFlowerMech(gamepadController.toggleFlowerMech());
        stopper.runStopper(gamepadController.toggleStopper());

        if (gamepadController.toggleRotatinator()) {
            isRotatinatorActive = !isRotatinatorActive;
        }
        if (isRotatinatorActive) {
            rotatinator.rotateTurret();
        } else {
            rotatinator.SetPosition(0.5);
        }
    }








    public void RunMenu(GamepadController gamepadController, boolean isAutonomous) {

        switch (stageOfMenu) {
            case 0:

                if (gamepadController.setTeamToBlue()) {
                    allianceColor = AllianceColor.Blue;
                } else if (gamepadController.setTeamToRed()) {
                    allianceColor = AllianceColor.Red;
                }

                if (gamepadController.setStartPoseToCorner()) {
                    startingPosition = StartingPosition.CORNER;

                    startPose = RobotConstants.CORNER_POSE;
                    follower.setPose(startPose);
                    follower.update();
                } else if (gamepadController.setStartPoseToHive()) {
                    startingPosition = StartingPosition.IN_FRONT_OF_HIVE;

                    startPose = RobotConstants.IN_FRONT_OF_HIVE_POSE;
                    follower.setPose(startPose);
                    follower.update();
                } else if (gamepadController.setStartPoseToPark()) {
                    startingPosition = StartingPosition.PARK;

                    startPose = RobotConstants.PARK_POSE;
                    follower.setPose(startPose);
                    follower.update();
                }

                if (isAutonomous && gamepadController.nextMenuOption()) {
                    stageOfMenu++;
                }

                telemetry.addData("Set Starting Position & Team", " ");
                telemetry.addData("x  +  b  + Dpad", " ");
                telemetry.addData(" ", " ");

                telemetry.addData("Team ", (allianceColor.equals(AllianceColor.Red) ? "Red" : "Blue"));
                telemetry.addData("Position: ", startingPosition.toString());
                telemetry.addData(" ", " ");


                if (allianceColor.equals(AllianceColor.Blue)) {
                    telemetry.addData(" ", (startingPosition.equals(StartingPosition.CORNER) ? "[X]   |   |   |   |" : "|   |   |   |   |   |"));
                    telemetry.addData(" ", (startingPosition.equals(StartingPosition.PARK) ?   "[X]   |   |   |   |" : "|   |   |   |   |   |"));
                    telemetry.addData(" ", "|   |   [O]   |   |");
                    telemetry.addData(" ", "|   |   [O]   |   |");
                    telemetry.addData(" ", "|   |   |   |   |   |");
                    telemetry.addData(" ", (startingPosition.equals(StartingPosition.IN_FRONT_OF_HIVE) ? "|   | [X]  |   |   |" : "|   |   |   |   |   |"));
                } else {
                    telemetry.addData(" ", (startingPosition.equals(StartingPosition.CORNER) ? "|   |   |   |    [X]" : "|   |   |   |   |   |"));
                    telemetry.addData(" ", (startingPosition.equals(StartingPosition.PARK) ?   "|   |   |   |    [X]" : "|   |   |   |   |   |"));
                    telemetry.addData(" ", "|   |   [O]   |   |");
                    telemetry.addData(" ", "|   |   [O]   |   |");
                    telemetry.addData(" ", "|   |   |   |   |   |");
                    telemetry.addData(" ", (startingPosition.equals(StartingPosition.IN_FRONT_OF_HIVE) ? "|   |   | [X]  |   |" : "|   |   |   |   |   |"));
                }

                break;
            case 1:
                telemetry.addData("Shoot 0, 4, 16 Pollen?", " ");
                telemetry.addData("Dpad Up /Down", " ");
                telemetry.addData(" ", " ");

                telemetry.addData("0 Pollen: ", (autonomousPollenShot == 0 ? "Yes" : "No"));
                telemetry.addData("4 Pollen: ", (autonomousPollenShot == 1 ? "Yes" : "No"));
                telemetry.addData("16 Pollen: ", (autonomousPollenShot == 2? "Yes" : "No"));

                if (gamepadController.menuUp()) {
                    autonomousPollenShot += 1;

                    if (autonomousPollenShot > 2) { autonomousPollenShot = 0; }
                }

                if (gamepadController.menuDown()) {
                    autonomousPollenShot -= 1;

                    if (autonomousPollenShot < 0) { autonomousPollenShot = 2; }
                }



                if (gamepadController.nextMenuOption()) {
                    stageOfMenu++;
                }

                break;
            case 2:
                telemetry.addData("Set Ending Position", " ");
                telemetry.addData(" ", " ");

                if (gamepadController.setStartPoseToCorner()) {
                    autonomousEndPose = RobotConstants.CORNER_POSE;
                } else if (gamepadController.setStartPoseToHive()) {
                    autonomousEndPose = RobotConstants.IN_FRONT_OF_HIVE_POSE;
                } else if (gamepadController.setStartPoseToPark()) {
                    autonomousEndPose = RobotConstants.PARK_POSE;
                }


                if (autonomousEndPose.equals(RobotConstants.CORNER_POSE)) { telemetry.addData("Position: ", "CORNER"); }
                if (autonomousEndPose.equals(RobotConstants.PARK_POSE)) { telemetry.addData("Position: ", "PARK"); }
                if (autonomousEndPose.equals(RobotConstants.IN_FRONT_OF_HIVE_POSE)) { telemetry.addData("Position: ", "IN_FRONT_OF_HIVE_POSE"); }
                telemetry.addData(" ", " ");


                if (allianceColor.equals(AllianceColor.Blue)) {
                    telemetry.addData(" ", (autonomousEndPose.equals(RobotConstants.CORNER_POSE) ? "[X]   |   |   |   |" : "|   |   |   |   |   |"));
                    telemetry.addData(" ", (autonomousEndPose.equals(RobotConstants.PARK_POSE) ?   "[X]   |   |   |   |" : "|   |   |   |   |   |"));
                    telemetry.addData(" ", "|   |   [O]   |   |");
                    telemetry.addData(" ", "|   |   [O]   |   |");
                    telemetry.addData(" ", "|   |   |   |   |   |");
                    telemetry.addData(" ", (autonomousEndPose.equals(RobotConstants.IN_FRONT_OF_HIVE_POSE) ? "|   | [X]  |   |   |" : "|   |   |   |   |   |"));
                } else {
                    telemetry.addData(" ", (autonomousEndPose.equals(RobotConstants.CORNER_POSE) ? "|   |   |   |    [X]" : "|   |   |   |   |   |"));
                    telemetry.addData(" ", (autonomousEndPose.equals(RobotConstants.PARK_POSE) ?   "|   |   |   |    [X]" : "|   |   |   |   |   |"));
                    telemetry.addData(" ", "|   |   [O]   |   |");
                    telemetry.addData(" ", "|   |   [O]   |   |");
                    telemetry.addData(" ", "|   |   |   |   |   |");
                    telemetry.addData(" ", (autonomousEndPose.equals(RobotConstants.IN_FRONT_OF_HIVE_POSE) ? "|   |   | [X]  |   |" : "|   |   |   |   |   |"));
                }
                break;
        }




        telemetry.update();
    }
}