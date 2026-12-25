package org.firstinspires.ftc.teamcode.config;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.Servo;

import java.util.ArrayList;
import java.util.List;

/**
 * 하드웨어 이름과 포트. 이름은 여기 한 곳에서만 정한다.
 * Driver Station > Configure Robot 에 아래 표 그대로 등록할 것 (대소문자까지 같아야 함).
 * 아직 안 만든 장치도 이름은 등록해 두어야 OpMode 가 시작된다 (빈 포트여도 됨).
 *
 * <pre>
 * Control Hub
 *   Motors     0 fl   1 rl   2 fr   3 rr        goBILDA 5203 (구동)
 *   Servos     0 turret     Servo  ★ Axon 위치 모드. 예전 등록(Continuous Rotation Servo)에서 바꿀 것
 *              1 blocker    Servo  goBILDA 300°
 *              2 wedge      Servo  goBILDA 5-turn
 *              3 hood       Servo  (임의 배정 — 미제작)
 *              4 aperture   Servo  (임의 배정 — 미제작, 발사 통로 크기)
 *              5 deflector  Servo  (임의 배정 — 미제작, 플라워 격추 차단판)
 *   I2C bus 1  pinpoint     goBILDA Pinpoint
 *
 * Expansion Hub
 *   Motors     0 shooter    goBILDA 5203 6000rpm
 *              1 intake     goBILDA 5203 1150rpm (줍기 + 슈터로 피딩)
 *   Servos     0 led        Servo  goBILDA RGB Indicator Light (맨 위 공 색 표시. 없어도 실행됨)
 *   I2C bus 0~3  color0 ~ color3   REV Color Sensor V3 (임의 배정 — 미제작)
 *                color0 = 슈터 바로 앞, color3 = 인테이크 쪽 끝. 주소가 같아서 버스를 하나씩 따로 써야 한다.
 * </pre>
 * 규칙 R503: 모터 8개·서보 8개까지. 지금 모터 6개, 서보 6개 (표시등은 서보가 아님).
 */
public final class HardwareNames {
    private HardwareNames() { }

    public static final String FRONT_LEFT = "fl";
    public static final String BACK_LEFT = "rl";
    public static final String FRONT_RIGHT = "fr";
    public static final String BACK_RIGHT = "rr";
    public static final String PINPOINT = "pinpoint";

    public static final String SHOOTER = "shooter";
    public static final String INTAKE = "intake";

    public static final String TURRET = "turret";
    public static final String BLOCKER = "blocker";
    public static final String WEDGE = "wedge";
    public static final String HOOD = "hood";
    public static final String APERTURE = "aperture";
    public static final String DEFLECTOR = "deflector";

    /** 표시용이라 {@link #findMissing} 에서 검사하지 않는다. */
    public static final String STATUS_LIGHT = "led";

    private static final String[] COLOR_SENSORS = {"color0", "color1", "color2", "color3"};

    private static final String[] MOTORS = {
            FRONT_LEFT, BACK_LEFT, FRONT_RIGHT, BACK_RIGHT, SHOOTER, INTAKE};
    private static final String[] SERVOS = {TURRET, BLOCKER, WEDGE, HOOD, APERTURE, DEFLECTOR};

    public static String[] motors() { return MOTORS.clone(); }
    public static String[] servos() { return SERVOS.clone(); }
    public static String[] colorSensors() { return COLOR_SENSORS.clone(); }

    /** 등록 안 됐거나 종류가 틀린 장치 목록. 비어 있으면 정상. */
    public static List<String> findMissing(HardwareMap map) {
        List<String> missing = new ArrayList<>();
        for (String n : MOTORS) if (map.tryGet(DcMotorEx.class, n) == null) missing.add(n + " (Motor)");
        for (String n : SERVOS) if (map.tryGet(Servo.class, n) == null) missing.add(n + " (Servo)");
        for (String n : COLOR_SENSORS) {
            if (map.tryGet(NormalizedColorSensor.class, n) == null) missing.add(n + " (REV Color Sensor V3)");
        }
        if (map.tryGet(GoBildaPinpointDriver.class, PINPOINT) == null) missing.add(PINPOINT + " (Pinpoint)");
        return missing;
    }

    /** 빠진 장치가 있으면 무엇이 빠졌는지 한 번에 알려 주고 시작을 막는다. */
    public static void requireAll(HardwareMap map) {
        List<String> missing = findMissing(map);
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Configure Robot 에 없거나 종류가 다른 장치: " + missing
                    + "  (config/HardwareNames 의 표대로 등록하세요)");
        }
    }
}
