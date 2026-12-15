package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.commands.BallCommands;
import org.firstinspires.ftc.teamcode.commands.ShootCommands;
import org.firstinspires.ftc.teamcode.config.AutoConfig;
import org.firstinspires.ftc.teamcode.config.FieldConstants;
import org.firstinspires.ftc.teamcode.game.Alliance;
import org.firstinspires.ftc.teamcode.robot.BiobuzzRobot;
import org.firstinspires.ftc.teamcode.robot.MatchState;

import dev.nextftc.robot.Telemetry;
import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;
import dev.nextftc.robot.triggers.Trigger;

/**
 * 대회용 TeleOp. 터렛·후드·통로 크기는 항상 자동으로 맞춰지고, 플라이휠은 예열된다.
 *
 * <pre>
 * INIT     오토를 돌렸으면 동맹·위치를 이어받는다. 아니면 gamepad1 X = BLUE, B = RED (위치는 오토 시작 위치로)
 *
 * gamepad1 (드라이버)
 *   왼쪽 스틱     이동 (필드 기준, 위 = 드라이버가 보는 방향)
 *   오른쪽 스틱   그 방향을 바라보기. 놓으면 그 방향을 유지
 *   RT            느리게
 *   LB            방향 다시 맞추기 (로봇을 드라이버 반대쪽으로 똑바로 놓고)
 *
 * gamepad2 (오퍼레이터) — 누르고 있는 동안 동작
 *   RT            HIVE 발사
 *   LB            플라워 격추 발사 (마지막 60초부터)
 *   A             공 줍기
 *   D-pad 위      쐐기로 플라워에서 빼오기
 *   B             전부 배출
 *   D-pad 아래    인테이크만 배출
 *  — 한 번 누르기
 *   RB            HIVE 가 TIP 됐을 때: 목표 CELL 바꾸기
 *   Y             예열 켜기/끄기
 *   X             컬러센서 무시 (고장 났을 때. 4개 제한은 직접 지킬 것)
 *
 * 여러 개를 같이 누르면 배출 &gt; 발사 &gt; 줍기 순서로 하나만 동작한다.
 * </pre>
 */
@NextTeleop(name = "25323 TeleOp", group = "Competition")
public class CompetitionTeleOp extends NextOpMode {
    private final BiobuzzRobot robot;

    public CompetitionTeleOp(BiobuzzRobot robot) {
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
        robot.connect(hardwareMap, false);
    }

    @Override
    public void disabledPeriodic() {
        if (gamepad1.xWasPressed()) MatchState.setAlliance(Alliance.BLUE);
        if (gamepad1.bWasPressed()) MatchState.setAlliance(Alliance.RED);
        Telemetry.log("동맹 (X = BLUE, B = RED)", MatchState.alliance());
        Telemetry.log("위치", MatchState.recentPose() != null
                ? "직전 OpMode 에서 이어받음 (X/B 를 누르면 시작 위치로)" : "⚠ 오토 시작 위치에 놓을 것");
    }

    @Override
    public void start() {
        MatchState.startTeleop();
        Pose pose = MatchState.recentPose();
        if (pose == null) {
            MatchState.setAlliance(MatchState.alliance());     // 지난 경기의 CELL 상태를 지운다
            pose = FieldConstants.forAlliance(AutoConfig.start(), MatchState.alliance());
        }
        robot.drivetrain.setPose(pose);

        CommandGamepad driver = new CommandGamepad(gamepad1), operator = new CommandGamepad(gamepad2);

        robot.drivetrain.teleopDrive(gamepad1).schedule();
        driver.leftBumper().onTrue(robot.drivetrain.resetHeading());

        Trigger ejectAll = operator.b();
        Trigger ejectIntake = operator.dpadDown().and(ejectAll.negate());
        Trigger noEject = ejectAll.or(operator.dpadDown()).negate();
        Trigger shootHive = operator.rightTrigger().isOver(0.5).and(noEject);
        Trigger shootFlower = operator.leftBumper().and(noEject).and(shootHive.negate());
        Trigger free = noEject.and(shootHive.negate()).and(shootFlower.negate());
        Trigger fromFlower = operator.dpadUp().and(free);
        Trigger collect = operator.a().and(free).and(fromFlower.negate());

        ejectAll.whileTrue(BallCommands.ejectAll(robot));
        ejectIntake.whileTrue(BallCommands.ejectIntake(robot));
        shootHive.whileTrue(ShootCommands.hive(robot));
        shootFlower.whileTrue(ShootCommands.flower(robot));
        fromFlower.whileTrue(BallCommands.collectFromFlower(robot));
        collect.whileTrue(BallCommands.collect(robot));

        operator.rightBumper().onTrue(Commands.instant(MatchState::toggleUpCell));
        operator.y().onTrue(Commands.instant(robot.flywheel::togglePreheat));
        operator.x().onTrue(Commands.instant(robot.balls::toggleBypass));
    }

    @Override
    public void periodic() {
        MatchState.savePose(robot.drivetrain.pose());
        robot.logStatus();
    }
}
