package org.firstinspires.ftc.teamcode.config;

import org.firstinspires.ftc.teamcode.game.BallType;
import org.firstinspires.ftc.teamcode.shooting.ShotTable;

/**
 * 거리별 발사 값. 거리 = 터렛 중심 ~ CELL 입구 중심 (수평, inch).
 *
 * ⚠ 전부 임시 값이다. 실측은 한 점뿐이다 (11/21: 약 46 in 에서 1350 ticks/s ≈ 2893 rpm, POLLEN).
 *   나머지는 발사각 65°·높이차 46 in 로 가정한 포물선 계산으로 늘린 것이고, 후드는 미제작이라 고정값이다.
 *   "Shot Data Collect" 로 모은 값으로 바꿀 것. NECTAR 는 더 크고 무거우므로 반드시 따로 측정한다.
 */
public final class ShotTables {
    private ShotTables() { }

    private static final ShotTable POLLEN = new ShotTable()
            .add(36, 2940, 0.5, 0.40)
            .add(46, 2893, 0.5, 0.52)
            .add(60, 3010, 0.5, 0.66)
            .add(72, 3155, 0.5, 0.75)
            .add(84, 3310, 0.5, 0.83);

    private static final ShotTable NECTAR = new ShotTable()
            .add(36, 2940, 0.5, 0.40)
            .add(46, 2893, 0.5, 0.52)
            .add(60, 3010, 0.5, 0.66)
            .add(72, 3155, 0.5, 0.75)
            .add(84, 3310, 0.5, 0.83);

    public static ShotTable of(BallType type) { return type.isNectar() ? NECTAR : POLLEN; }
}
