package org.firstinspires.ftc.teamcode.game;

public enum Alliance {
    /** RED 드라이버는 필드 왼쪽에서 +x 를 본다. */
    RED(0),
    /** BLUE 드라이버는 필드 오른쪽에서 −x 를 본다. */
    BLUE(Math.PI);

    /** 드라이버가 보는 방향 (필드 좌표, rad). 스틱 "위" 가 이 방향이다. */
    public final double driverHeading;

    Alliance(double driverHeading) { this.driverHeading = driverHeading; }

    /** 경기 시작 때 위를 향해 있는 CELL (매뉴얼 10.3.1: RED = 관중석 쪽, BLUE = 반대쪽). */
    public HiveCell initialUpCell() { return this == RED ? HiveCell.AUDIENCE : HiveCell.FAR; }
}
