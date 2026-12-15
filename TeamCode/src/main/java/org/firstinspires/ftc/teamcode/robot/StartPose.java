package org.firstinspires.ftc.teamcode.robot;

import org.firstinspires.ftc.teamcode.config.WedgeConfig;
import org.firstinspires.ftc.teamcode.subsystems.Wedge;

/**
 * 오토 INIT 동안 시작 자세(18 in 안)를 만든다. 명령 스케줄러는 START 뒤에만 돌기 때문에 여기서 직접 서보를 보낸다.
 *
 * ⚠ 쐐기가 올라가 있으면 터렛과 부딪힌다 (11/21 확인). 순서: 쐐기 STOW → 터렛 → (RAISE_AT_INIT 이면) 쐐기 INIT.
 */
public class StartPose {
    private final BiobuzzRobot robot;
    private boolean raised;

    public StartPose(BiobuzzRobot robot) { this.robot = robot; }

    /** INIT 루프마다 호출. 자세가 완성되면 true. */
    public boolean update() {
        robot.gate.close();
        robot.deflector.stow();
        if (raised) return robot.wedge.at(Wedge.State.INIT);

        robot.wedge.set(Wedge.State.STOW);
        double angle = WedgeConfig.RAISE_AT_INIT ? Math.toRadians(WedgeConfig.INIT_TURRET_DEG) : 0;
        robot.turret.aim(angle);                  // 쐐기가 내려가기 전에는 무시된다
        if (!robot.turret.atAngle(angle)) return false;
        if (!WedgeConfig.RAISE_AT_INIT) return true;
        raised = true;
        robot.wedge.set(Wedge.State.INIT);
        return false;
    }
}
