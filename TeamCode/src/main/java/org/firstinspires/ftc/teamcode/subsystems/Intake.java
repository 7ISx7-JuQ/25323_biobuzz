package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.IntakeConfig;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;

/** 바닥의 공을 빨아들이는 모터. 명령이 없으면 멈춘다. */
public class Intake implements Mechanism {
    private final NextMotor motor = new NextMotor(HardwareNames.INTAKE);

    public Intake() {
        motor.setDirection(IntakeConfig.INTAKE_REVERSED
                ? NextMotor.Direction.REVERSE : NextMotor.Direction.FORWARD);
        motor.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);
    }

    @Override
    public Command getDefaultCommand() { return infinite(this::stop); }

    public void collect() { motor.setThrottle(IntakeConfig.INTAKE_POWER); }
    public void eject() { motor.setThrottle(IntakeConfig.INTAKE_EJECT_POWER); }
    public void stop() { motor.setThrottle(0); }
}
