package org.firstinspires.ftc.teamcode.config;

import com.bylazar.configurables.annotations.Configurable;

/**
 * 쐐기 위치 (11/21 측정). 5-turn 서보라 0.01 = 약 18° 다. 조금씩만 바꿀 것.
 * 숫자가 커질수록 접힌다: EXTEND → SHOOT → STOW → INIT.
 */
@Configurable
public class WedgeConfig {
    public static double EXTEND = 0.519, SHOOT = 0.577, STOW = 0.595;
    /** 시작 자세용 최대 높이. ⚠ 터렛이 정면일 때 보내면 부딪힐 수 있다 (robot/StartPose 만 사용). */
    public static double INIT = 0.618;
    public static double RATE = 0.15;

    /** 오토 INIT 때 쐐기를 INIT 높이까지 올릴지. 새 터렛의 각도 값을 측정한 뒤 true 로 바꾼다. */
    public static boolean RAISE_AT_INIT = false;
    /** 쐐기를 올리기 전에 터렛을 돌려 둘 각도 (°, 반시계 +). */
    public static double INIT_TURRET_DEG = 90;
}
