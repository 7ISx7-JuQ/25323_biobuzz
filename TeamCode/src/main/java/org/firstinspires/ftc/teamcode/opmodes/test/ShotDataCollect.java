package org.firstinspires.ftc.teamcode.opmodes.test;

import com.pedropathing.ivy.commands.Commands;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.firstinspires.ftc.teamcode.commands.BallCommands;
import org.firstinspires.ftc.teamcode.commands.ShootCommands;
import org.firstinspires.ftc.teamcode.config.AutoConfig;
import org.firstinspires.ftc.teamcode.config.FieldConstants;
import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.robot.BiobuzzRobot;
import org.firstinspires.ftc.teamcode.robot.MatchState;
import org.firstinspires.ftc.teamcode.util.MathUtil;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

import dev.nextftc.robot.Telemetry;
import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;

/**
 * 거리별 RPM·후드 값을 찾아 CSV 로 모은다. 결과는 config/ShotTables 에 넣는다.
 *
 * <pre>
 * 오토 시작 위치(RED)에 놓고 START. 조준은 자동.
 * gamepad1  주행은 TeleOp 과 같음
 * gamepad2  D-pad 위/아래 = RPM ±25,  D-pad 오른쪽/왼쪽 = 후드 ±0.01
 *           RT = 발사,  A = 줍기,  B = 배출,  RB = 목표 CELL 바꾸기
 *           Y = "들어감" 기록,  X = "안 들어감" 기록
 * 파일: 로봇의 /sdcard/FIRST/settings/shot_data.csv (계속 이어서 기록)
 * 비행 시간(flightTime)은 영상으로 따로 잰다.
 * </pre>
 */
@NextTeleop(name = "Shot Data Collect", group = "Test")
public class ShotDataCollect extends NextOpMode {
    private static final String HEADER = "alliance,cell,ball,distance_in,target_rpm,measured_rpm,hood,hit\n";

    private final BiobuzzRobot robot;
    private double rpm = 2900, hood = 0.5;
    private String lastRecord = "-";

    public ShotDataCollect(BiobuzzRobot robot) {
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
        robot.connect(hardwareMap, false);
    }

    @Override
    public void start() {
        robot.drivetrain.setPose(FieldConstants.forAlliance(AutoConfig.start(), MatchState.alliance()));
        CommandGamepad operator = new CommandGamepad(gamepad2);
        robot.drivetrain.teleopDrive(gamepad1).schedule();
        new CommandGamepad(gamepad1).leftBumper().onTrue(robot.drivetrain.resetHeading());

        operator.dpadUp().onTrue(Commands.instant(() -> adjust(25, 0)));
        operator.dpadDown().onTrue(Commands.instant(() -> adjust(-25, 0)));
        operator.dpadRight().onTrue(Commands.instant(() -> adjust(0, 0.01)));
        operator.dpadLeft().onTrue(Commands.instant(() -> adjust(0, -0.01)));
        operator.y().onTrue(Commands.instant(() -> record(true)));
        operator.x().onTrue(Commands.instant(() -> record(false)));
        operator.rightBumper().onTrue(Commands.instant(MatchState::toggleUpCell));

        operator.rightTrigger().isOver(0.5).whileTrue(ShootCommands.hive(robot));
        operator.a().whileTrue(BallCommands.collect(robot));
        operator.b().whileTrue(BallCommands.ejectAll(robot));
        adjust(0, 0);
    }

    @Override
    public void periodic() {
        Telemetry.log("시험 값", String.format(Locale.US, "RPM %.0f  후드 %.2f", rpm, hood));
        Telemetry.log("마지막 기록", lastRecord);
        robot.logStatus();
    }

    private void adjust(double rpmStep, double hoodStep) {
        rpm = MathUtil.clamp(rpm + rpmStep, 0, 6000);
        hood = MathUtil.clamp(hood + hoodStep, ShooterConfig.HOOD_MIN, ShooterConfig.HOOD_MAX);
        robot.fireControl.setManual(rpm, hood);
    }

    private void record(boolean hit) {
        File file = AppUtil.getInstance().getSettingsFile("shot_data.csv");
        String row = String.format(Locale.US, "%s,%s,%s,%.1f,%.0f,%.0f,%.3f,%d%n",
                MatchState.alliance(), MatchState.upCell(), robot.balls.nextType(),
                robot.fireControl.plan().distance, rpm, robot.flywheel.rpm(), hood, hit ? 1 : 0);
        boolean isNew = !file.exists();
        try (FileWriter out = new FileWriter(file, true)) {
            if (isNew) out.write(HEADER);
            out.write(row);
            lastRecord = row.trim();
        } catch (IOException e) {
            lastRecord = "⚠ 저장 실패: " + e.getMessage();
        }
    }
}
