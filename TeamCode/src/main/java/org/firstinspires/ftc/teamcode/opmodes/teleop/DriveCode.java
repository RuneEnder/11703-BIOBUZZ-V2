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




            telemetry.addData("Pose: ", robot.follower.pose().toString());
            telemetry.addData("Servo Degrees", rotatinator.getAngleDeg());

            telemetry.update();
        }
    }
}