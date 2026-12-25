package org.firstinspires.ftc.teamcode.config;

import com.bylazar.configurables.annotations.Configurable;

/** 주행 조작감. 값은 11/21 대회 로봇(archive/legacy/robot/Drive)에서 가져왔다. 파워 단위 0~1, 각도 °. */
@Configurable
public class DriveConfig {
    public static double MAX_SCALE = 0.7;
    /** 느린 모드: MAX_SCALE 에 한 번 더 곱한다. */
    public static double SLOW_SCALE = 0.5;
    /** 옆으로 갈 때 덜 가는 것 보정. 1.0 = 보정 없음. */
    public static double STRAFE_CORRECTION = 1.1;
    public static double STICK_DEADBAND = 0.05;

    /** 이동 가속/감속 제한 (1초에 바뀌는 양). */
    public static double MOVE_ACCEL = 3.0, MOVE_DECEL = 6.0;

    /** D-pad 좌/우로 회전하는 파워. 느린 모드에서는 SLOW_SCALE 을 곱한다. */
    public static double SPIN_POWER = 0.4;
    /** 오른쪽 스틱을 이만큼 이상 밀어야 "그 방향을 봐라"로 본다. */
    public static double AIM_STICK_MIN = 0.6;
    /** 방위 제어: 오차 1°당 파워, 회전 속도 1°/s 당 감속 파워. */
    public static double HEADING_KP = 0.02, HEADING_KD = 0.001;
    public static double HEADING_MAX_TURN = 0.7;
    /** 바닥 마찰을 이기는 최소 파워. */
    public static double HEADING_MIN_TURN = 0.06;
    public static double HEADING_TOLERANCE_DEG = 2.0;
}
