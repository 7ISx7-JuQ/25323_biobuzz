package org.firstinspires.ftc.teamcode.test.game;

import static org.junit.Assert.*;

import org.firstinspires.ftc.teamcode.game.Alliance;
import org.firstinspires.ftc.teamcode.game.BallClassifier;
import org.firstinspires.ftc.teamcode.game.BallInventory;
import org.firstinspires.ftc.teamcode.game.BallType;
import org.junit.Test;

public class BallTest {
    private static void settle(BallInventory inv, int slot, BallType type) {
        for (int i = 0; i < 3; i++) inv.update(slot, type);
    }

    @Test public void classifiesByHueAndDistance() {
        assertEquals(BallType.POLLEN, BallClassifier.classify(0.02, 0.019, 0.004, 1));
        assertEquals(BallType.RED_NECTAR, BallClassifier.classify(0.02, 0.004, 0.005, 1));
        assertEquals(BallType.BLUE_NECTAR, BallClassifier.classify(0.003, 0.006, 0.02, 1));
        assertEquals(BallType.EMPTY, BallClassifier.classify(0.02, 0.019, 0.004, 9));
        assertEquals(BallType.EMPTY, BallClassifier.classify(0.02, 0.019, 0.004, Double.NaN));
    }

    @Test public void ignoresSingleNoisySamples() {
        BallInventory inv = new BallInventory(4);
        inv.update(0, BallType.POLLEN);
        assertEquals(0, inv.count());
        inv.update(0, BallType.POLLEN);
        assertEquals(1, inv.count());
        inv.update(0, BallType.EMPTY);          // 구멍을 지나간 한 번
        inv.update(0, BallType.POLLEN);
        inv.update(0, BallType.EMPTY);
        inv.update(0, BallType.EMPTY);
        assertEquals(1, inv.count());
        inv.update(0, BallType.EMPTY);
        assertEquals(0, inv.count());
    }

    @Test public void reportsNextMixedAndOpponent() {
        BallInventory inv = new BallInventory(4);
        assertEquals(BallType.EMPTY, inv.next());
        settle(inv, 3, BallType.BLUE_NECTAR);
        settle(inv, 1, BallType.POLLEN);
        assertEquals(BallType.POLLEN, inv.next());
        assertTrue(inv.mixed());
        assertTrue(inv.hasOpponentNectar(Alliance.RED));
        assertFalse(inv.hasOpponentNectar(Alliance.BLUE));
    }
}
