package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.*;

import org.firstinspires.ftc.teamcode.config.LightConfig;
import org.firstinspires.ftc.teamcode.game.Alliance;
import org.firstinspires.ftc.teamcode.game.BallType;
import org.junit.Test;

public class StatusLightTest {
    private static final double ON = 0, BLINKED = LightConfig.BLINK_S * 1.5;

    private static double at(BallType ball, Alliance alliance, double now) {
        return StatusLight.positionFor(ball, alliance, now);
    }

    @Test public void showsBallColorSteadily() {
        for (double now : new double[]{ON, BLINKED}) {
            assertEquals(LightConfig.OFF, at(BallType.EMPTY, Alliance.RED, now), 0);
            assertEquals(LightConfig.YELLOW, at(BallType.POLLEN, Alliance.RED, now), 0);
            assertEquals(LightConfig.RED, at(BallType.RED_NECTAR, Alliance.RED, now), 0);
            assertEquals(LightConfig.BLUE, at(BallType.BLUE_NECTAR, Alliance.BLUE, now), 0);
        }
    }

    @Test public void blinksOpponentNectarInItsColor() {
        assertEquals(LightConfig.BLUE, at(BallType.BLUE_NECTAR, Alliance.RED, ON), 0);
        assertEquals(LightConfig.OFF, at(BallType.BLUE_NECTAR, Alliance.RED, BLINKED), 0);
        assertEquals(LightConfig.RED, at(BallType.RED_NECTAR, Alliance.BLUE, ON), 0);
        assertEquals(LightConfig.OFF, at(BallType.RED_NECTAR, Alliance.BLUE, BLINKED), 0);
    }

    /** SDK 기본 서보 신호는 600~2400 µs. 빨강이 꺼짐 경계(1100 µs)보다 확실히 위여야 한다. */
    @Test public void redIsAboveOffThreshold() {
        assertTrue(600 + LightConfig.RED * 1800 > 1100);
    }
}
