package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.shooting.ShotPlan;
import org.firstinspires.ftc.teamcode.util.MathUtil;

import java.util.function.Supplier;

import dev.nextftc.robot.Mechanism;

/** 발사 각도(pitch)를 정하는 후드. 항상 현재 발사 계획을 따라간다. */
public class Hood implements Mechanism {
    private static final double TOLERANCE = 0.01;
    private final TimedServo servo = new TimedServo(HardwareNames.HOOD, 1.0);
    private final Supplier<ShotPlan> plan;

    public Hood(Supplier<ShotPlan> plan) { this.plan = plan; }

    @Override
    public Command getDefaultCommand() {
        return infinite(() -> servo.set(target(), ShooterConfig.HOOD_RATE));
    }

    public void reset() { servo.reset(); }

    private double target() {
        return MathUtil.clamp(plan.get().hood, ShooterConfig.HOOD_MIN, ShooterConfig.HOOD_MAX);
    }

    public boolean atTarget() {
        return Math.abs(servo.position() - target()) <= TOLERANCE
                && servo.atTarget(ShooterConfig.HOOD_RATE, TOLERANCE);
    }
}
