package org.firstinspires.ftc.teamcode.opmodes.auto;

import org.firstinspires.ftc.teamcode.game.Alliance;
import org.firstinspires.ftc.teamcode.robot.BiobuzzRobot;
import org.firstinspires.ftc.teamcode.robot.MatchState;
import org.firstinspires.ftc.teamcode.robot.StartPose;

import dev.nextftc.robot.Telemetry;
import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;

/** RED / BLUE 오토가 공유하는 뼈대. 루틴은 {@link ShootCollectShootPark}. */
abstract class CompetitionAuto extends NextOpMode {
    static final String TELEOP = "25323 TeleOp";

    private final BiobuzzRobot robot;
    private final ShootCollectShootPark routine;
    private final StartPose startPose;

    CompetitionAuto(BiobuzzRobot robot, Alliance alliance) {
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
        MatchState.setAlliance(alliance);
        MatchState.startAuto();
        robot.connect(hardwareMap, true);
        routine = new ShootCollectShootPark(robot, alliance);
        startPose = new StartPose(robot);
    }

    @Override
    public void disabledPeriodic() {
        Telemetry.log("동맹", MatchState.alliance());
        Telemetry.log("시작 자세", startPose.update() ? "완료" : "만드는 중...");
        Telemetry.log("놓을 위치", routine.start());
    }

    @Override
    public void start() {
        robot.drivetrain.setPose(routine.start());
        routine.build().schedule();
    }

    @Override
    public void periodic() {
        MatchState.savePose(robot.drivetrain.pose());
        robot.logStatus();
    }
}
