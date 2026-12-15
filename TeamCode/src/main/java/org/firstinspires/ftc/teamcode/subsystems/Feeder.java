package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.IntakeConfig;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;

/** 경사로의 공을 슈터 쪽으로 올리는 모터. 명령이 없으면 멈춘다. */
public class Feeder implements Mechanism {
    private final NextMotor motor = new NextMotor(HardwareNames.FEEDER);

    public Feeder() {
        motor.setDirection(IntakeConfig.FEEDER_REVERSED
                ? NextMotor.Direction.REVERSE : NextMotor.Direction.FORWARD);
        motor.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);
    }

    @Override
    public Command getDefaultCommand() { return infinite(this::stop); }

    public void collect() { motor.setThrottle(IntakeConfig.FEEDER_COLLECT_POWER); }
    public void index() { motor.setThrottle(IntakeConfig.FEEDER_INDEX_POWER); }
    public void fire() { motor.setThrottle(IntakeConfig.FEEDER_FIRE_POWER); }
    public void eject() { motor.setThrottle(IntakeConfig.FEEDER_EJECT_POWER); }
    public void stop() { motor.setThrottle(0); }
}
