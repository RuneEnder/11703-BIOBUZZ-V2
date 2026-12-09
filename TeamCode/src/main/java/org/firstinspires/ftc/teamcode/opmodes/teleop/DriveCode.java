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
                robot.flowerMech.fmlUpPos -= 0.005;
//                robot.flowerMech.fmrDownPos += 0.01;
            } else if (gamepad1.dpadUpWasPressed()) {
                robot.flowerMech.fmlUpPos += 0.005;
//                robot.flowerMech.fmrDownPos -= 0.01;
            }

            if (gamepad1.dpadLeftWasPressed()) {
//                robot.flowerMech.fmlUpPos -= 0.001;
                robot.flowerMech.fmrUpPos += 0.005;
            } else if (gamepad1.dpadRightWasPressed()) {
//                robot.flowerMech.fmlDownPos += 0.001;
                robot.flowerMech.fmrUpPos -= 0.005;
            }


            telemetry.addData("Pose: ", robot.follower.pose().toString());
            telemetry.addData("Servo Degrees", rotatinator.getAngleDeg());
            telemetry.addData("fml Pos: ", robot.flowerMech.flowerMechLeftServo.getPosition());
            telemetry.addData("fmr Pos: ", robot.flowerMech.flowerMechRightServo.getPosition());
            telemetry.addData("isDown: ", robot.isFlowerMechDown);

            telemetry.update();
        }
    }
}