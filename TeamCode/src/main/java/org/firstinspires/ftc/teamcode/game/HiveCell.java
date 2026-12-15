package org.firstinspires.ftc.teamcode.game;

/** HIVE 의 두 CELL. TIP 이 될 때마다 위를 향하는 쪽이 바뀌고, 위를 향한 CELL 에만 쏠 수 있다 (G417). */
public enum HiveCell {
    /** 관중석 쪽 (y 가 작은 쪽). */
    AUDIENCE,
    /** 관중석 반대쪽 (y 가 큰 쪽). */
    FAR;

    public HiveCell other() { return this == AUDIENCE ? FAR : AUDIENCE; }
}
