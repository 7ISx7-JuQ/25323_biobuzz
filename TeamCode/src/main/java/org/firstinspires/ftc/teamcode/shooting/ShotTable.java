package org.firstinspires.ftc.teamcode.shooting;

import org.firstinspires.ftc.teamcode.util.MathUtil;

import java.util.Map;
import java.util.TreeMap;

/** 거리(inch) → 발사 값 표. 측정한 점 사이는 직선으로 잇고, 범위 밖은 가장 가까운 끝 값을 쓴다. */
public class ShotTable {
    private final TreeMap<Double, ShotParameters> rows = new TreeMap<>();

    public ShotTable add(double distance, double rpm, double hood, double flightTime) {
        rows.put(distance, new ShotParameters(rpm, hood, flightTime));
        return this;
    }

    public boolean inRange(double distance) {
        return !rows.isEmpty() && distance >= rows.firstKey() && distance <= rows.lastKey();
    }

    public ShotParameters get(double distance) {
        Map.Entry<Double, ShotParameters> lo = rows.floorEntry(distance), hi = rows.ceilingEntry(distance);
        if (lo == null && hi == null) throw new IllegalStateException("ShotTable 이 비어 있음");
        if (lo == null) return hi.getValue();
        if (hi == null || lo.getKey().equals(hi.getKey())) return lo.getValue();
        double t = (distance - lo.getKey()) / (hi.getKey() - lo.getKey());
        ShotParameters a = lo.getValue(), b = hi.getValue();
        return new ShotParameters(
                MathUtil.lerp(a.rpm, b.rpm, t),
                MathUtil.lerp(a.hood, b.hood, t),
                MathUtil.lerp(a.flightTime, b.flightTime, t));
    }
}
