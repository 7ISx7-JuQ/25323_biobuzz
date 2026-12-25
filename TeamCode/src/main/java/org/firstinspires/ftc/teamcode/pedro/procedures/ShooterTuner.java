package org.firstinspires.ftc.teamcode.pedro.procedures;

import com.pedropathing.tuning.autotune.Inputs;
import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.TuningOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.robot.Shooter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pedro Tuning 웹 UI에서 실행하는 슈터 속도 PIDF 자동 튜너.
 *
 * <ol>
 *   <li>F (피드포워드): 여러 파워로 개루프 회전 → 전압을 12V로 정규화한 파워-속도 직선으로 대략 구한 뒤,
 *       목표 속도로 실제로 돌리면서 남는 오차만큼 고친다 (F = 32767 · 필요한 파워 / target).</li>
 *   <li>P: 공을 쏴서 속도가 떨어진 상황(목표의 90% → 100%)을 P마다 3번씩 재고,
 *       가장 빨리 회복하는 것과 비슷한 P 중 <b>가장 작은 값</b>을 고른다 (P가 크면 센서 잡음까지 키워 모터가 떤다).</li>
 *   <li>I: 정상상태 오차가 남으면 I를 조금씩 올려 오차를 없애는 가장 작은 값을 찾는다.</li>
 *   <li>검증: 정지 → 목표, 90% → 목표 응답을 측정해 합격/불합격을 표시한다. 흔들리면 P를 절반으로 낮춰 다시 본다.</li>
 *   <li>적용: 합격이면 찾은 값을 Shooter에 바로 넣는다 (코드 파일은 바뀌지 않으므로 로봇을 끄면 원래 값).</li>
 * </ol>
 *
 * F는 {@code Action}과 똑같이 12V 기준 값으로 내보낸다(Action이 실제 전압으로 보정해서 적용).
 */
public class ShooterTuner extends Procedure {
    public ShooterTuner() {
        super("Shooter PIDF Tuner", "Finds the shooter flywheel's velocity PIDF (P, I, F) automatically. Remove all balls before running.");
    }

    @Override
    public void run() throws InterruptedException {
        Inputs in = inputs("Shooter", "Enter the shooter motor settings and the performance you want.");
        Inputs.Field<String> name = in.s("Motor Name").withDefault("shooter");
        Inputs.Field<Direction> dir = in.e("Motor Direction (Reversed if Shooter.REVERSED = true)", Direction.class).withDefault(Shooter.REVERSED ? Direction.REVERSE : Direction.FORWARD);
        Inputs.Field<Double> target = in.d("Target Velocity (ticks/s)").min(100.0).withDefault(Shooter.SHOOT_VELOCITY);
        Inputs.Field<Double> tolerance = in.d("Velocity Tolerance (ticks/s)").min(1.0).withDefault(Shooter.READY_TOLERANCE);
        Inputs.Field<Double> overshoot = in.d("Max Overshoot (%)").min(0.0).withDefault(3.0);
        Inputs.Field<Boolean> apply = in.b("Apply to the robot right away if passed (reverts when the robot is turned off)").withDefault(true);
        awaitInputs(in);

        Config cfg = new Config(name.get(), DcMotorSimple.Direction.valueOf(dir.get().name()),
                target.get(), tolerance.get(), overshoot.get());

        confirmation("Safety", "The shooter will spin several times, including at full power. Remove all balls, and keep hands and cables away from the flywheel. Takes about 2 minutes in total.");

        // 1) F
        FeedforwardResult ff = runOpMode(new FeedforwardId(cfg));
        if (ff == null) abort("Stopped.");
        if (ff.slope <= 0) abort("Speed does not rise with power. Check the encoder cable and Motor Direction (a negative measured speed means the direction is wrong).");
        if (ff.maxVelocity12V < cfg.target)
            abort(String.format(Locale.US, "Top speed at 12V full power is %.0f ticks/s, below the target of %.0f. Lower the target velocity.",
                    ff.maxVelocity12V, cfg.target));
        double F = ff.f;
        result("Max Velocity @12V (ticks/s)", fmt(ff.maxVelocity12V));
        result("Power for Target @12V", fmt(F * cfg.target / 32767.0));
        result("F", fmt(F));

        // 2) P
        Double P = runOpMode(new PSearch(cfg, F));
        if (P == null) abort("Stopped.");
        if (P.isNaN()) abort("Speed oscillates even at the smallest P. Check the encoder wiring and that the flywheel is fastened.");

        // 3) I
        Double I = runOpMode(new ISearch(cfg, P, F));
        if (I == null) abort("Stopped.");

        // 4) 검증 (흔들리면 P를 절반으로 낮춰 다시)
        Verification v = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            if (attempt > 0) {
                if (P <= PSearch.MIN_P) break;
                P /= 2;
            }
            v = runOpMode(new Verify(cfg, P, I, F));
            if (v == null) abort("Stopped.");
            if (v.stable) break;
        }
        result("Verdict", v.verdict(cfg));
        String before = String.format(Locale.US, "P = %s, I = %s, D = %s, F = %s", fmt(Shooter.P), fmt(Shooter.I), fmt(Shooter.D), fmt(Shooter.F));
        if (apply.get() && v.passed(cfg)) {
            // Shooter가 다음 루프부터 이 값을 쓴다. 코드 파일은 그대로라 계속 쓰려면 아래 코드를 옮겨 적어야 한다.
            Shooter.P = P;
            Shooter.I = I;
            Shooter.D = 0;
            Shooter.F = F;
            result("Applied to Robot", "Yes (until the robot is turned off or code is uploaded)");
        } else {
            result("Applied to Robot", v.passed(cfg) ? "No (unchecked)" : "No (failed)");
        }
        result("Values Before Tuning", before);
        result("P", fmt(P));
        result("I", fmt(I));
        result("Spin-up 0 → target (s)", time(v.spinUpSec));
        result("Recovery 90% → target (s)", time(v.recoverySec));
        result("Overshoot (%)", fmt(v.overshootPercent));
        result("Steady-state Error (ticks/s)", fmt(v.steadyError));
        result("Noise σ (ticks/s)", fmt(v.noise));

        code(Language.JAVA, String.format(Locale.US,
                "// robot/Shooter.java (25323)  (" + v.verdict(cfg) + ")\n" +
                "public static double P = %s, I = %s, D = 0, F = %s;\n" +
                "public static double SHOOT_VELOCITY = %s;",
                fmt(P), fmt(I), fmt(F), fmt(cfg.target)));
    }

    static String fmt(double v) {
        return String.format(Locale.US, "%.4f", v).replaceAll("0+$", "").replaceAll("\\.$", ".0");
    }

    static String time(double sec) { return Double.isNaN(sec) ? "not reached" : fmt(sec); }

    // ───────────────────────── 공통 ─────────────────────────

    static final class Config {
        final String name;
        final DcMotorSimple.Direction direction;
        final double target, tolerance, overshootPercent;

        Config(String name, DcMotorSimple.Direction direction, double target, double tolerance, double overshootPercent) {
            this.name = name;
            this.direction = direction;
            this.target = target;
            this.tolerance = tolerance;
            this.overshootPercent = overshootPercent;
        }
    }

    /** 스텝 응답 측정 결과. */
    static final class StepStats {
        double riseSec = Double.NaN;   // target - tolerance 도달 시간
        double peak;                   // 최고 속도
        double windowMean, windowStd;  // 마지막 구간 평균 / 흔들림 (필터된 속도 기준, 천천히 오르내리는 추세는 뺌)
        double lost;                   // 목표에서 벗어난 양의 합 ∫|target - v|dt (작을수록 빨리 회복)

        double overshootPercent(double target) { return Math.max(0, (peak - target) / target * 100); }
        double noise() { return windowStd; }
        double steadyError(double target) { return windowMean - target; }
    }

    static final class FeedforwardResult {
        double slope, intercept, maxVelocity12V, powerForTarget12V, f;
    }

    static final class Verification {
        double spinUpSec, recoverySec, overshootPercent, steadyError, noise;
        boolean stable;

        /** 불합격 이유. 합격이면 null. */
        private String failure(Config cfg) {
            if (!stable) return "speed oscillates or overshoots the target";
            if (Double.isNaN(spinUpSec) || Double.isNaN(recoverySec)) return "did not reach the target speed in time";
            if (Math.abs(steadyError) > cfg.tolerance / 2) return "speed stays off the target";
            return null;
        }

        boolean passed(Config cfg) { return failure(cfg) == null; }

        /** FTC DS integrated 앱이 Passed / Failed: 로 시작하는 이 글을 읽는다. 바꾸면 앱의 team.ts도 바꿔야 한다. */
        String verdict(Config cfg) {
            return passed(cfg) ? "Passed (shoot a few balls to double-check)" : "Failed: " + failure(cfg);
        }
    }

    /** 슈터를 다루는 TuningOpMode 공통 기능. */
    abstract static class ShooterOpMode<R> extends TuningOpMode<R> {
        /** 공을 쏜 직후를 흉내 낸 시작 속도 (목표의 90%). 너무 낮추면 모터가 최대 파워로만 돌아 P 차이가 안 보인다. */
        static final double DROP_RATIO = 0.9;
        /** 시작 속도로 맞출 때 쓰는 P. 시험하는 P와 상관없이 항상 같은 상태에서 출발하게 한다. */
        static final double SETUP_P = 16;
        static final double VELOCITY_FILTER_SEC = 0.04;
        final Config cfg;
        double p, i, f;
        DcMotorEx motor;
        String status = "";

        ShooterOpMode(String name, String description, Config cfg) {
            super(name, description, false);
            this.cfg = cfg;
        }

        @Override
        protected final R runTuningOpMode() throws InterruptedException {
            motor = hardwareMap.get(DcMotorEx.class, cfg.name);
            motor.setDirection(cfg.direction);
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            waitForStart();
            try {
                return runShooter();
            } finally {
                motor.setPower(0);
            }
        }

        /** null을 반환하면 중단된 것으로 본다. */
        abstract R runShooter() throws InterruptedException;

        boolean active() { return opModeIsActive() && !isStopRequested(); }

        double voltage() {
            double lowest = Double.POSITIVE_INFINITY;
            for (VoltageSensor s : hardwareMap.voltageSensor) {
                double v = s.getVoltage();
                if (v > 0 && v < lowest) lowest = v;
            }
            return Double.isInfinite(lowest) ? 12.0 : lowest;
        }

        /** Action과 같은 방식: F는 12V 기준 값 → 현재 전압으로 보정해서 적용. */
        void applyPidf(double p, double i, double d, double f12) {
            motor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                    new PIDFCoefficients(p, i, d, f12 * 12.0 / voltage()));
        }

        void show(String line) {
            telemetry.addLine(status);
            telemetry.addLine(line);
            telemetry.update();
        }

        /** 슈터를 세우고 거의 멈출 때까지(최대 5초) 기다린다. */
        void coastToStop() {
            motor.setPower(0);
            long end = System.nanoTime() + 5_000_000_000L;
            while (active() && System.nanoTime() < end && Math.abs(motor.getVelocity()) > 30) {
                show(String.format(Locale.US, "Waiting to stop  %.0f ticks/s", motor.getVelocity()));
            }
        }

        /** 속도를 목표의 90%로 떨어뜨렸다가 회복시키는 시험. 떨어진 뒤의 반응은 공을 쏜 직후와 같다. */
        StepStats recover(double seconds, double windowSec) {
            double low = cfg.target * DROP_RATIO;
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            applyPidf(SETUP_P, 0, 0, f);
            motor.setVelocity(low);
            long begin = System.nanoTime();
            int near = 0;
            while (active() && near < 10 && System.nanoTime() - begin < 2_500_000_000L) {
                double v = motor.getVelocity();
                near = Math.abs(v - low) <= Math.max(20, low * 0.015) ? near + 1 : 0;
                show(String.format(Locale.US, "Getting ready  %.0f / %.0f ticks/s", v, low));
            }
            applyPidf(p, i, 0, f);
            return respond(seconds, windowSec);
        }

        /** 정지 상태에서 목표까지 올리는 시험. */
        StepStats spinUp(double seconds, double windowSec) {
            coastToStop();
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            applyPidf(p, i, 0, f);
            return respond(seconds, windowSec);
        }

        /** 목표 속도를 주고 응답을 측정한다. */
        private StepStats respond(double seconds, double windowSec) {
            StepStats s = new StepStats();
            s.peak = -Double.MAX_VALUE;
            double st = 0, stt = 0, sv = 0, svv = 0, stv = 0;
            int count = 0;

            motor.setVelocity(cfg.target);
            long start = System.nanoTime(), last = start;
            double filtered = motor.getVelocity();
            while (active()) {
                long now = System.nanoTime();
                double t = (now - start) / 1e9;
                if (t >= seconds) break;
                // 엔코더 속도는 순간 튐이 크다 → 짧은 EMA로 걸러서 판단 (튐 때문에 진동으로 오판하지 않게)
                double dt = (now - last) / 1e9;
                last = now;
                double alpha = dt / (VELOCITY_FILTER_SEC + dt);
                filtered += alpha * (motor.getVelocity() - filtered);

                s.peak = Math.max(s.peak, filtered);
                s.lost += Math.abs(cfg.target - filtered) * dt;
                if (Double.isNaN(s.riseSec) && filtered >= cfg.target - cfg.tolerance) s.riseSec = t;
                if (t >= seconds - windowSec) {
                    st += t; stt += t * t; sv += filtered; svv += filtered * filtered; stv += t * filtered;
                    count++;
                }
                show(String.format(Locale.US, "Measuring response  %.0f / %.0f ticks/s", filtered, cfg.target));
            }
            if (count > 2) {
                // 직선 추세를 뺀 나머지만 흔들림으로 본다. 안 그러면 P가 작아 천천히 오르는 것도 진동으로 오판한다.
                double varT = stt / count - st / count * st / count;
                double varV = svv / count - sv / count * sv / count;
                double cov = stv / count - st / count * sv / count;
                s.windowMean = sv / count;
                s.windowStd = Math.sqrt(Math.max(0, varV - (varT > 0 ? cov * cov / varT : 0)));
            }
            return s;
        }

        /** 오버슈트 / 진동이 기준 안에 있는지 (= P나 I가 너무 크지 않은지). 느린 건 여기서 실패로 보지 않는다. */
        boolean stable(StepStats s) {
            return s.overshootPercent(cfg.target) <= cfg.overshootPercent
                    && s.noise() <= cfg.tolerance / 2;
        }

        String describe(StepStats s) {
            return String.format(Locale.US, "rise %s  lost %.0f  overshoot %.1f%%  σ %.0f  sse %.0f",
                    Double.isNaN(s.riseSec) ? "not reached" : String.format(Locale.US, "%.2fs", s.riseSec), s.lost,
                    s.overshootPercent(cfg.target), s.noise(), s.steadyError(cfg.target));
        }

        /** 왜 불안정한지 한 단어로. */
        String failReason(StepStats s) {
            if (s.overshootPercent(cfg.target) > cfg.overshootPercent) return "overshoot";
            return "oscillation";
        }
    }

    // ───────────────────────── 1) F ─────────────────────────

    static final class FeedforwardId extends ShooterOpMode<FeedforwardResult> {
        private static final double[] POWERS = {0.3, 0.45, 0.6, 0.75, 0.9, 1.0};

        FeedforwardId(Config cfg) {
            super("Feedforward (F)", "Spins the shooter at several powers to measure how speed follows power, then corrects F by the error left at the target speed. About 40 seconds.", cfg);
        }

        @Override
        FeedforwardResult runShooter() {
            List<double[]> samples = new ArrayList<>(); // {power@12V, velocity}
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            for (int k = 0; k < POWERS.length && active(); k++) {
                double power = POWERS[k];
                status = String.format(Locale.US, "Measuring F %d/%d  power %.2f", k + 1, POWERS.length, power);
                motor.setPower(power);
                waitSteady();
                // 0.6초 평균
                double vSum = 0, voltSum = 0;
                int n = 0;
                long end = System.nanoTime() + 600_000_000L;
                while (active() && System.nanoTime() < end) {
                    vSum += motor.getVelocity();
                    voltSum += voltage();
                    n++;
                    show(String.format(Locale.US, "Averaging  %.0f ticks/s", motor.getVelocity()));
                }
                if (n == 0) break;
                double v = vSum / n, volt = voltSum / n;
                samples.add(new double[]{power * volt / 12.0, v});
            }
            motor.setPower(0);
            if (!active() || samples.size() < 2) return null;

            // 최소제곱 직선: velocity = slope * power12 + intercept
            double sx = 0, sy = 0, sxx = 0, sxy = 0;
            for (double[] s : samples) { sx += s[0]; sy += s[1]; sxx += s[0] * s[0]; sxy += s[0] * s[1]; }
            int n = samples.size();
            FeedforwardResult r = new FeedforwardResult();
            r.slope = (n * sxy - sx * sy) / (n * sxx - sx * sx);
            r.intercept = (sy - r.slope * sx) / n;
            r.maxVelocity12V = r.slope + r.intercept;
            r.powerForTarget12V = (cfg.target - r.intercept) / r.slope;
            r.f = 32767.0 * r.powerForTarget12V / cfg.target;
            // 목표에 못 가는 상태면 run()에서 이유를 알려 주고 중단한다
            if (r.slope > 0 && r.maxVelocity12V >= cfg.target) r.f = refine(r.f, r.slope);
            coastToStop();
            return active() ? r : null;
        }

        /**
         * 목표 속도로 돌리면서 F를 고친다. 위 직선은 속도가 덜 올랐을 때 재서 F가 조금 크게 나오기 때문.
         * F를 한 번 고쳐서 다시 돌려 보고, 실제로 속도가 변한 만큼으로 마무리한다(허브가 P를 어떤 단위로 쓰든 맞음).
         */
        private double refine(double f0, double slope) {
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            applyPidf(SETUP_P, 0, 0, f0);
            motor.setVelocity(cfg.target);
            double e0 = steadyError(f0, 3.0);
            // 남는 오차를 메우는 데 필요한 파워 (P가 대신 내던 몫 + 속도 차이만큼) → F로 옮긴다
            double f1 = f0 + (SETUP_P + 32767.0 / slope) * e0 / cfg.target;
            double e1 = steadyError(f1, 2.0);
            double refined = f1;
            if (Math.abs(e0 - e1) >= 5) {
                double byMeasure = f1 + e1 * (f1 - f0) / (e0 - e1);
                if (Math.abs(byMeasure / f0 - 1) <= 0.15) refined = byMeasure; // 측정이 튀어 엉뚱한 값이 나오면 쓰지 않음
            }
            telemetry.log().add(String.format(Locale.US, "F %.3f → %.3f  (error left %.0f → %.0f)", f0, refined, e0, e1));
            return refined;
        }

        /** 이 F로 목표 속도를 유지할 때 평균 오차(목표 - 속도). 전압이 변하면 Action처럼 0.5초마다 다시 보정한다. */
        private double steadyError(double f12, double settleSec) {
            status = String.format(Locale.US, "Correcting F  F = %.3f", f12);
            double sum = 0;
            int n = 0;
            long start = System.nanoTime(), nextApply = start;
            long measureFrom = start + (long) (settleSec * 1e9), end = measureFrom + 1_500_000_000L;
            while (active() && System.nanoTime() < end) {
                if (System.nanoTime() >= nextApply) {
                    applyPidf(SETUP_P, 0, 0, f12);
                    nextApply += 500_000_000L;
                }
                double v = motor.getVelocity();
                if (System.nanoTime() >= measureFrom) { sum += cfg.target - v; n++; }
                show(String.format(Locale.US, "%.0f / %.0f ticks/s", v, cfg.target));
            }
            return n == 0 ? 0 : sum / n;
        }

        /** 속도 변화가 0.3초 동안 1% 이내가 될 때까지(최대 3초) 기다린다. */
        private void waitSteady() {
            long start = System.nanoTime();
            double ref = motor.getVelocity();
            long refTime = start;
            while (active() && System.nanoTime() - start < 3_000_000_000L) {
                double v = motor.getVelocity();
                show(String.format(Locale.US, "Waiting to settle  %.0f ticks/s", v));
                if (System.nanoTime() - refTime >= 300_000_000L) {
                    if (System.nanoTime() - start > 800_000_000L && Math.abs(v - ref) <= Math.max(10, Math.abs(ref) * 0.01)) return;
                    ref = v;
                    refTime = System.nanoTime();
                }
            }
        }
    }

    // ───────────────────────── 2) P ─────────────────────────

    static final class PSearch extends ShooterOpMode<Double> {
        private static final double MIN_P = 1, START_P = 4, MAX_P = 256;
        private static final double GROW = 2.0;
        /** 우연히 잘 나온 한 번에 속지 않게 P마다 이만큼 반복해서 평균낸다. */
        private static final int REPEATS = 3;
        /** 가장 좋은 것보다 이 비율 이내면 "비슷하다"고 보고 더 작은 P를 고른다. */
        private static final double SIMILAR = 1.15;
        /** 연속으로 이만큼 불안정하면 더 키워도 나빠지기만 하므로 중단. */
        private static final int MAX_UNSTABLE_IN_ROW = 2;

        PSearch(Config cfg, double f) {
            super("Proportional (P)", "Copies the 10% speed drop of a shot, 3 times for each P = 4, 8, 16 …, and picks the smallest P that recovers fast enough. About 45 seconds.", cfg);
            this.f = f;
        }

        @Override
        Double runShooter() {
            List<double[]> good = new ArrayList<>(); // {P, lost}
            int unstableInRow = 0;
            for (double tryP = START_P; tryP <= MAX_P && active(); tryP *= GROW) {
                if (test(tryP, good)) unstableInRow = 0;
                else if (++unstableInRow >= MAX_UNSTABLE_IN_ROW) break;
            }
            for (double tryP = START_P / GROW; good.isEmpty() && tryP >= MIN_P && active(); tryP /= GROW) test(tryP, good);
            coastToStop();
            if (!active()) return null;

            double least = Double.MAX_VALUE;
            for (double[] g : good) least = Math.min(least, g[1]);
            double best = Double.NaN;
            for (double[] g : good) if (g[1] <= least * SIMILAR && !(g[0] >= best)) best = g[0];
            return best;
        }

        /** 한 P를 REPEATS번 시험한다. 안정적이면 good에 넣고 true. */
        private boolean test(double tryP, List<double[]> good) {
            p = tryP;
            StepStats mean = new StepStats();
            mean.riseSec = 0;
            for (int k = 0; k < REPEATS && active(); k++) {
                status = String.format(Locale.US, "Searching P  P = %s  (%d/%d)", fmt(p), k + 1, REPEATS);
                StepStats s = recover(1.0, 0.5);
                mean.riseSec += s.riseSec / REPEATS;
                mean.peak += s.peak / REPEATS;
                mean.windowMean += s.windowMean / REPEATS;
                mean.windowStd += s.windowStd / REPEATS;
                mean.lost += s.lost / REPEATS;
            }
            if (!active()) return false;
            boolean ok = stable(mean);
            if (ok) good.add(new double[]{p, mean.lost});
            telemetry.log().add("P " + fmt(p) + (ok ? " OK    " : " " + failReason(mean) + "  ") + describe(mean));
            return ok;
        }
    }

    // ───────────────────────── 3) I ─────────────────────────

    static final class ISearch extends ShooterOpMode<Double> {
        private static final double[] CANDIDATES = {0, 0.05, 0.1, 0.25, 0.5, 1.0};

        ISearch(Config cfg, double p, double f) {
            super("Integral (I)", "Checks whether a steady error is left, and picks the smallest I that removes it. About 30 seconds.", cfg);
            this.p = p;
            this.f = f;
        }

        @Override
        Double runShooter() {
            double goodError = Math.max(5, cfg.tolerance * 0.25);
            double bestI = 0, bestErr = Double.MAX_VALUE;
            for (int k = 0; k < CANDIDATES.length && active(); k++) {
                i = CANDIDATES[k];
                status = String.format(Locale.US, "Searching I %d/%d  I = %s  (P = %s)", k + 1, CANDIDATES.length, fmt(i), fmt(p));
                StepStats s = recover(2.0, 1.0);
                if (!active()) return null;
                double err = Math.abs(s.steadyError(cfg.target));
                boolean ok = stable(s);
                telemetry.log().add("I " + fmt(i) + (ok ? " OK    " : " " + failReason(s) + "  ") + describe(s));

                if (!ok) break;                        // I가 커서 오버슈트/진동 → 더 키우지 않음
                if (err < bestErr) { bestErr = err; bestI = i; }
                if (err <= goodError) break;           // 충분히 작음 → 가장 작은 I로 확정
            }
            coastToStop();
            return active() ? bestI : null;
        }
    }

    // ───────────────────────── 4) 검증 ─────────────────────────

    static final class Verify extends ShooterOpMode<Verification> {
        Verify(Config cfg, double p, double i, double f) {
            super("Verification", "Runs stop → target and 90% → target with the values found, and decides whether they pass. About 15 seconds.", cfg);
            this.p = p;
            this.i = i;
            this.f = f;
        }

        @Override
        Verification runShooter() {
            status = "Verifying 1/2: stop → target";
            StepStats fromZero = spinUp(3.0, 1.0);
            status = "Verifying 2/2: 90% → target";
            StepStats recovery = recover(2.0, 1.0);
            coastToStop();
            if (!active()) return null;

            Verification v = new Verification();
            // 정지에서 올릴 때는 마지막까지 속도가 오르는 중일 수 있어 흔들림을 따지지 않는다
            v.stable = stable(recovery) && fromZero.overshootPercent(cfg.target) <= cfg.overshootPercent;
            v.spinUpSec = fromZero.riseSec;
            v.recoverySec = recovery.riseSec;
            v.overshootPercent = Math.max(fromZero.overshootPercent(cfg.target), recovery.overshootPercent(cfg.target));
            v.steadyError = recovery.steadyError(cfg.target);
            v.noise = recovery.noise();
            return v;
        }
    }
}
