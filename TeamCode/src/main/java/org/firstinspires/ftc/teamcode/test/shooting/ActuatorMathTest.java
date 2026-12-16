package org.firstinspires.ftc.teamcode.test.shooting;

import static org.junit.Assert.*;

import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.shooting.FlywheelController;
import org.firstinspires.ftc.teamcode.shooting.TurretMapping;
import org.junit.Test;

public class ActuatorMathTest {
    private static double deg(double position) {
        return (position - ShooterConfig.TURRET_CENTER) * ShooterConfig.TURRET_DEG_PER_UNIT;
    }

    @Test public void turretReachesEveryDirectionIncludingRear() {
        for (int a = -180; a <= 180; a += 5) {
            double pos = TurretMapping.toPosition(Math.toRadians(a), 0.5);
            assertFalse("갈 수 없는 각도 " + a, Double.isNaN(pos));
            assertEquals(0, Math.IEEEremainder(deg(pos) - a, 360), 1e-6);
        }
    }

    @Test public void turretPicksNearerOfTwoPositionsNearRear() {
        assertEquals(185, deg(TurretMapping.toPosition(Math.toRadians(-175), 0.95)), 1e-6);
        assertEquals(-175, deg(TurretMapping.toPosition(Math.toRadians(-175), 0.1)), 1e-6);
    }

    @Test public void unreachableAngleIsReported() {
        double saved = ShooterConfig.TURRET_DEG_PER_UNIT;
        try {
            ShooterConfig.TURRET_DEG_PER_UNIT = 123;      // 예전 터렛
            assertTrue(Double.isNaN(TurretMapping.toPosition(Math.PI, 0.5)));
            assertEquals(0, TurretMapping.nearestLimit(-Math.PI / 2), 1e-9);
        } finally {
            ShooterConfig.TURRET_DEG_PER_UNIT = saved;
        }
    }

    @Test public void flywheelCompensatesBatteryAndNeverReverses() {
        double full = FlywheelController.power(2893, 2893, 13), low = FlywheelController.power(2893, 2893, 11);
        assertEquals(full * 13, low * 11, 1e-9);
        assertEquals(0, FlywheelController.power(1400, 4000, 12), 0);
        assertEquals(0, FlywheelController.power(0, 2000, 12), 0);
        assertEquals(1, FlywheelController.power(3000, 0, 12), 0);
    }
}
