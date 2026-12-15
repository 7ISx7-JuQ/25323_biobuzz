package org.firstinspires.ftc.teamcode.shooting;

/** 지금 쏜다면 필요한 값. {@link #blockedReason} 이 null 이면 쏴도 된다. */
public final class ShotPlan {
    /** 로봇 앞 기준 터렛 각도 (rad, 반시계 +). */
    public final double turretAngle;
    public final double rpm, hood;
    /** 실제 목표까지 거리 (inch). 거리로 정하지 않는 발사면 NaN. */
    public final double distance;
    /** 쏘면 안 되는 이유. 없으면 null. */
    public final String blockedReason;

    public ShotPlan(double turretAngle, double rpm, double hood, double distance, String blockedReason) {
        this.turretAngle = turretAngle;
        this.rpm = rpm;
        this.hood = hood;
        this.distance = distance;
        this.blockedReason = blockedReason;
    }

    public boolean allowed() { return blockedReason == null; }

    /** 조준은 그대로 두고 RPM·후드만 바꾼 계획 (발사 데이터 수집용). */
    public ShotPlan withManual(double rpm, double hood) {
        return new ShotPlan(turretAngle, rpm, hood, distance, null);
    }
}
