package org.firstinspires.ftc.teamcode.regressionTest;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.robot.Mechanism;
import static dev.nextftc.units.Units.*;

import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class RegressionMechanism implements Mechanism {
    NextMotor flyWheel = new NextMotor("flywheel");
    NextServo hoodServo = new NextServo("hood");
    NextServo shooterDir = new NextServo("shooterdirection");

    void test(){
        flyWheel.getVelocityConstants()
                .withP(1)
                .withI(1)
                .withD(1);
    }

    Command shot(IntSupplier RPM) {return infinite(()->{
        flyWheel.setVelocitySetpoint(DegreesPerSecond.of(RPM.getAsInt()*6.0));
    });}

    Command setHood(DoubleSupplier pos){
        return infinite(()->{
            hoodServo.setPosition(pos.getAsDouble());
        });
    }

    Command align(Pose targetPose, Supplier<Pose> robotPose){
        return infinite(()->{
            double angle = Math.atan2(targetPose.y()-robotPose.get().y(),targetPose.x()-robotPose.get().x());
            shooterDir.setPosition(angle/360);
        });
    }
    double getRPM(){
        return flyWheel.getEncoderVelocity().into(RotationsPerMinute);
    }
}
