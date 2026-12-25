package org.firstinspires.ftc.teamcode.shooting;

/** 한 거리에서 쏘는 데 필요한 값: 모터 RPM, 후드 서보 위치(0~1), 비행 시간(초). */
public final class ShotParameters {
    public final double rpm, hood, flightTime;

    public ShotParameters(double rpm, double hood, double flightTime) {
        this.rpm = rpm;
        this.hood = hood;
        this.flightTime = flightTime;
    }
}
