package org.firstinspires.ftc.teamcode.mechaninisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Robot;

public class FlowerMech {
    public final Servo flowerMechLeftServo;
    public final Servo flowerMechRightServo;
    private final Robot robot;


    public static double fmlDownPos;
    public static double fmrDownPos;
    public static double fmlUpPos;
    public static double fmrUpPos;

    public FlowerMech(HardwareMap hardwareMap, Robot robotRef) {
        robot = robotRef;

        flowerMechLeftServo = hardwareMap.get(Servo.class, "fml");
        flowerMechRightServo = hardwareMap.get(Servo.class, "fmr");
    }

    public void runFlowerMech(boolean toggleFlowerMech) {
        if (toggleFlowerMech) {
            robot.isFlowerMechDown = !robot.isFlowerMechDown;
        }

        if (robot.isFlowerMechDown) {
            flowerMechLeftServo.setPosition(fmlDownPos);
            flowerMechRightServo.setPosition(fmrDownPos);
        } else {
            flowerMechLeftServo.setPosition(fmlUpPos);
            flowerMechRightServo.setPosition(fmrUpPos);
        }
    }

}
