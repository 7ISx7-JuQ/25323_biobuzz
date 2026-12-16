package org.firstinspires.ftc.teamcode.config;

import com.bylazar.configurables.annotations.Configurable;

/** 인테이크(피딩 겸용) · 블로커 · 통로 크기 · 컬러센서. "임의"는 아직 안 만든 장치라 측정 전 값이다. */
@Configurable
public class IntakeConfig {
    public static boolean INTAKE_REVERSED = true;      // 11/21 측정
    /** 인테이크 모터 하나가 줍기와 슈터로의 피딩을 모두 한다. 줍기 / 배출 파워. */
    public static double INTAKE_POWER = 0.8;
    public static double INTAKE_EJECT_POWER = -0.5;
    /** 블로커 앞으로 한 칸 당기는 파워 / 발사할 때 슈터로 밀어 넣는 파워. */
    public static double INTAKE_INDEX_POWER = 0.35;    // 임의
    public static double INTAKE_FIRE_POWER = 0.7;      // 11/21 측정

    /** 블로커 (11/21 측정). 이동 속도 = 위치/초. */
    public static double GATE_OPEN = 0.700, GATE_CLOSED = 0.600;
    public static double GATE_RATE = 0.67;

    /** 통로 크기 서보 위치. */
    public static double APERTURE_POLLEN = 0.40, APERTURE_NECTAR = 0.60;   // 임의
    public static double APERTURE_RATE = 0.67;                             // 임의

    /** 규칙 G407: 동시에 4개까지. */
    public static int MAX_BALLS = 4;
    /** 상대 NECTAR 가 입구 칸에서 사라진 뒤 더 뱉는 시간 (초, G408). 길면 뒤에 있는 우리 공까지 나간다. */
    public static double REJECT_TIME_S = 0.3;          // 임의

    /** 이 거리(cm)보다 가까우면 공이 있다고 본다. */
    public static double BALL_DISTANCE_CM = 4.0;       // 임의
    public static double COLOR_GAIN = 10;              // 임의
    /** 색 기준 (hue °). 가장 가까운 색으로 판정한다. */
    public static double HUE_POLLEN = 65, HUE_RED = 5, HUE_BLUE = 220;     // 임의
    /** 연속 몇 번 같은 값이어야 인정하는지. 공에 구멍이 있어서 "없음"은 더 오래 확인한다. */
    public static int SAMPLES_PRESENT = 2, SAMPLES_EMPTY = 3;
}
