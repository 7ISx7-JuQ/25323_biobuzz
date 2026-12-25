package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.shooting.ShotPlan;
import org.firstinspires.ftc.teamcode.shooting.TurretMapping;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import dev.nextftc.robot.Mechanism;

/**
 * 발사 방향(yaw). 항상 현재 발사 계획의 방향을 따라간다.
 * 쐐기가 높이 올라가 있는 동안에는 부딪히므로 움직이지 않는다 (11/21 확인한 규칙).
 */
public class Turret implements Mechanism {
    private final TimedServo servo = new TimedServo(HardwareNames.TURRET, 1.0);
    private final Supplier<ShotPlan> plan;
    private final BooleanSupplier clearToMove;

    public Turret(Supplier<ShotPlan> plan, BooleanSupplier clearToMove) {
        this.plan = plan;
        this.clearToMove = clearToMove;
        servo.servo.setPwmRange(ShooterConfig.TURRET_PWM_MIN, ShooterConfig.TURRET_PWM_MAX);
    }

    @Override
    public Command getDefaultCommand() { return infinite(() -> aim(plan.get().turretAngle)); }

    public void reset() { servo.reset(); }

    /** @param angle 로봇 앞 기준 (rad, 반시계 +). 갈 수 없는 각도면 가장 가까운 끝으로 간다. */
    public void aim(double angle) {
        if (!clearToMove.getAsBoolean()) return;
        double position = toPosition(angle);
        servo.set(Double.isNaN(position) ? TurretMapping.nearestLimit(angle) : position,
                ShooterConfig.TURRET_RATE);
    }

    /** 계획한 방향을 실제로 보고 있는지. */
    public boolean atTarget() { return atAngle(plan.get().turretAngle); }

    public boolean atAngle(double angle) {
        double tolerance = ShooterConfig.TURRET_TOLERANCE_DEG / ShooterConfig.TURRET_DEG_PER_UNIT;
        return Math.abs(servo.position() - toPosition(angle)) <= tolerance    // NaN 이면 false
                && servo.atTarget(ShooterConfig.TURRET_RATE, tolerance);
    }

    private double toPosition(double angle) {
        double current = Double.isNaN(servo.position()) ? ShooterConfig.TURRET_CENTER : servo.position();
        return TurretMapping.toPosition(angle, current);
    }
}
