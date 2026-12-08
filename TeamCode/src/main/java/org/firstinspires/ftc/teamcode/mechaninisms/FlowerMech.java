package org.firstinspires.ftc.teamcode.mechaninisms;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Robot;

public class FlowerMech {
    private HardwareMap hardwareMap;
    private final Robot robot;
    public final Servo fml, fmr;
    public static double FLOWERMECH_UP_POSITION, FLOWERMECH_DOWN_POSITION;


    public FlowerMech(HardwareMap hardwareMap, Robot robotRef) {
        robot = robotRef;

        fml = hardwareMap.get(Servo.class, "fml");
        fmr = hardwareMap.get(Servo.class, "fmr");

        fmr.setDirection(Servo.Direction.FORWARD);
        fml.setDirection(Servo.Direction.REVERSE);
    }

    public void runFlowerMech(boolean toggleFlowerMech) {
        if (toggleFlowerMech) {
            robot.isFlowerMechUp = !robot.isFlowerMechUp;
        }
        if (robot.isFlowerMechUp) {
            fml.setPosition(FLOWERMECH_UP_POSITION);
            fmr.setPosition(FLOWERMECH_UP_POSITION);
        } else {
            fml.setPosition(FLOWERMECH_DOWN_POSITION);
            fmr.setPosition(FLOWERMECH_DOWN_POSITION);
        }
    }
}
