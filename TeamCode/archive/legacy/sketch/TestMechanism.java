package org.firstinspires.ftc.teamcode.legacy.sketch;

import static dev.nextftc.units.Units.DegreesPerSecond;
import static dev.nextftc.units.Units.RotationsPerMinute;

import com.pedropathing.ivy.Command;

import java.util.function.IntSupplier;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.Telemetry;

public class TestMechanism implements Mechanism {
    NextMotor shooter = new NextMotor("shooter");

    public Command shot(IntSupplier RPM) {return infinite(() -> shooter.setVelocitySetpoint(DegreesPerSecond.of(RPM.getAsInt()*6.0)));}
    public Command stop() {return infinite(() -> shooter.setThrottle(0));}

    @Override
    public void periodic() {
        double rpm = shooter.getEncoderVelocity().into(RotationsPerMinute);
        Telemetry.log("RPM",rpm);
    }
}
