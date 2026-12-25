package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.IntakeConfig;

import java.util.function.BooleanSupplier;

import dev.nextftc.robot.Mechanism;

/** 발사 통로 크기. 다음에 쏠 공의 크기에 맞춰 항상 미리 움직여 둔다. */
public class Aperture implements Mechanism {
    private static final double TOLERANCE = 0.01;
    private final TimedServo servo = new TimedServo(HardwareNames.APERTURE, 1.0);
    private final BooleanSupplier nextIsNectar;

    public Aperture(BooleanSupplier nextIsNectar) { this.nextIsNectar = nextIsNectar; }

    @Override
    public Command getDefaultCommand() {
        return infinite(() -> servo.set(target(), IntakeConfig.APERTURE_RATE));
    }

    public void reset() { servo.reset(); }

    private double target() {
        return nextIsNectar.getAsBoolean() ? IntakeConfig.APERTURE_NECTAR : IntakeConfig.APERTURE_POLLEN;
    }

    /** 지금 필요한 크기로 맞춰졌는지. 공 종류가 막 바뀌어 아직 명령을 안 보냈어도 false. */
    public boolean atTarget() {
        return servo.position() == target() && servo.atTarget(IntakeConfig.APERTURE_RATE, TOLERANCE);
    }
}
