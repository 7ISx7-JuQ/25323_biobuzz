package org.firstinspires.ftc.teamcode.config;

import com.bylazar.configurables.annotations.Configurable;

/** 플라이휠 · 터렛 · 후드 · 발사 순서. RPM 은 모두 "모터 축" 기준이다. "임의"는 측정 전 값. */
@Configurable
public class ShooterConfig {
    // ── 플라이휠 (goBILDA 6000rpm, 28 ticks/회전) ──
    public static boolean FLYWHEEL_REVERSED = true;    // 11/21 측정
    public static double TICKS_PER_REV = 28;
    /** 예열 (11/21: 650 ticks/s ≈ 1400 rpm). */
    public static double IDLE_RPM = 1400;
    /** 전압 = KS + KV·목표 + KP·오차. KV 는 11/21 측정 최고속(12V, 2210 ticks/s ≈ 4736 rpm)에서 계산. */
    public static double KS = 0.0, KV = 0.00253, KP = 0.02;
    /** 이 오차 안이면 발사 시작 / 급탄 유지 (rpm). 11/21 값 50·75 ticks/s 를 환산. */
    public static double READY_TOLERANCE_RPM = 107, FEED_TOLERANCE_RPM = 160;

    // ── 터렛 ──
    /** Axon MAX 신호 범위 (µs). */
    public static double TURRET_PWM_MIN = 500, TURRET_PWM_MAX = 2500;
    /** 터렛이 로봇 앞(인테이크 방향)을 볼 때 서보 위치. (예전 터렛은 0.268) */
    public static double TURRET_CENTER = 0.5;          // 임의
    /** 서보 위치 1.0 당 터렛 회전 각도 (°). 뒤(180°)를 조준해야 하므로 ±180° 를 넘어야 한다. (예전 터렛은 약 123) */
    public static double TURRET_DEG_PER_UNIT = 400;    // 임의
    /** 위치 숫자가 커질 때 시계 방향으로 돌면 true. */
    public static boolean TURRET_REVERSED = false;
    public static double TURRET_MIN = 0.0, TURRET_MAX = 1.0;
    public static double TURRET_RATE = 0.5;            // 임의 (위치/초, 실제보다 느리게 잡을수록 안전)
    public static double TURRET_TOLERANCE_DEG = 2.0;
    /** 로봇 중심(Pinpoint 기준점)에서 터렛 회전축까지 (inch, 앞 + / 왼쪽 +). */
    public static double TURRET_OFFSET_X = 0, TURRET_OFFSET_Y = 0;   // 임의

    // ── 후드 ──
    public static double HOOD_MIN = 0.0, HOOD_MAX = 1.0;  // 임의
    public static double HOOD_RATE = 0.67;                // 임의

    // ── 이동 중 발사 ──
    /** 끄면 거의 멈춘 상태에서만 발사한다. */
    public static boolean SHOOT_ON_MOVE = true;
    /** 끌고 가는 속도 보정 세기. 1.0 = 계산 그대로. 실제로 쏴 보며 맞춘다. */
    public static double LEAD_GAIN = 1.0;
    /** 센서 → 발사까지 지연 (초). 이만큼 앞의 위치로 계산한다. */
    public static double LATENCY_S = 0.05;             // 임의
    /** 발사를 허용하는 최고 속도 (inch/s). */
    public static double MAX_MOVING_SPEED = 30, MAX_STATIONARY_SPEED = 4;

    /** CELL 입구 평면에서 최소 이만큼 앞에 있어야 발사 (inch). 뒤쪽에서 쏘면 CELL 바깥을 맞힌다 (G417). */
    public static double MIN_FRONT_DISTANCE = 12;

    // ── 발사 순서 ──
    /** 공이 다 나간 뒤 자동 종료까지 기다리는 시간 (초). */
    public static double EMPTY_CONFIRM_S = 0.4;
}
