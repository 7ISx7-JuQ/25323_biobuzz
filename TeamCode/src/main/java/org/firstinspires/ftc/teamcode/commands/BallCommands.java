package org.firstinspires.ftc.teamcode.commands;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.config.IntakeConfig;
import org.firstinspires.ftc.teamcode.robot.BiobuzzRobot;
import org.firstinspires.ftc.teamcode.subsystems.Wedge;
import org.firstinspires.ftc.teamcode.util.MathUtil;

/** 공 줍기·배출. 모두 버튼을 누르는 동안 계속되는 명령이고, 끝나면 각 장치가 기본 명령(정지)으로 돌아간다. */
public final class BallCommands {
    private BallCommands() { }

    /** 바닥의 공 줍기. 4개면 멈추고(G407), 상대 NECTAR 가 들어오면 바로 뱉는다(G408). */
    public static Command collect(BiobuzzRobot robot) {
        return Command.build()
                .requiring(robot.intake, robot.feeder)
                .setExecute(collecting(robot));
    }

    /** 플라워 아래에 쐐기를 넣어 POLLEN 을 빼오면서 줍기. */
    public static Command collectFromFlower(BiobuzzRobot robot) {
        Runnable collecting = collecting(robot);
        return Command.build()
                .requiring(robot.intake, robot.feeder, robot.wedge)
                .setExecute(() -> {
                    robot.wedge.set(Wedge.State.EXTEND);
                    collecting.run();
                });
    }

    /** 경사로의 공을 전부 인테이크 쪽으로 배출. */
    public static Command ejectAll(BiobuzzRobot robot) {
        return Command.build()
                .requiring(robot.intake, robot.feeder)
                .setExecute(() -> {
                    robot.intake.eject();
                    robot.feeder.eject();
                });
    }

    /** 인테이크에 걸린 공만 배출 (경사로의 공은 그대로). */
    public static Command ejectIntake(BiobuzzRobot robot) {
        return Command.build()
                .requiring(robot.intake, robot.feeder)
                .setExecute(() -> {
                    robot.intake.eject();
                    robot.feeder.stop();
                });
    }

    private static Runnable collecting(BiobuzzRobot robot) {
        double[] rejectUntil = {0};
        return () -> {
            double now = MathUtil.now();
            if (robot.balls.opponentAtEntry()) rejectUntil[0] = now + IntakeConfig.REJECT_TIME_S;
            if (now < rejectUntil[0]) {
                robot.intake.eject();
                robot.feeder.stop();
            } else if (robot.balls.isFull()) {
                robot.intake.stop();
                robot.feeder.stop();
            } else {
                robot.intake.collect();
                robot.feeder.collect();
            }
        };
    }
}
