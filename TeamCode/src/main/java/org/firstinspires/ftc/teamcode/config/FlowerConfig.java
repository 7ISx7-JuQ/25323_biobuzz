package org.firstinspires.ftc.teamcode.config;

import com.bylazar.configurables.annotations.Configurable;

/** 플라워 득점: 차단판을 펴고 터렛을 뒤로 돌려 쏘면, 공이 차단판에 맞고 플라워로 떨어진다. 전부 임의 값. */
@Configurable
public class FlowerConfig {
    public static double DEFLECTOR_STOWED = 0.10, DEFLECTOR_DEPLOYED = 0.60;
    public static double DEFLECTOR_RATE = 0.67;

    public static double TURRET_DEG = 180;
    public static double POLLEN_RPM = 1500, NECTAR_RPM = 1600;
    public static double HOOD = 0.2;

    /** 규칙 G410: 마지막 60초 전에는 플라워에 넣을 수 없다. 연습 때만 false. */
    public static boolean TIME_LOCK = true;
    /** TeleOp 120초 중 이 시간이 지나야 풀린다. 시계 오차를 생각해 1초 여유를 둔다. */
    public static double UNLOCK_AFTER_S = 61;
}
