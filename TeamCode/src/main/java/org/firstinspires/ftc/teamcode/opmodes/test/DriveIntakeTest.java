package org.firstinspires.ftc.teamcode.opmodes.test;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.config.DriveConfig;
import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.IntakeConfig;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.MatchState;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.util.MathUtil;

/**
 * 주행과 인테이크만 시험한다. 구동 모터 4개(fl, rl, fr, rr)만 있으면 실행되고,
 * intake 와 pinpoint 는 없으면 그 기능만 빠진다. 다른 장치는 등록하지 않아도 된다.
 *
 * <pre>
 * INIT      gamepad1 Y = 주행 방식 바꾸기 (필드 기준 / 로봇 기준). pinpoint 가 없으면 항상 로봇 기준
 *           로봇을 드라이버 반대쪽으로 똑바로 놓고 시작한다.
 *
 * gamepad1  왼쪽 스틱 = 이동,  RT = 느리게
 *           오른쪽 스틱 = 그 방향을 바라보기 (필드 기준) / 좌우로 회전 (로봇 기준)
 *           D-pad 좌/우 = 누르는 동안 그쪽으로 회전 (필드 기준일 때)
 *           LB = 방향 다시 맞추기 (필드 기준일 때)
 * 인테이크  gamepad1, gamepad2 둘 다 가능
 *           A = 줍기,  B = 배출 (누르는 동안. 같이 누르면 배출)
 *           D-pad 위/아래 = 줍기 파워 ±0.05 (찾은 값은 IntakeConfig.INTAKE_POWER 에 적을 것)
 * </pre>
 * ⚠ 컬러센서를 쓰지 않으므로 공 4개 제한과 상대 NECTAR 배출은 동작하지 않는다.
 */
@TeleOp(name = "Drive + Intake Test", group = "Test")
public class DriveIntakeTest extends LinearOpMode {
    private static final String[] DRIVE_MOTORS = {
            HardwareNames.FRONT_LEFT, HardwareNames.BACK_LEFT,
            HardwareNames.FRONT_RIGHT, HardwareNames.BACK_RIGHT};

    @Override
    public void runOpMode() {
        for (String name : DRIVE_MOTORS) {
            if (hardwareMap.tryGet(DcMotorEx.class, name) == null) {
                throw new IllegalStateException("Configure Robot 에 구동 모터가 없음: " + name);
            }
        }

        DcMotorEx intake = hardwareMap.tryGet(DcMotorEx.class, HardwareNames.INTAKE);
        if (intake != null) {
            intake.setDirection(IntakeConfig.INTAKE_REVERSED
                    ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
            intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }

        // 필드 기준은 대회용 TeleOp 과 같은 코드를 그대로 쓴다 → 여기서 맞춘 DriveConfig 값이 그대로 통한다.
        boolean hasPinpoint = hardwareMap.tryGet(GoBildaPinpointDriver.class, HardwareNames.PINPOINT) != null;
        boolean fieldCentric = hasPinpoint;

        while (opModeInInit()) {
            if (gamepad1.yWasPressed() && hasPinpoint) fieldCentric = !fieldCentric;
            telemetry.addData("주행 방식 (Y 로 변경)", fieldCentric ? "필드 기준" : "로봇 기준");
            telemetry.addData("pinpoint", hasPinpoint ? "있음" : "없음 → 로봇 기준으로만 주행");
            telemetry.addData("intake", intake != null ? "있음" : "없음 → 주행만 시험");
            telemetry.addLine("로봇을 드라이버 반대쪽으로 똑바로 놓고, 움직이지 않게 둔 채 START");
            telemetry.update();
        }
        if (!opModeIsActive()) return;

        Drivetrain drivetrain = null;
        Command fieldDrive = null;
        Mecanum mecanum = null;
        if (fieldCentric) {
            drivetrain = new Drivetrain();
            drivetrain.connect(hardwareMap, false);    // 여기서 Pinpoint IMU 를 보정한다 (약 0.5초)
            faceAwayFromDriver(drivetrain);
            fieldDrive = drivetrain.teleopDrive(gamepad1);
        } else {
            mecanum = new Mecanum(hardwareMap, Constants.driveConfig);
        }

        double collectPower = IntakeConfig.INTAKE_POWER;
        while (opModeIsActive()) {
            if (drivetrain != null) {
                drivetrain.update();
                if (gamepad1.leftBumperWasPressed()) faceAwayFromDriver(drivetrain);
                fieldDrive.execute();
                Pose pose = drivetrain.pose();
                telemetry.addData("위치 (inch)", "x %.1f  y %.1f", pose.x(), pose.y());
                telemetry.addData("방향", "%.1f°", Math.toDegrees(pose.heading()));
            } else {
                driveRobotCentric(mecanum);
                telemetry.addData("주행", "로봇 기준");
            }

            if (intake != null) {
                if (gamepad1.dpadUpWasPressed() | gamepad2.dpadUpWasPressed()) collectPower += 0.05;
                if (gamepad1.dpadDownWasPressed() | gamepad2.dpadDownWasPressed()) collectPower -= 0.05;
                collectPower = MathUtil.clamp(collectPower, 0, 1);

                double power = 0;
                if (gamepad1.b || gamepad2.b) power = IntakeConfig.INTAKE_EJECT_POWER;
                else if (gamepad1.a || gamepad2.a) power = collectPower;
                intake.setPower(power);

                telemetry.addData("인테이크", "%s  (줍기 파워 %.2f)",
                        power > 0 ? "줍기" : power < 0 ? "배출" : "정지", collectPower);
                telemetry.addData("인테이크 속도 / 전류", "%.0f ticks/s / %.1f A",
                        intake.getVelocity(), intake.getCurrent(CurrentUnit.AMPS));
            }
            telemetry.update();
        }
    }

    /** 지금 방향을 "드라이버가 보는 방향" 으로 정한다. */
    private static void faceAwayFromDriver(Drivetrain drivetrain) {
        Pose pose = drivetrain.pose();
        drivetrain.setPose(new Pose(pose.x(), pose.y(), MatchState.alliance().driverHeading));
    }

    /** Pinpoint 없이 모터 방향만 확인할 때: 스틱 위 = 로봇 앞. */
    private void driveRobotCentric(Mecanum mecanum) {
        double scale = DriveConfig.MAX_SCALE * (gamepad1.right_trigger > 0.5 ? DriveConfig.SLOW_SCALE : 1);
        double forward = MathUtil.deadband(-gamepad1.left_stick_y, DriveConfig.STICK_DEADBAND);
        double left = MathUtil.deadband(-gamepad1.left_stick_x, DriveConfig.STICK_DEADBAND);
        double turn = MathUtil.deadband(-gamepad1.right_stick_x, DriveConfig.STICK_DEADBAND);
        mecanum.drive(new DrivePowers(forward * scale, left * scale * DriveConfig.STRAFE_CORRECTION, turn * scale), true);
    }
}
