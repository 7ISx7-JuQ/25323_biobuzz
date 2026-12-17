package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.LightConfig;
import org.firstinspires.ftc.teamcode.game.Alliance;
import org.firstinspires.ftc.teamcode.game.BallType;
import org.firstinspires.ftc.teamcode.robot.MatchState;
import org.firstinspires.ftc.teamcode.util.MathUtil;

import dev.nextftc.robot.Mechanism;

/**
 * 발사 대기 중인 공(경사로 맨 위 칸, color0)의 색을 보여 주는 표시등.
 * 노랑 = POLLEN, 빨강/파랑 = NECTAR, 깜빡임 = 상대 NECTAR (배출할 것), 꺼짐 = 빈칸, 흰색 = 센서 무시 중.
 *
 * 표시용이라 등록돼 있지 않아도 로봇은 정상 동작한다.
 */
public class StatusLight implements Mechanism {
    private final BallTracker balls;
    private Servo light;
    private double lastSent;

    public StatusLight(BallTracker balls) { this.balls = balls; }

    public void connect(HardwareMap hardwareMap) {
        light = hardwareMap.tryGet(Servo.class, HardwareNames.STATUS_LIGHT);
        lastSent = Double.NaN;
    }

    @Override
    public void periodic() {
        if (light == null) return;
        double position = balls.bypass() ? LightConfig.WHITE
                : positionFor(balls.inventory().get(0), MatchState.alliance(), MathUtil.now());
        if (position == lastSent) return;       // 색이 바뀔 때만 보낸다
        light.setPosition(position);
        lastSent = position;
    }

    static double positionFor(BallType ball, Alliance alliance, double now) {
        boolean blinkOff = ball.isOpponentOf(alliance) && (long) (now / LightConfig.BLINK_S) % 2 != 0;
        if (blinkOff) return LightConfig.OFF;
        switch (ball) {
            case POLLEN: return LightConfig.YELLOW;
            case RED_NECTAR: return LightConfig.RED;
            case BLUE_NECTAR: return LightConfig.BLUE;
            default: return LightConfig.OFF;
        }
    }
}
