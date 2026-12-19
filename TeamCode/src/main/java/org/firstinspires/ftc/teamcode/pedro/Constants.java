package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.mechaninisms.Drivetrain;
public class Constants {

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("lf");
        c.frontRightName.set("rf");
        c.backLeftName.set("lr");
        c.backRightName.set("rr");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });




    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(-2.653383270023376);
        c.yPodOffset.set(-6.593904269961861);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.3656095079279372);
                Controller secondaryTranslationalForward = Controller.proportional(0.13508294391339784);
                Controller primaryTranslationalLateral = Controller.proportional(0.6376716139353056);
                Controller secondaryTranslationalLateral = Controller.proportional(0.23560262244976113);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(0.1, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(0.1, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.015161261969519049));
                c.brake.set(Controller.proportionalFeedforward(0.012887072674091192));

                c.headingFeedback.set(Controller.proportional(5.70510440556809));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06766373560094965, 0.00777711814963487));

                c.linearBrakeCoefficients.set(Matrix.diag(0.08841313736237788, 0.08810923989641044));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.002179919047582007, 0.0017360782028899694));

                c.maxAchievableForwardVelocity.set(71.83494047786276);
                c.maxAchievableStrafeVelocity.set(52.59247588140529);
                c.naturalForwardDeceleration.set(45.01340988509473);
                c.naturalStrafeDeceleration.set(86.81636644143279);
            }
    );

    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}
