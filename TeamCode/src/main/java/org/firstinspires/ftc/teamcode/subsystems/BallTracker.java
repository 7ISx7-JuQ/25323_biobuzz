package org.firstinspires.ftc.teamcode.subsystems;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.IntakeConfig;
import org.firstinspires.ftc.teamcode.game.BallClassifier;
import org.firstinspires.ftc.teamcode.game.BallInventory;
import org.firstinspires.ftc.teamcode.game.BallType;
import org.firstinspires.ftc.teamcode.robot.MatchState;
import org.firstinspires.ftc.teamcode.util.MathUtil;

import dev.nextftc.hardware.sensors.NextColorDistanceSensor;
import dev.nextftc.hardware.sensors.colors.NextColor;
import dev.nextftc.robot.Mechanism;

/**
 * 경사로 바닥 컬러센서 4개로 공의 종류와 개수를 센다. 0번 = 슈터 바로 앞, 3번 = 인테이크 쪽.
 * I2C 읽기가 느려서 한 루프에 센서 하나씩만 읽는다.
 */
public class BallTracker implements Mechanism {
    private final NextColorDistanceSensor[] sensors;
    private final BallInventory inventory;
    private int nextSensor;
    private boolean bypass;
    private BallType lastType = BallType.POLLEN;
    private double lastSeen;

    public BallTracker() {
        String[] names = HardwareNames.colorSensors();
        sensors = new NextColorDistanceSensor[names.length];
        for (int i = 0; i < names.length; i++) {
            sensors[i] = new NextColorDistanceSensor(names[i], true);
            sensors[i].setGain((float) IntakeConfig.COLOR_GAIN);
        }
        inventory = new BallInventory(names.length);
    }

    public void reset() {
        inventory.clear();
        bypass = false;
        lastType = BallType.POLLEN;
        lastSeen = MathUtil.now();
    }

    @Override
    public void periodic() {
        NextColorDistanceSensor sensor = sensors[nextSensor];
        sensor.update();
        NextColor c = sensor.getColor();
        inventory.update(nextSensor,
                BallClassifier.classify(c.getRed(), c.getGreen(), c.getBlue(), sensor.getDistance()));
        nextSensor = (nextSensor + 1) % sensors.length;

        if (inventory.count() > 0) {
            lastType = inventory.next();
            lastSeen = MathUtil.now();
        }
    }

    /** 센서가 고장났을 때: 개수 제한과 종류 판별을 끄고 "항상 POLLEN 이 있다"고 본다. 개수는 사람이 지켜야 한다. */
    public void toggleBypass() { bypass = !bypass; }
    public boolean bypass() { return bypass; }

    public BallInventory inventory() { return inventory; }

    public boolean isFull() { return !bypass && inventory.count() >= IntakeConfig.MAX_BALLS; }
    public boolean anyBall() { return bypass || inventory.count() > 0; }
    public boolean frontPresent() { return bypass || inventory.get(0) != BallType.EMPTY; }
    public boolean mixed() { return !bypass && inventory.mixed(); }

    /** 다음에 쏠 공. 비어 있으면 마지막에 본 종류. */
    public BallType nextType() { return bypass ? BallType.POLLEN : lastType; }

    /** 다음 공이 상대 NECTAR 가 아닌지. */
    public boolean nextAllowed() { return !nextType().isOpponentOf(MatchState.alliance()); }

    /** 방금 인테이크로 상대 NECTAR 가 들어왔는지. */
    public boolean opponentAtEntry() {
        return !bypass && inventory.get(inventory.size() - 1).isOpponentOf(MatchState.alliance());
    }

    /** 공이 하나도 안 보인 시간 (초). */
    public double emptyTime() { return bypass ? 0 : MathUtil.now() - lastSeen; }
}
