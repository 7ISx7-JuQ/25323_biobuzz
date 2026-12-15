package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.WedgeConfig;

import dev.nextftc.robot.Mechanism;

/** 플라워 아래에서 공을 빼오는 쐐기. 명령이 없으면 접혀 있다(STOW). */
public class Wedge implements Mechanism {
    public enum State {
        /** 내밂 (빼오기). */ EXTEND,
        /** 낮게 접음 (공이 나가는 길을 막지 않는 발사 자세). */ SHOOT,
        /** 높게 접음 (이동). */ STOW,
        /** 시작 자세용 최대 높이. 터렛을 먼저 돌린 뒤에만 쓴다. */ INIT
    }

    private static final double TOLERANCE = 0.003;
    private final TimedServo servo = new TimedServo(HardwareNames.WEDGE, 0.1);
    private State state;
    /** 한 번 STOW 이하로 내려온 것을 확인했는지. 그 뒤로는 INIT 로 올리기 전까지 터렛이 자유롭다. */
    private boolean lowered;

    @Override
    public Command getDefaultCommand() { return infinite(() -> set(State.STOW)); }

    public void reset() {
        servo.reset();
        state = null;
        lowered = false;
    }

    public void set(State state) {
        this.state = state;
        if (state == State.INIT) lowered = false;
        servo.set(positionOf(state), WedgeConfig.RATE);
    }

    public boolean at(State state) {
        return this.state == state && servo.atTarget(WedgeConfig.RATE, TOLERANCE);
    }

    /** 터렛이 돌아도 안 부딪히는지. 위치를 모르거나, 높은 자세에서 내려오는 중이면 false. */
    public boolean clearsTurret() {
        if (!lowered && state != null && state != State.INIT) {
            lowered = servo.atTarget(WedgeConfig.RATE, TOLERANCE);
        }
        return lowered;
    }

    private static double positionOf(State state) {
        switch (state) {
            case EXTEND: return WedgeConfig.EXTEND;
            case SHOOT: return WedgeConfig.SHOOT;
            case INIT: return WedgeConfig.INIT;
            default: return WedgeConfig.STOW;
        }
    }
}
