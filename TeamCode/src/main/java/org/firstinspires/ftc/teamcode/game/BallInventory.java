package org.firstinspires.ftc.teamcode.game;

import org.firstinspires.ftc.teamcode.config.IntakeConfig;

import java.util.Arrays;

/** 경사로 슬롯 4칸의 상태. 0번 = 슈터 바로 앞(다음에 나갈 공), 마지막 = 인테이크 쪽. */
public class BallInventory {
    private final BallType[] slots, pending;
    private final int[] samples;

    public BallInventory(int slotCount) {
        slots = new BallType[slotCount];
        pending = new BallType[slotCount];
        samples = new int[slotCount];
        clear();
    }

    public void clear() {
        Arrays.fill(slots, BallType.EMPTY);
        Arrays.fill(pending, BallType.EMPTY);
        Arrays.fill(samples, 0);
    }

    /** 센서를 읽을 때마다 호출. 같은 값이 여러 번 이어져야 상태를 바꾼다. */
    public void update(int slot, BallType reading) {
        if (reading == slots[slot]) {
            samples[slot] = 0;
            return;
        }
        samples[slot] = reading == pending[slot] ? samples[slot] + 1 : 1;
        pending[slot] = reading;
        int needed = reading == BallType.EMPTY ? IntakeConfig.SAMPLES_EMPTY : IntakeConfig.SAMPLES_PRESENT;
        if (samples[slot] >= needed) {
            slots[slot] = reading;
            samples[slot] = 0;
        }
    }

    public int size() { return slots.length; }
    public BallType get(int slot) { return slots[slot]; }

    public int count() {
        int n = 0;
        for (BallType t : slots) if (t != BallType.EMPTY) n++;
        return n;
    }

    /** 슈터에 가장 가까운 공. 없으면 EMPTY. */
    public BallType next() {
        for (BallType t : slots) if (t != BallType.EMPTY) return t;
        return BallType.EMPTY;
    }

    /** POLLEN 과 NECTAR 가 섞여 있는지 (크기가 달라 발사 설정을 바꿔야 함). */
    public boolean mixed() {
        boolean pollen = false, nectar = false;
        for (BallType t : slots) {
            pollen |= t == BallType.POLLEN;
            nectar |= t.isNectar();
        }
        return pollen && nectar;
    }

    public boolean hasOpponentNectar(Alliance alliance) {
        for (BallType t : slots) if (t.isOpponentOf(alliance)) return true;
        return false;
    }
}
