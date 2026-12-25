package org.firstinspires.ftc.teamcode.game;

/** 슬롯에 있는 공. POLLEN = 노랑 2.8 in, NECTAR = 동맹 색 3.6 in. */
public enum BallType {
    EMPTY, POLLEN, RED_NECTAR, BLUE_NECTAR;

    public boolean isNectar() { return this == RED_NECTAR || this == BLUE_NECTAR; }

    /** 상대 NECTAR 는 가지고 있으면 안 된다 (G408). */
    public boolean isOpponentOf(Alliance alliance) {
        return this == (alliance == Alliance.RED ? BLUE_NECTAR : RED_NECTAR);
    }
}
