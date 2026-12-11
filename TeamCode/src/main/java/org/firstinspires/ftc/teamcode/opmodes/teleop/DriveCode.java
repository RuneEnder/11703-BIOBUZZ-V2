package org.firstinspires.ftc.teamcode.opmodes.teleop;

import static org.firstinspires.ftc.teamcode.Robot.rotatinator;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.mechaninisms.FlowerMech;
import org.firstinspires.ftc.teamcode.mechaninisms.shooter.Rotatinator;
import org.firstinspires.ftc.teamcode.utils.commands.GamepadController;

@TeleOp(name = "Main TeleOP", group = "Linear OpMode")
public class DriveCode extends LinearOpMode {
    public Robot robot;
    @Override
    public void runOpMode() throws InterruptedException {
        robot = new Robot(hardwareMap, telemetry);

        GamepadController gamepadController = new GamepadController(gamepad1, gamepad2);

        while (!opModeIsActive()) {
            robot.RunMenu(gamepadController, false);
        }

        waitForStart();



        while (opModeIsActive() && !isStopRequested()) {
            robot.runRobot(gamepadController, false);

            if (gamepad1.dpadDownWasPressed()) {
                FlowerMech.fmlUpPos -= 0.005;
                Robot.flowerMech.flowerMechLeftServo.setPosition(FlowerMech.fmrUpPos);
//                robot.flowerMech.fmrDownPos += 0.01;
            } else if (gamepad1.dpadUpWasPressed()) {
                FlowerMech.fmlUpPos += 0.005;
                Robot.flowerMech.flowerMechLeftServo.setPosition(FlowerMech.fmrUpPos);
//                robot.flowerMech.fmrDownPos -= 0.01;
            }

            if (gamepad1.dpadLeftWasPressed()) {
//                robot.flowerMech.fmlUpPos -= 0.001;
                FlowerMech.fmrUpPos += 0.005;
                Robot.flowerMech.flowerMechRightServo.setPosition(FlowerMech.fmrUpPos);
            } else if (gamepad1.dpadRightWasPressed()) {
//                robot.flowerMech.fmlDownPos += 0.001;
                FlowerMech.fmrUpPos -= 0.005;
                Robot.flowerMech.flowerMechRightServo.setPosition(FlowerMech.fmrUpPos);

            }

//            if (gamepad1.bWasPressed()) {
//                rotatinator.Rotator.setPosition(rotatinator.Rotator.getPosition() + 0.00833333333);
//            } else if (gamepad1.xWasPressed()) {
//                rotatinator.Rotator.setPosition(rotatinator.Rotator.getPosition() - 0.00833333333);
//            }


            telemetry.addData("Pose: ", robot.follower.pose().toString());
            telemetry.addData("Servo Degrees", rotatinator.getAngleDeg());
            telemetry.addData("Servo pos", rotatinator.Rotator.getPosition());
            telemetry.addData("fml Pos: ", Robot.flowerMech.flowerMechLeftServo.getPosition());
            telemetry.addData("fmr Pos: ", Robot.flowerMech.flowerMechRightServo.getPosition());
            telemetry.addData("is flowerMech down?: ", robot.isFlowerMechDown);

            telemetry.update();
        }
    }
}