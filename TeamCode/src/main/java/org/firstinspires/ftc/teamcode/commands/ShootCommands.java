package org.firstinspires.ftc.teamcode.commands;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.robot.BiobuzzRobot;
import org.firstinspires.ftc.teamcode.robot.FireControl;
import org.firstinspires.ftc.teamcode.shooting.ShotSequencer;
import org.firstinspires.ftc.teamcode.subsystems.Wedge;
import org.firstinspires.ftc.teamcode.util.MathUtil;

import dev.nextftc.robot.Telemetry;

/** 발사 명령. 순서는 {@link ShotSequencer}, 조준은 {@link FireControl} 이 정하고 여기서는 둘을 장치에 연결한다. */
public final class ShootCommands {
    private ShootCommands() { }

    /** 누르는 동안 HIVE 에 발사. */
    public static Command hive(BiobuzzRobot robot) { return shoot(robot, FireControl.Target.HIVE); }

    /** 누르는 동안 차단판을 펴고 뒤로 쏴서 플라워에 넣기. 로봇 뒤를 플라워에 맞춰 놓고 쓴다. */
    public static Command flower(BiobuzzRobot robot) { return shoot(robot, FireControl.Target.FLOWER); }

    /** 공이 다 나가거나 시간이 지나면 끝나는 HIVE 발사 (오토용). */
    public static Command hiveUntilEmpty(BiobuzzRobot robot, double timeoutS) {
        double[] start = {0};
        Command shooting = shoot(robot, FireControl.Target.HIVE);
        return Command.build()
                .requiring(shooting.requirements())
                .setStart(() -> {
                    start[0] = MathUtil.now();
                    shooting.start();
                })
                .setExecute(shooting::execute)
                .setDone(() -> robot.balls.emptyTime() > ShooterConfig.EMPTY_CONFIRM_S
                        || MathUtil.now() - start[0] > timeoutS)
                .setEnd(shooting::end);
    }

    private static Command shoot(BiobuzzRobot robot, FireControl.Target target) {
        ShotSequencer sequencer = new ShotSequencer();
        ShotSequencer.Inputs in = new ShotSequencer.Inputs();
        return Command.build()
                .requiring(robot.flywheel, robot.gate, robot.feeder, robot.intake, robot.wedge, robot.deflector)
                .setStart(() -> {
                    sequencer.reset();
                    robot.fireControl.setTarget(target);
                })
                .setExecute(() -> {
                    robot.intake.stop();
                    robot.wedge.set(Wedge.State.SHOOT);
                    if (target == FireControl.Target.FLOWER) robot.deflector.deploy();
                    else robot.deflector.stow();
                    robot.flywheel.setTarget(robot.fireControl.plan().rpm);

                    in.aimReady = robot.aimReady();
                    in.speedReady = robot.flywheel.within(ShooterConfig.READY_TOLERANCE_RPM);
                    in.speedOk = robot.flywheel.within(ShooterConfig.FEED_TOLERANCE_RPM);
                    in.gateOpened = robot.gate.isOpen();
                    in.frontPresent = robot.balls.frontPresent();
                    in.anyBall = robot.balls.anyBall();
                    in.mixed = robot.balls.mixed();
                    in.ballAllowed = robot.balls.nextAllowed();
                    sequencer.update(in);

                    if (sequencer.gateOpen()) robot.gate.open();
                    else robot.gate.close();
                    switch (sequencer.feed(in)) {
                        case FIRE: robot.feeder.fire(); break;
                        case INDEX: robot.feeder.index(); break;
                        default: robot.feeder.stop();
                    }
                    Telemetry.log("발사 단계", sequencer.state());
                })
                .setEnd(condition -> {
                    robot.gate.close();
                    robot.feeder.stop();
                    robot.fireControl.setTarget(FireControl.Target.HIVE);
                });
    }
}
