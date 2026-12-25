package org.firstinspires.ftc.teamcode.config;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;

/**
 * 오토 위치와 시간. RED 기준 (BLUE 는 자동으로 180° 회전). 단위 inch, °.
 * 시작 위치는 미정이라 11/21 대회 위치(RED GARDEN 벽에 붙여 필드 안쪽을 봄)를 임시로 쓴다.
 * 오토 중에는 자기 진영(RED x &lt; 72)을 벗어나지 않는다 (G402).
 */
@Configurable
public class AutoConfig {
    public static double START_X = 60, START_Y = 10, START_HEADING = 90;

    /** 첫 번째 발사 위치. */
    public static double SHOOT1_X = 56, SHOOT1_Y = 16, SHOOT1_HEADING = 90;

    /** 플라워(3, 48) 앞에 서는 위치와, 쐐기를 넣으러 천천히 들어가는 위치. */
    public static double FLOWER_APPROACH_X = 24, FLOWER_X = 15, FLOWER_Y = 48, FLOWER_HEADING = 180;
    public static double FLOWER_COLLECT_S = 2.5;

    /** 두 번째 발사 위치: 관중석 쪽 CELL 용 / 첫 발사로 TIP 이 됐을 때의 반대쪽 CELL 용. */
    public static double SHOOT2_X = 36, SHOOT2_Y = 20;
    public static double SHOOT2_FAR_X = 36, SHOOT2_FAR_Y = 124;
    public static double SHOOT2_HEADING = 90;
    /** 첫 발사로 HIVE 가 TIP 된다고 보면 true → 두 번째는 반대쪽 CELL 로 쏜다. */
    public static boolean TIP_AFTER_FIRST = false;

    /** LOADING ZONE(x 0~11, y 96~119)에 걸치되 벽에는 안 닿는 위치 (LEAVE + PARK). */
    public static double PARK_X = 14, PARK_Y = 107, PARK_HEADING = 90;

    public static double SHOOT_TIMEOUT_S = 6.0;
    /** 이 시간이 되면 하던 일을 멈추고 주차하러 간다 (오토 30초). */
    public static double PARK_BY_S = 24.0;

    public static Pose pose(double x, double y, double headingDeg) {
        return new Pose(x, y, Math.toRadians(headingDeg));
    }

    public static Pose start() { return pose(START_X, START_Y, START_HEADING); }
}
