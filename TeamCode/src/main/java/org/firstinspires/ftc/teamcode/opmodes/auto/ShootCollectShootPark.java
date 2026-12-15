package org.firstinspires.ftc.teamcode.opmodes.auto;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static org.firstinspires.ftc.teamcode.commands.Detached.detached;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.commands.BallCommands;
import org.firstinspires.ftc.teamcode.commands.ShootCommands;
import org.firstinspires.ftc.teamcode.config.AutoConfig;
import org.firstinspires.ftc.teamcode.config.FieldConstants;
import org.firstinspires.ftc.teamcode.game.Alliance;
import org.firstinspires.ftc.teamcode.robot.BiobuzzRobot;
import org.firstinspires.ftc.teamcode.robot.MatchState;

/**
 * 발사 → 플라워에서 수거 → 발사 → 주차. 위치는 전부 {@link AutoConfig} 에 RED 기준으로 있고 BLUE 는 자동으로 뒤집힌다.
 * 무슨 일이 있어도 PARK_BY_S 가 되면 멈추고 주차하러 간다.
 */
final class ShootCollectShootPark {
    private final BiobuzzRobot robot;
    private final Alliance alliance;

    ShootCollectShootPark(BiobuzzRobot robot, Alliance alliance) {
        this.robot = robot;
        this.alliance = alliance;
    }

    Pose start() { return FieldConstants.forAlliance(AutoConfig.start(), alliance); }

    Command build() {
        Pose shoot1 = at(AutoConfig.SHOOT1_X, AutoConfig.SHOOT1_Y, AutoConfig.SHOOT1_HEADING);
        Pose approach = at(AutoConfig.FLOWER_APPROACH_X, AutoConfig.FLOWER_Y, AutoConfig.FLOWER_HEADING);
        Pose flower = at(AutoConfig.FLOWER_X, AutoConfig.FLOWER_Y, AutoConfig.FLOWER_HEADING);
        boolean tipped = AutoConfig.TIP_AFTER_FIRST;
        Pose shoot2 = tipped
                ? at(AutoConfig.SHOOT2_FAR_X, AutoConfig.SHOOT2_FAR_Y, AutoConfig.SHOOT2_HEADING)
                : at(AutoConfig.SHOOT2_X, AutoConfig.SHOOT2_Y, AutoConfig.SHOOT2_HEADING);

        Command scoring = sequential(
                goTo(shoot1),
                shoot(),
                instant(() -> { if (tipped) MatchState.toggleUpCell(); }),
                goTo(approach),
                deadline(
                        sequential(goTo(flower), waitMs(AutoConfig.FLOWER_COLLECT_S * 1000)),
                        detached(BallCommands.collectFromFlower(robot))),
                goTo(shoot2),
                shoot());

        return sequential(
                race(scoring, waitMs(AutoConfig.PARK_BY_S * 1000)),
                robot.drivetrain.follow(() -> park(robot.drivetrain.pose(), alliance)));
    }

    private Command shoot() {
        return detached(ShootCommands.hiveUntilEmpty(robot, AutoConfig.SHOOT_TIMEOUT_S));
    }

    /** 지금 위치에서 목표까지 직선으로. */
    private Command goTo(Pose target) {
        return robot.drivetrain.follow(() -> straight(robot.drivetrain.pose(), target));
    }

    static Path straight(Pose from, Pose to) { return line(from, to).linear(from, to); }

    /** 관중석 쪽에서 출발하면 HIVE 프레임 모서리(47, 52)를 피해 벽 쪽으로 돌아간다. */
    static Path park(Pose from, Alliance alliance) {
        Pose park = FieldConstants.forAlliance(
                AutoConfig.pose(AutoConfig.PARK_X, AutoConfig.PARK_Y, AutoConfig.PARK_HEADING), alliance);
        Pose corner = FieldConstants.forAlliance(new Pose(18, 45), alliance);
        boolean behindHive = FieldConstants.forAlliance(from, alliance).y() < 60;
        Path path = behindHive ? curve(from, corner, park) : line(from, park);
        return path.linear(from, park);
    }

    private Pose at(double x, double y, double headingDeg) {
        return FieldConstants.forAlliance(AutoConfig.pose(x, y, headingDeg), alliance);
    }
}
