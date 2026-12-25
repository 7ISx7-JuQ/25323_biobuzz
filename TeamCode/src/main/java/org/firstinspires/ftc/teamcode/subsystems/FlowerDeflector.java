package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.config.FlowerConfig;
import org.firstinspires.ftc.teamcode.config.HardwareNames;

import dev.nextftc.robot.Mechanism;

/** 로봇 뒤의 차단판. 뒤로 쏜 공이 여기 맞고 플라워로 떨어진다. 명령이 없으면 접혀 있다. */
public class FlowerDeflector implements Mechanism {
    private static final double TOLERANCE = 0.01;
    private final TimedServo servo = new TimedServo(HardwareNames.DEFLECTOR, 1.0);

    @Override
    public Command getDefaultCommand() { return infinite(this::stow); }

    public void reset() { servo.reset(); }

    public void stow() { servo.set(FlowerConfig.DEFLECTOR_STOWED, FlowerConfig.DEFLECTOR_RATE); }
    public void deploy() { servo.set(FlowerConfig.DEFLECTOR_DEPLOYED, FlowerConfig.DEFLECTOR_RATE); }

    /** 마지막 명령 위치에 도착했는지. */
    public boolean settled() { return servo.atTarget(FlowerConfig.DEFLECTOR_RATE, TOLERANCE); }
}
