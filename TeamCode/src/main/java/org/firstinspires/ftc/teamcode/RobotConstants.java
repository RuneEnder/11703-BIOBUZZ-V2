package org.firstinspires.ftc.teamcode;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.mechaninisms.Drivetrain;
import org.firstinspires.ftc.teamcode.mechaninisms.FlowerMech;
import org.firstinspires.ftc.teamcode.mechaninisms.Intake;
import org.firstinspires.ftc.teamcode.mechaninisms.Transfer;
import org.firstinspires.ftc.teamcode.mechaninisms.shooter.Outtake;
import org.firstinspires.ftc.teamcode.mechaninisms.shooter.Rotatinator;
import org.firstinspires.ftc.teamcode.mechaninisms.shooter.Stopper;

public class RobotConstants {
    public static Pose IN_FRONT_OF_HIVE_POSE = new Pose(53, 8, Math.toRadians(90));
    public static Pose PARK_POSE = new Pose(8, 102.5, Math.toRadians(0));
    public static Pose CORNER_POSE = new Pose(8, 135, Math.toRadians(0));


    public void build() {
        Rotatinator.CENTER_POSITION = 0.5; // Was 0.4605
        Rotatinator.GEAR_RATIO = 1;
        Rotatinator.SERVO_RANGE_DEG = 1800; // Was 1620 // Was 1263.6
        Rotatinator.maxDeg = 110;
        Rotatinator.minDeg = -25.0;
        Rotatinator.REVERSED = false;

        Rotatinator.redHiveX = 57.85;
        Rotatinator.redHiveY_Upper = 88.41;
        Rotatinator.redHiveY_Lower = 53.09;

        Outtake.outtakeSpeed = 1600;

        Intake.intakeSpeed = 0.9;

        Transfer.transferSpeed = 0.8;

        FlowerMech.fmlDownPos = 0.035;
        FlowerMech.fmrDownPos = 0.911;
        FlowerMech.fmlUpPos = 0.1;
        FlowerMech.fmrUpPos = 0.856;

        Stopper.stopperOutPos = 0.045;
        Stopper.stopperInPos = 0.26;
    }
}