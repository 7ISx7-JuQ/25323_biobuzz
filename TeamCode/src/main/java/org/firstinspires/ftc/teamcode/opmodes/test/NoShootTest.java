package org.firstinspires.ftc.teamcode.opmodes.test;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;

import org.firstinspires.ftc.teamcode.commands.BallCommands;
import org.firstinspires.ftc.teamcode.config.AutoConfig;
import org.firstinspires.ftc.teamcode.config.FieldConstants;
import org.firstinspires.ftc.teamcode.game.Alliance;
import org.firstinspires.ftc.teamcode.robot.BiobuzzRobot;
import org.firstinspires.ftc.teamcode.robot.MatchState;
import org.firstinspires.ftc.teamcode.subsystems.Wedge;

import dev.nextftc.robot.Telemetry;
import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;
import dev.nextftc.robot.triggers.Trigger;

/**
 * 발사를 뺀 모든 동작 시험. 대회용 TeleOp 과 같은 장치 코드를 쓰지만 플라이휠은 절대 돌지 않는다.
 * 먼저 Hardware Check 로 서보 위치를 측정해 config/ 에 넣고, HardwareNames 의 장치를 모두 등록해야 한다.
 *
 * <pre>
 * INIT      gamepad1 X = BLUE, B = RED. 로봇은 그 동맹의 오토 시작 위치에 놓는다.
 * ⚠ START 를 누르면 블로커·쐐기·차단판·통로 크기 서보가 바로 기본 위치로 움직인다.
 *
 * gamepad1  TeleOp 과 같음 (왼쪽 스틱 이동, 오른쪽 스틱 방향, D-pad 좌/우 회전, RT 느리게, LB 방향 다시 맞추기)
 *
 * gamepad2  누르는 동안
 *   A            공 줍기 (4개면 정지, 상대 NECTAR 는 자동 배출)
 *   D-pad 위     쐐기로 플라워에서 빼오며 줍기
 *   B            배출
 *   D-pad 왼쪽   맨 앞 칸으로 공 당기기 (공이 오면 정지)
 *   D-pad 오른쪽 쐐기를 발사 자세(SHOOT)로
 *   RT           블로커 열기 (인테이크는 멈춤)
 *   LB           플라워 차단판 펴기
 *  한 번 누르기
 *   Y            터렛·후드 자동 조준 켜기/끄기 (처음에는 꺼짐)
 *   RB           조준할 CELL 바꾸기
 *   X            컬러센서 무시
 *
 * 인테이크 동작은 배출 &gt; 블로커 열기 &gt; 플라워에서 줍기 &gt; 줍기 &gt; 당기기 순서로 하나만 실행된다.
 * </pre>
 */
@NextTeleop(name = "No-Shoot Test", group = "Test")
public class NoShootTest extends NextOpMode {
    private final BiobuzzRobot robot;
    /** 실행되는 동안 터렛·후드의 기본 명령(자동 조준)을 막아 움직이지 않게 한다. */
    private final Command holdAim;

    public NoShootTest(BiobuzzRobot robot) {
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
        robot.connect(hardwareMap, false);
        robot.flywheel.togglePreheat();      // connect() 가 예열을 켜 두므로 끈다
        holdAim = Command.build().requiring(robot.turret, robot.hood);
    }

    @Override
    public void disabledPeriodic() {
        if (gamepad1.xWasPressed()) MatchState.setAlliance(Alliance.BLUE);
        if (gamepad1.bWasPressed()) MatchState.setAlliance(Alliance.RED);
        Telemetry.log("동맹 (X = BLUE, B = RED)", MatchState.alliance());
        Telemetry.log("놓을 위치", FieldConstants.forAlliance(AutoConfig.start(), MatchState.alliance()));
        Telemetry.log("⚠ START 를 누르면 서보가 바로 움직입니다");
    }

    @Override
    public void start() {
        MatchState.setAlliance(MatchState.alliance());         // 앞에서 바꾼 CELL 상태를 지운다
        robot.drivetrain.setPose(FieldConstants.forAlliance(AutoConfig.start(), MatchState.alliance()));
        holdAim.schedule();

        CommandGamepad driver = new CommandGamepad(gamepad1), operator = new CommandGamepad(gamepad2);

        robot.drivetrain.teleopDrive(gamepad1).schedule();
        driver.leftBumper().onTrue(robot.drivetrain.resetHeading());

        Trigger eject = operator.b();
        Trigger openGate = operator.rightTrigger().isOver(0.5).and(eject.negate());
        Trigger free = eject.negate().and(openGate.negate());
        Trigger fromFlower = operator.dpadUp().and(free);
        Trigger collect = operator.a().and(free).and(fromFlower.negate());
        Trigger index = operator.dpadLeft().and(free).and(fromFlower.negate()).and(collect.negate());

        eject.whileTrue(BallCommands.eject(robot));
        openGate.whileTrue(Command.build()
                .requiring(robot.gate, robot.intake)
                .setExecute(() -> {
                    robot.intake.stop();
                    robot.gate.open();
                }));
        fromFlower.whileTrue(BallCommands.collectFromFlower(robot));
        collect.whileTrue(BallCommands.collect(robot));
        index.whileTrue(Command.build()
                .requiring(robot.intake)
                .setExecute(() -> {
                    if (robot.balls.frontPresent()) robot.intake.stop();
                    else robot.intake.index();
                }));

        operator.dpadRight().and(fromFlower.negate()).whileTrue(Command.build()
                .requiring(robot.wedge)
                .setExecute(() -> robot.wedge.set(Wedge.State.SHOOT)));
        operator.leftBumper().whileTrue(Command.build()
                .requiring(robot.deflector)
                .setExecute(robot.deflector::deploy));

        operator.y().onTrue(Commands.instant(() -> {
            if (holdAim.isScheduled()) holdAim.cancel();
            else holdAim.schedule();
        }));
        operator.rightBumper().onTrue(Commands.instant(MatchState::toggleUpCell));
        operator.x().onTrue(Commands.instant(robot.balls::toggleBypass));
    }

    @Override
    public void periodic() {
        boolean aiming = !holdAim.isScheduled();
        Telemetry.log("자동 조준 (Y)", !aiming ? "꺼짐"
                : !robot.wedge.clearsTurret() ? "켜짐 — 쐐기가 내려올 때까지 터렛 대기"
                : "켜짐  터렛 " + arrived(robot.turret.atTarget()) + " / 후드 " + arrived(robot.hood.atTarget()));
        // 서보는 실제 위치를 읽을 수 없어 *_RATE 로 추정한 값이다. 눈으로 본 것과 다르면 RATE 를 고친다.
        Telemetry.log("쐐기", robot.wedge.at(Wedge.State.EXTEND) ? "EXTEND 도착"
                : robot.wedge.at(Wedge.State.SHOOT) ? "SHOOT 도착"
                : robot.wedge.at(Wedge.State.STOW) ? "STOW 도착" : "이동 중");
        Telemetry.log("블로커", robot.gate.isOpen() ? "다 열림" : "닫힘 또는 이동 중");
        Telemetry.log("통로 크기", (robot.balls.nextType().isNectar() ? "NECTAR " : "POLLEN ")
                + arrived(robot.aperture.atTarget()));
        Telemetry.log("차단판", arrived(robot.deflector.settled()));
        robot.logStatus();
    }

    private static String arrived(boolean done) { return done ? "도착" : "이동 중"; }
}
