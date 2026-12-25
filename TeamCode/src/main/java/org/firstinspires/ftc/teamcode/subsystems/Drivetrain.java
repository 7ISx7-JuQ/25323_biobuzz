package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Vector2D;
import com.pedropathing.math.Velocity;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.config.DriveConfig;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.MatchState;
import org.firstinspires.ftc.teamcode.util.HeadingHold;
import org.firstinspires.ftc.teamcode.util.MathUtil;
import org.firstinspires.ftc.teamcode.util.SlewRateLimiter;

import java.util.function.Supplier;

import dev.nextftc.robot.Mechanism;

/**
 * 메카넘 주행과 위치 추정. 구동 모터와 Pinpoint 는 Pedro Follower 만 다룬다
 * (NextMotor 나 NextPinpoint 를 따로 만들면 같은 장치에 명령이 겹친다).
 */
public class Drivetrain implements Mechanism {
    private final HeadingHold headingHold = new HeadingHold();
    private final SlewRateLimiter slewX = new SlewRateLimiter(), slewY = new SlewRateLimiter();
    private Follower follower;
    private double lastDrive;

    /** OpMode 시작 때 한 번. 하드웨어가 OpMode 마다 새로 만들어지므로 Follower 도 새로 만든다. */
    public void connect(HardwareMap hardwareMap, boolean pathing) {
        follower = pathing ? Constants.create(hardwareMap) : Constants.createManual(hardwareMap);
        headingHold.reset();
        slewX.reset();
        slewY.reset();
    }

    /** 매 루프 가장 먼저: 위치를 읽고, 직전에 정한 주행 명령을 모터로 보낸다. */
    public void update() { follower.update(); }

    public Pose pose() { return follower.pose(); }
    /** 필드 좌표 속도 (inch/s, rad/s). */
    public Velocity velocity() { return follower.velocity(); }

    public void setPose(Pose pose) {
        follower.setPose(pose);
        headingHold.reset();
    }

    /** 지금 로봇이 드라이버 반대쪽을 똑바로 보고 있다고 다시 정한다 (방향이 틀어졌을 때). 위치는 그대로. */
    public Command resetHeading() {
        return Commands.instant(
                () -> setPose(pose().withHeading(MatchState.alliance().driverHeading)));
    }

    /**
     * 왼쪽 스틱 = 필드 기준 이동, 오른쪽 스틱 = 바라볼 방향, D-pad 좌/우 = 누르는 동안 그쪽으로 회전, RT = 느리게.
     * 스틱 "위" 는 드라이버가 보는 방향. D-pad 가 오른쪽 스틱보다 우선하고, 놓으면 멈춘 방향을 유지한다.
     */
    public Command teleopDrive(Gamepad gamepad) {
        return infinite(() -> drive(
                -gamepad.left_stick_y, -gamepad.left_stick_x,
                -gamepad.right_stick_y, -gamepad.right_stick_x,
                (gamepad.dpad_left ? 1 : 0) - (gamepad.dpad_right ? 1 : 0),
                gamepad.right_trigger > 0.5));
    }

    private void drive(double forward, double left, double aimForward, double aimLeft,
                       int spin, boolean slow) {
        double now = MathUtil.now();
        double dt = MathUtil.clamp(now - lastDrive, 0, 0.1);
        lastDrive = now;

        double driverHeading = MatchState.alliance().driverHeading;
        double heading = pose().heading();
        forward = MathUtil.deadband(forward, DriveConfig.STICK_DEADBAND);
        left = MathUtil.deadband(left, DriveConfig.STICK_DEADBAND);

        // 드라이버 기준 → 필드 기준. 가감속 제한은 필드 기준으로 걸어야 회전 중에도 방향이 안 휜다.
        Vector2D field = Vector2D.cartesian(forward, left).rotate(driverHeading);
        field = Vector2D.cartesian(
                slewX.calculate(field.x(), DriveConfig.MOVE_ACCEL, DriveConfig.MOVE_DECEL, dt),
                slewY.calculate(field.y(), DriveConfig.MOVE_ACCEL, DriveConfig.MOVE_DECEL, dt));
        Vector2D body = field.rotate(-heading);

        double scale = DriveConfig.MAX_SCALE * (slow ? DriveConfig.SLOW_SCALE : 1);
        double turn;
        if (spin != 0) {
            headingHold.reset();     // 놓으면 회전이 멈춘 자리의 방향을 새로 기억한다
            turn = spin * DriveConfig.SPIN_POWER * (slow ? DriveConfig.SLOW_SCALE : 1);
        } else {
            turn = headingHold.update(aimForward, aimLeft, driverHeading, heading, velocity().omega, dt);
        }
        follower.manual(body.x() * scale, body.y() * scale * DriveConfig.STRAFE_CORRECTION, turn);
    }

    /** 경로 주행. 경로는 명령이 시작될 때 만들어지므로 "지금 위치에서 출발"하는 경로도 쓸 수 있다. */
    public Command follow(Supplier<Path> path) {
        return Command.build()
                .requiring(this)
                .setStart(() -> follower.follow(path.get()))
                .setDone(follower::atParametricEnd);
    }
}
