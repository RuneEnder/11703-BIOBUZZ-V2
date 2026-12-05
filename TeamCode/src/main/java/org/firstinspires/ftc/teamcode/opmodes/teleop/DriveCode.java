package org.firstinspires.ftc.teamcode.opmodes.teleop;

import static org.firstinspires.ftc.teamcode.Robot.rotatinator;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.mechaninisms.shooter.Rotatinator;
import org.firstinspires.ftc.teamcode.utils.commands.GamepadController;

@TeleOp(name = "Main TeleOP", group = "Linear OpMode")
public class DriveCode extends LinearOpMode {
    public Robot robot;
    @Override
    public void runOpMode() throws InterruptedException {
        robot = new Robot(hardwareMap);

        GamepadController gamepadController = new GamepadController(gamepad1, gamepad2);

        while (!opModeIsActive()) {
            robot.RunMenu(gamepadController);
        }

        waitForStart();

        while (opModeIsActive() && !isStopRequested()) {
            robot.runRobot(gamepadController);
            telemetry.addData("Servo Degress", rotatinator.getAngleDeg());
            telemetry.update();
        }
    }
}