package org.firstinspires.ftc.teamcode.robot;

import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;

import org.firstinspires.ftc.teamcode.config.FieldConstants;
import org.firstinspires.ftc.teamcode.config.FlowerConfig;
import org.firstinspires.ftc.teamcode.config.ShotTables;
import org.firstinspires.ftc.teamcode.game.BallType;
import org.firstinspires.ftc.teamcode.shooting.HiveAimSolver;
import org.firstinspires.ftc.teamcode.shooting.ShotPlan;

/**
 * "지금 무엇을 향해 어떻게 쏠지"를 매 루프 한 번 정한다.
 * 터렛·후드·플라이휠은 모두 여기서 나온 같은 {@link ShotPlan} 을 따른다.
 */
public class FireControl {
    public enum Target { HIVE, FLOWER }

    private Target target = Target.HIVE;
    private boolean manual;
    private double manualRpm, manualHood;
    private ShotPlan plan;

    public FireControl() { reset(); }

    public void reset() {
        target = Target.HIVE;
        manual = false;
        plan = new ShotPlan(0, 0, 0, Double.NaN, "위치 계산 전");
    }

    public void setTarget(Target target) { this.target = target; }

    /** RPM·후드를 직접 정한다 (발사 데이터 수집용). 조준은 그대로 자동이다. */
    public void setManual(double rpm, double hood) {
        manual = true;
        manualRpm = rpm;
        manualHood = hood;
    }

    public void update(Pose pose, Velocity velocity, BallType ball) {
        plan = target == Target.FLOWER ? flowerPlan(ball) : hivePlan(pose, velocity, ball);
    }

    private ShotPlan hivePlan(Pose pose, Velocity velocity, BallType ball) {
        Pose opening = FieldConstants.cellOpening(MatchState.alliance(), MatchState.upCell());
        ShotPlan auto = HiveAimSolver.solve(pose, velocity, opening, ShotTables.of(ball));
        return manual ? auto.withManual(manualRpm, manualHood) : auto;
    }

    private ShotPlan flowerPlan(BallType ball) {
        return new ShotPlan(Math.toRadians(FlowerConfig.TURRET_DEG),
                ball.isNectar() ? FlowerConfig.NECTAR_RPM : FlowerConfig.POLLEN_RPM,
                FlowerConfig.HOOD, Double.NaN,
                MatchState.flowerUnlocked() ? null : "플라워는 마지막 60초부터 (G410)");
    }

    public ShotPlan plan() { return plan; }
}
