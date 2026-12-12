package org.firstinspires.ftc.teamcode.utils.commands;

import com.qualcomm.robotcore.hardware.Gamepad;

public class GamepadController {

    public GamepadController(Gamepad input1, Gamepad input2) {
        gamepad1 = input1;
        gamepad2 = input2;
    }


    private final Gamepad gamepad1;
    private final Gamepad gamepad2;

    public boolean menuDown() { return gamepad1.dpadUpWasPressed(); }
    public boolean menuUp() { return gamepad1.dpadDownWasPressed(); }
    public boolean setStartPoseToPark() { return gamepad1.dpadLeftWasPressed() || gamepad1.dpadRightWasPressed(); }
    public boolean setStartPoseToCorner() { return gamepad1.dpadUpWasPressed(); }
    public boolean setStartPoseToHive() { return gamepad1.dpadDownWasPressed(); }
    public boolean setTeamToBlue() { return gamepad1.xWasPressed(); }
    public boolean setTeamToRed() { return gamepad1.bWasPressed(); }
    public boolean inputYes() { return gamepad1.a; }
    public boolean inputNo() { return gamepad1.b; }
    public boolean nextMenuOption() { return gamepad1.yWasPressed(); }
    public float strafe() { return gamepad1.left_stick_x; }
    public float drive() { return gamepad1.left_stick_y; }
    public float turn() { return gamepad1.right_stick_x; }

    public boolean toggleIntakeButton() { return gamepad1.rightBumperWasPressed(); }
    public boolean toggleOuttakeButton() { return gamepad1.leftBumperWasPressed(); }
    public boolean toggleFlowerMech() { return gamepad1.bWasPressed(); }
    public boolean toggleReverseIntakeButton() { return !(gamepad1.right_trigger <= 0.1); } // NOT RISING EDGE
    public boolean toggleReverseOuttakeButton() { return !(gamepad1.left_trigger <= 0.1); } // NOT RISING EDGE
    public boolean toggleStopper() { return gamepad1.a; }
    public boolean toggleRotatinator() { return gamepad1.yWasPressed(); }



}
