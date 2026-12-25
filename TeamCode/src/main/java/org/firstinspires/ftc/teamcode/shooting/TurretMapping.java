package org.firstinspires.ftc.teamcode.shooting;

import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.util.MathUtil;

/** 터렛 각도(rad, 로봇 앞 = 0, 반시계 +) ↔ 서보 위치(0~1). */
public final class TurretMapping {
    private TurretMapping() { }

    private static double unitsPerDeg() {
        return (ShooterConfig.TURRET_REVERSED ? -1 : 1) / ShooterConfig.TURRET_DEG_PER_UNIT;
    }

    /** 범위로 자르지 않은 위치 중, 갈 수 있고 지금 위치에서 가장 가까운 것. 갈 수 없는 각도면 NaN. */
    public static double toPosition(double angle, double current) {
        double deg = Math.toDegrees(MathUtil.wrapRadians(angle));
        double best = Double.NaN;
        for (int turn = -1; turn <= 1; turn++) {     // 같은 방향이라도 한 바퀴 다른 위치로 갈 수 있다
            double pos = ShooterConfig.TURRET_CENTER + (deg + 360 * turn) * unitsPerDeg();
            if (pos < ShooterConfig.TURRET_MIN || pos > ShooterConfig.TURRET_MAX) continue;
            if (Double.isNaN(best) || Math.abs(pos - current) < Math.abs(best - current)) best = pos;
        }
        return best;
    }

    /** 갈 수 없는 각도일 때 가장 가까운 끝 위치. */
    public static double nearestLimit(double angle) {
        double pos = ShooterConfig.TURRET_CENTER + Math.toDegrees(MathUtil.wrapRadians(angle)) * unitsPerDeg();
        return MathUtil.clamp(pos, ShooterConfig.TURRET_MIN, ShooterConfig.TURRET_MAX);
    }
}
