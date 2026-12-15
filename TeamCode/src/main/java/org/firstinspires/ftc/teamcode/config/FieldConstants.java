package org.firstinspires.ftc.teamcode.config;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.game.Alliance;
import org.firstinspires.ftc.teamcode.game.HiveCell;
import org.firstinspires.ftc.teamcode.util.MathUtil;

/**
 * BIOBUZZ 필드 치수 (Competition Manual TU13, 9장). 단위 inch / rad.
 *
 * <pre>
 *  좌표계: 관중석에서 봤을 때 왼쪽 아래 모서리가 (0, 0), 오른쪽 = +x, 관중석 반대쪽 = +y. 0° = +x, 반시계 = +.
 *  RED ALLIANCE AREA 는 왼쪽(x &lt; 0), BLUE 는 오른쪽. 필드는 가운데 기준 180° 회전 대칭이다.
 * </pre>
 * 모든 위치는 RED 기준으로만 적고 {@link #forAlliance} 로 BLUE 값을 얻는다.
 */
public final class FieldConstants {
    private FieldConstants() { }

    public static final double SIZE = 144.0;
    public static final double CENTER = SIZE / 2;

    /** HIVE 두 개의 중심 간격 25.5 in (그림 9-10) → RED 중심 x = 72 − 12.75. */
    public static final double RED_HIVE_X = CENTER - 25.5 / 2;
    /**
     * 위를 향한 CELL 입구 중심의 회전축 기준 수평 거리.
     * 축에서 입구까지 42.91/2 in, 30° 기울기, 입구 높이 53.5~65.6 in (그림 9-9, 9-10)로 계산. 중심 높이는 약 59.6 in.
     */
    public static final double CELL_OPENING_OFFSET = 15.77;

    /** HIVE 프레임 바닥 (72, 72) 중심, x 폭 × y 깊이 (그림 9-8). */
    public static final double FRAME_WIDTH = 49.46, FRAME_DEPTH = 38.95;

    /**
     * RED ALLIANCE AREA 쪽 벽의 FLOWER 중심. 벽에서의 거리 3 in 는 그림 9-2 에서 읽은 값이라 ±1 in 오차가 있다.
     * RED 진영의 다른 FLOWER 는 (48, 141).
     */
    public static final Pose RED_SIDE_FLOWER = new Pose(3, 48, 0);

    /** RED LOADING ZONE: x 0~11, y 96~119 (TILE A5). */
    public static final double LOADING_ZONE_DEPTH = 11, LOADING_ZONE_MIN_Y = 96, LOADING_ZONE_MAX_Y = 119;

    /** RED 기준 자세를 해당 동맹 자세로 바꾼다 (BLUE = 필드 중심 180° 회전). */
    public static Pose forAlliance(Pose red, Alliance alliance) {
        if (alliance == Alliance.RED) return red;
        return new Pose(SIZE - red.x(), SIZE - red.y(), MathUtil.wrapRadians(red.heading() + Math.PI));
    }

    /** CELL 이 위를 향했을 때 입구 중심 위치. heading = 입구가 바라보는 방향 (이쪽에서 쏴야 들어간다). */
    public static Pose cellOpening(Alliance alliance, HiveCell cell) {
        double x = alliance == Alliance.RED ? RED_HIVE_X : SIZE - RED_HIVE_X;
        double side = cell == HiveCell.AUDIENCE ? -1 : 1;
        return new Pose(x, CENTER + side * CELL_OPENING_OFFSET, side * Math.PI / 2);
    }
}
