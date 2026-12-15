package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.IntakeConfig;

import dev.nextftc.robot.Mechanism;

/** 블로커: 공이 슈터로 넘어가지 않게 막는다. 발사 명령이 열지 않는 한 항상 닫혀 있다. */
public class Gate implements Mechanism {
    private static final double TOLERANCE = 0.005;
    private final TimedServo servo = new TimedServo(HardwareNames.BLOCKER, 0.2);
    private boolean open;

    @Override
    public Command getDefaultCommand() { return infinite(this::close); }

    public void reset() { servo.reset(); }

    public void open() { set(true); }
    public void close() { set(false); }

    private void set(boolean open) {
        this.open = open;
        servo.set(open ? IntakeConfig.GATE_OPEN : IntakeConfig.GATE_CLOSED, IntakeConfig.GATE_RATE);
    }

    /** 다 열렸는지. */
    public boolean isOpen() { return open && servo.atTarget(IntakeConfig.GATE_RATE, TOLERANCE); }
}
