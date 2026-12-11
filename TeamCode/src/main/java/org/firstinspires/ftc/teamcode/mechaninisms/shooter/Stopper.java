package org.firstinspires.ftc.teamcode.mechaninisms.shooter;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Robot;

public class Stopper {
    public final Servo stopperServo;
    private final Robot robot;


    public static double stopperOutPos;
    public static double stopperInPos;

    public Stopper(HardwareMap hardwareMap, Robot robotRef) {
        robot = robotRef;

        stopperServo = hardwareMap.get(Servo.class, "stopper");
    }

    public void runStopper(boolean toggleStopper) {
        if (toggleStopper) {
            robot.isStopperOut = !robot.isStopperOut;
        }

        if (robot.isStopperOut) {
            stopperServo.setPosition(stopperOutPos);
        } else {
            stopperServo.setPosition(stopperInPos);
        }
    }

}