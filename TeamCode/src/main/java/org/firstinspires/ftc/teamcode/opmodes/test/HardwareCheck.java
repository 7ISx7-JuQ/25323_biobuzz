package org.firstinspires.ftc.teamcode.opmodes.test;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.config.FlowerConfig;
import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.IntakeConfig;
import org.firstinspires.ftc.teamcode.config.LightConfig;
import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.config.WedgeConfig;
import org.firstinspires.ftc.teamcode.game.BallClassifier;
import org.firstinspires.ftc.teamcode.util.MathUtil;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 장치를 하나씩 움직여 배선·방향·서보 위치를 확인한다. 로봇 코드를 거치지 않으므로 일부 장치가 없어도 실행된다.
 * 방향 반전은 적용하지 않은 값이다.
 *
 * <pre>
 * gamepad1  D-pad 위/아래 = 장치 고르기
 *           모터: A = +30%, B = −30% (누르는 동안)
 *           서보: X = 시작 위치로 켜기, D-pad 좌/우 = ∓0.01, LB/RB = ∓0.001
 * </pre>
 * led 는 공 색 표시등이다. 위치 값을 바꾸면 색이 바뀐다 (값은 LightConfig).
 * ⚠ 쐐기는 5-turn 서보라 0.01 이 약 18° 다. 쐐기가 STOW 보다 높으면 터렛을 돌리지 말 것.
 */
@TeleOp(name = "Hardware Check", group = "Test")
public class HardwareCheck extends LinearOpMode {
    private static final double TEST_POWER = 0.3;

    @Override
    public void runOpMode() {
        List<String> names = new ArrayList<>();
        Map<String, DcMotorEx> motors = new LinkedHashMap<>();
        Map<String, Servo> servos = new LinkedHashMap<>();
        Map<String, Double> positions = new LinkedHashMap<>();
        for (String n : HardwareNames.motors()) {
            names.add(n);
            motors.put(n, hardwareMap.tryGet(DcMotorEx.class, n));
        }
        for (String n : HardwareNames.servos()) {
            names.add(n);
            servos.put(n, hardwareMap.tryGet(Servo.class, n));
        }
        names.add(HardwareNames.STATUS_LIGHT);
        servos.put(HardwareNames.STATUS_LIGHT, hardwareMap.tryGet(Servo.class, HardwareNames.STATUS_LIGHT));
        Servo turret = servos.get(HardwareNames.TURRET);
        if (turret instanceof PwmControl) {
            ((PwmControl) turret).setPwmRange(new PwmControl.PwmRange(
                    ShooterConfig.TURRET_PWM_MIN, ShooterConfig.TURRET_PWM_MAX));
        }

        telemetry.addData("등록 안 된 장치", HardwareNames.findMissing(hardwareMap));
        telemetry.update();
        waitForStart();

        int selected = 0;
        while (opModeIsActive()) {
            if (gamepad1.dpadDownWasPressed()) selected = (selected + 1) % names.size();
            if (gamepad1.dpadUpWasPressed()) selected = (selected + names.size() - 1) % names.size();
            String current = names.get(selected);

            double power = gamepad1.a ? TEST_POWER : gamepad1.b ? -TEST_POWER : 0;
            for (Map.Entry<String, DcMotorEx> e : motors.entrySet()) {
                if (e.getValue() != null) e.getValue().setPower(e.getKey().equals(current) ? power : 0);
            }

            double step = 0;
            if (gamepad1.dpadRightWasPressed()) step += 0.01;
            if (gamepad1.dpadLeftWasPressed()) step -= 0.01;
            if (gamepad1.rightBumperWasPressed()) step += 0.001;
            if (gamepad1.leftBumperWasPressed()) step -= 0.001;
            boolean enable = gamepad1.xWasPressed();
            Servo servo = servos.get(current);
            if (servo != null) {
                if (enable) positions.put(current, startPosition(current));
                else if (positions.containsKey(current)) {
                    positions.put(current, MathUtil.clamp(positions.get(current) + step, 0, 1));
                }
                if (positions.containsKey(current)) servo.setPosition(positions.get(current));
            }

            for (String n : names) {
                String value;
                if (motors.containsKey(n)) {
                    DcMotorEx m = motors.get(n);
                    value = m == null ? "없음" : String.format("위치 %d  속도 %.0f", m.getCurrentPosition(), m.getVelocity());
                } else {
                    value = servos.get(n) == null ? "없음"
                            : positions.containsKey(n) ? String.format("%.3f", positions.get(n)) : "꺼짐 (X 로 켜기)";
                }
                telemetry.addData((n.equals(current) ? "▶ " : "   ") + n, value);
            }
            for (String n : HardwareNames.colorSensors()) telemetry.addData(n, readColor(n));
            telemetry.update();
        }
    }

    private String readColor(String name) {
        NormalizedColorSensor sensor = hardwareMap.tryGet(NormalizedColorSensor.class, name);
        if (sensor == null) return "없음";
        sensor.setGain((float) IntakeConfig.COLOR_GAIN);
        NormalizedRGBA c = sensor.getNormalizedColors();
        double cm = sensor instanceof DistanceSensor
                ? ((DistanceSensor) sensor).getDistance(DistanceUnit.CM) : Double.NaN;
        return String.format("%s  hue %.0f°  %.1f cm",
                BallClassifier.classify(c.red, c.green, c.blue, cm), BallClassifier.hue(c.red, c.green, c.blue), cm);
    }

    /** 처음 켤 때 보낼 안전한 위치. */
    private static double startPosition(String name) {
        switch (name) {
            case HardwareNames.WEDGE: return WedgeConfig.STOW;
            case HardwareNames.BLOCKER: return IntakeConfig.GATE_CLOSED;
            case HardwareNames.TURRET: return ShooterConfig.TURRET_CENTER;
            case HardwareNames.APERTURE: return IntakeConfig.APERTURE_POLLEN;
            case HardwareNames.DEFLECTOR: return FlowerConfig.DEFLECTOR_STOWED;
            case HardwareNames.STATUS_LIGHT: return LightConfig.YELLOW;
            default: return 0.5;
        }
    }
}
