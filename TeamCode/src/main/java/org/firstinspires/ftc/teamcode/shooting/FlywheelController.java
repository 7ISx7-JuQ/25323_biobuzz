package org.firstinspires.ftc.teamcode.shooting;

import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.util.MathUtil;

/** 플라이휠 속도 제어: 필요한 전압을 계산한 뒤 배터리 전압으로 나눠서, 배터리가 떨어져도 같은 속도를 낸다. */
public final class FlywheelController {
    private FlywheelController() { }

    /** @return 모터 파워 0~1. 역방향 파워로 급제동하지 않는다. */
    public static double power(double targetRpm, double measuredRpm, double batteryVolts) {
        if (targetRpm <= 0) return 0;
        double volts = ShooterConfig.KS + ShooterConfig.KV * targetRpm
                + ShooterConfig.KP * (targetRpm - measuredRpm);
        return MathUtil.clamp(volts / Math.max(batteryVolts, 6), 0, 1);
    }
}
