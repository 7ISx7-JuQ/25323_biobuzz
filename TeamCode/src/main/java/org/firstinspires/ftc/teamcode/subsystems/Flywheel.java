package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.shooting.FlywheelController;
import org.firstinspires.ftc.teamcode.util.MathUtil;

import dev.nextftc.hardware.RobotController;
import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.units.Units;

/** 플라이휠. 발사하지 않을 때는 예열 속도로 돈다 (끌 수 있음). */
public class Flywheel implements Mechanism {
    /** 배터리 전압은 천천히 변하고 읽는 데 시간이 걸려서 가끔만 읽는다. */
    private static final double VOLTAGE_PERIOD_S = 0.25;

    private final NextMotor motor = new NextMotor(HardwareNames.SHOOTER,
            Units.Radians.of(2 * Math.PI / ShooterConfig.TICKS_PER_REV));
    private boolean preheat = true;
    private double targetRpm, rpm, voltage = 12, nextVoltageRead;

    public Flywheel() {
        motor.setDirection(ShooterConfig.FLYWHEEL_REVERSED
                ? NextMotor.Direction.REVERSE : NextMotor.Direction.FORWARD);
        motor.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.FLOAT);
    }

    public void reset() {
        preheat = true;
        targetRpm = 0;
        nextVoltageRead = 0;
    }

    @Override
    public Command getDefaultCommand() {
        return infinite(() -> setTarget(preheat ? ShooterConfig.IDLE_RPM : 0));
    }

    @Override
    public void periodic() {
        rpm = motor.getEncoderVelocity().into(Units.RotationsPerMinute);
        double now = MathUtil.now();
        if (now >= nextVoltageRead) {
            voltage = RobotController.getInputVoltage().into(Units.Volts);
            nextVoltageRead = now + VOLTAGE_PERIOD_S;
        }
        motor.setThrottle(FlywheelController.power(targetRpm, rpm, voltage));
    }

    public void setTarget(double rpm) { targetRpm = rpm; }
    public double target() { return targetRpm; }
    public double rpm() { return rpm; }

    public boolean within(double toleranceRpm) {
        return targetRpm > 0 && Math.abs(rpm - targetRpm) <= toleranceRpm;
    }

    public void togglePreheat() { preheat = !preheat; }
    public boolean preheat() { return preheat; }
}
