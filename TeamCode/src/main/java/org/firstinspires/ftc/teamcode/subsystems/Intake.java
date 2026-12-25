package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.IntakeConfig;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;

/** 바닥의 공을 줍고, 경사로의 공을 슈터로 밀어 넣는 모터 (하나로 둘 다 한다). 명령이 없으면 멈춘다. */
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
    /** 맨 앞 칸이 비었을 때 다음 공을 당겨 온다. */
    public void index() { motor.setThrottle(IntakeConfig.INTAKE_INDEX_POWER); }
    public void fire() { motor.setThrottle(IntakeConfig.INTAKE_FIRE_POWER); }
    public void eject() { motor.setThrottle(IntakeConfig.INTAKE_EJECT_POWER); }
    public void stop() { motor.setThrottle(0); }
}
