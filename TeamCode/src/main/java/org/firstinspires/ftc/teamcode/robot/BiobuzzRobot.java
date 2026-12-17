package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.game.BallInventory;
import org.firstinspires.ftc.teamcode.shooting.ShotPlan;
import org.firstinspires.ftc.teamcode.subsystems.Aperture;
import org.firstinspires.ftc.teamcode.subsystems.BallTracker;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.FlowerDeflector;
import org.firstinspires.ftc.teamcode.subsystems.Flywheel;
import org.firstinspires.ftc.teamcode.subsystems.Gate;
import org.firstinspires.ftc.teamcode.subsystems.Hood;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.StatusLight;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.subsystems.Wedge;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;
import dev.nextftc.robot.Telemetry;

/**
 * 로봇 전체. NextFTC 가 앱이 켜질 때 한 번 만들어서 모든 OpMode 에서 같이 쓴다.
 * 그래서 생성자에서는 하드웨어를 건드리지 않고, OpMode 마다 {@link #connect} 로 상태를 처음으로 되돌린다.
 *
 * NextRobot 을 구현한 클래스는 프로젝트에 이것 하나만 있어야 한다 (둘 이상이면 NextFTC 가 로봇을 만들지 않음).
 */
public class BiobuzzRobot implements NextRobot {
    public final FireControl fireControl = new FireControl();

    public final Drivetrain drivetrain = new Drivetrain();
    public final BallTracker balls = new BallTracker();
    public final StatusLight light = new StatusLight(balls);
    public final Intake intake = new Intake();
    public final Gate gate = new Gate();
    public final Wedge wedge = new Wedge();
    public final FlowerDeflector deflector = new FlowerDeflector();
    public final Flywheel flywheel = new Flywheel();
    public final Aperture aperture = new Aperture(() -> balls.nextType().isNectar());
    public final Hood hood = new Hood(fireControl::plan);
    public final Turret turret = new Turret(fireControl::plan, wedge::clearsTurret);

    private final Set<Mechanism> mechanisms = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(
            drivetrain, balls, light, intake, gate, wedge, deflector, flywheel, aperture, hood, turret)));

    @Override
    public Set<Mechanism> getMechanisms() { return mechanisms; }

    /** OpMode 가 만들어질 때 한 번. 움직이는 명령은 보내지 않는다 (G403: 전환 시간에 INIT 을 눌러도 안전). */
    public void connect(HardwareMap hardwareMap, boolean pathing) {
        HardwareNames.requireAll(hardwareMap);
        drivetrain.connect(hardwareMap, pathing);
        fireControl.reset();
        balls.reset();
        light.connect(hardwareMap);
        gate.reset();
        wedge.reset();
        deflector.reset();
        flywheel.reset();
        aperture.reset();
        hood.reset();
        turret.reset();
    }

    /** 매 루프, 각 Mechanism 의 periodic 과 명령보다 먼저 실행된다: 위치 → 발사 계획. */
    @Override
    public void periodic() {
        drivetrain.update();
        fireControl.update(drivetrain.pose(), drivetrain.velocity(), balls.nextType());
    }

    /** 발사에 필요한 모든 자세가 준비됐고 쏴도 되는지 (플라이휠 속도는 따로 본다). */
    public boolean aimReady() {
        return fireControl.plan().allowed() && turret.atTarget() && hood.atTarget() && aperture.atTarget()
                && wedge.at(Wedge.State.SHOOT) && deflector.settled();
    }

    public void logStatus() {
        ShotPlan plan = fireControl.plan();
        BallInventory inv = balls.inventory();
        StringBuilder slots = new StringBuilder();
        for (int i = 0; i < inv.size(); i++) slots.append(i == 0 ? "" : " | ").append(inv.get(i));
        Telemetry.log("동맹 / 위쪽 CELL", MatchState.alliance() + " / " + MatchState.upCell());
        Telemetry.log("발사", plan.allowed() ? "가능" : "불가: " + plan.blockedReason);
        Telemetry.log("거리 / 터렛", String.format("%.1f in / %.1f°", plan.distance, Math.toDegrees(plan.turretAngle)));
        Telemetry.log("RPM", String.format("%.0f / %.0f (계획 %.0f)%s", flywheel.rpm(), flywheel.target(), plan.rpm,
                flywheel.preheat() ? "" : "  예열 꺼짐"));
        Telemetry.log("공 (슈터 → 인테이크)", balls.bypass() ? "⚠ 센서 무시 중 — 4개 제한 직접 지킬 것"
                : slots + (balls.isFull() ? "  가득 참" : ""));
        if (inv.hasOpponentNectar(MatchState.alliance())) Telemetry.log("⚠ 상대 NECTAR 있음 — 배출할 것 (G408)");
        Telemetry.log("위치", String.format("(%.1f, %.1f) %.1f°", drivetrain.pose().x(), drivetrain.pose().y(),
                Math.toDegrees(drivetrain.pose().heading())));
    }
}
