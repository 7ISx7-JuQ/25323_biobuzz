package org.firstinspires.ftc.teamcode.pedro.procedures;

import com.pedropathing.tuning.autotune.Inputs;
import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.TuningOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.shooting.FlywheelController;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pedro Tuning 웹 UI에서 실행하는 플라이휠 속도 제어 자동 튜너. ShooterConfig의 KS, KV, KP를 찾는다.
 *
 * <ol>
 *   <li>방향 확인: 약한 파워로 돌려, 엔코더가 앞으로 도는 것으로 읽는지 본다.</li>
 *   <li>KS, KV (피드포워드): 여러 속도를 붙잡아 두고 그때 필요한 전압을 잰다 → 전압 = KS + KV · RPM.
 *       거리마다 RPM이 달라지므로 목표 하나가 아니라 직선 전체를 맞춘다.</li>
 *   <li>KP: 공을 쏴서 속도가 떨어진 상황(목표의 90% → 100%)을 KP마다 3번씩 재고,
 *       가장 빨리 회복하는 것과 비슷한 KP 중 <b>가장 작은 값</b>을 고른다 (KP가 크면 센서 잡음까지 키워 모터가 떤다).</li>
 *   <li>검증: 정지 → 목표, 90% → 목표 응답으로 합격/불합격을 표시한다. 흔들리면 KP를 절반으로 낮춰 다시 본다.</li>
 *   <li>적용: 합격이면 찾은 값을 ShooterConfig에 바로 넣는다 (코드 파일은 바뀌지 않으므로 로봇을 끄면 원래 값).</li>
 * </ol>
 *
 * 계산식은 {@link FlywheelController}와 똑같다: 파워 = (KS + KV·목표 + KP·오차) / 배터리 전압, 0~1 (역방향으로 제동하지 않음).
 */
public class ShooterTuner extends Procedure {
    public ShooterTuner() {
        super("Shooter PIDF Tuner", "Finds the flywheel's velocity gains (KS, KV, KP) automatically. Remove all balls before running.");
    }

    /** ShotTables의 임시 값과 Shot Data Collect의 시작 값. 실제로 많이 쏘는 RPM을 튜닝 페이지에서 입력한다. */
    private static final double DEFAULT_TARGET_RPM = 2900;

    @Override
    public void run() throws InterruptedException {
        Inputs in = inputs("Shooter", "Enter a typical shooting speed (motor RPM) and the performance you want.");
        Inputs.Field<Double> target = in.d("Target Speed (RPM)").min(500.0).withDefault(DEFAULT_TARGET_RPM);
        Inputs.Field<Double> tolerance = in.d("Speed Tolerance (RPM)").min(10.0).withDefault(ShooterConfig.READY_TOLERANCE_RPM);
        Inputs.Field<Double> overshoot = in.d("Max Overshoot (%)").min(0.0).withDefault(3.0);
        Inputs.Field<Boolean> apply = in.b("Apply to the robot right away if passed (reverts when the robot is turned off)").withDefault(true);
        awaitInputs(in);

        Config cfg = new Config(target.get(), tolerance.get(), overshoot.get());

        confirmation("Safety", "The flywheel will spin several times, up to full power. Remove all balls, and keep hands and cables away from it. It keeps spinning for a while after the motor stops. Takes 2 to 4 minutes in total.");

        // 0) 앞으로 도는지
        String problem = runOpMode(new DirectionCheck(cfg));
        if (problem == null) abort("Stopped.");
        if (!problem.isEmpty()) abort(problem);

        // 1) KS, KV
        Feedforward ff = runOpMode(new FeedforwardId(cfg));
        if (ff == null) abort("Stopped.");
        if (!(ff.kV > 0)) abort("Speed does not rise with power. Check the encoder cable and that the flywheel turns freely.");
        if (ff.voltsForTarget >= 12)
            abort(String.format(Locale.US, "Top speed at 12V full power is about %.0f RPM, below the target of %.0f. Lower the target speed.",
                    ff.maxRpm12V(), cfg.target));
        double kS = ff.kS, kV = ff.kV;
        result("Max Speed @12V (RPM, estimated)", fmt(ff.maxRpm12V()));
        result("Voltage for Target (V)", fmt(ff.voltsForTarget));
        result("KS", fmt(kS));
        result("KV", fmt(kV));

        // 2) KP
        Double kP = runOpMode(new PSearch(cfg, kS, kV));
        if (kP == null) abort("Stopped.");
        if (kP.isNaN()) abort("Speed oscillates even at the smallest KP. Check the encoder wiring and that the flywheel is fastened.");

        // 3) 검증 (흔들리면 KP를 절반으로 낮춰 다시)
        Verification v = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            if (attempt > 0) {
                if (kP <= PSearch.MIN_P) break;
                kP /= 2;
            }
            v = runOpMode(new Verify(cfg, kP, kS, kV));
            if (v == null) abort("Stopped.");
            if (v.stable) break;
        }
        result("Verdict", v.verdict(cfg));
        String before = String.format(Locale.US, "KS = %s, KV = %s, KP = %s",
                fmt(ShooterConfig.KS), fmt(ShooterConfig.KV), fmt(ShooterConfig.KP));
        if (apply.get() && v.passed(cfg)) {
            // FlywheelController가 다음 루프부터 이 값을 쓴다. 코드 파일은 그대로라 계속 쓰려면 아래 코드를 옮겨 적어야 한다.
            ShooterConfig.KS = kS;
            ShooterConfig.KV = kV;
            ShooterConfig.KP = kP;
            result("Applied to Robot", "Yes (until the robot is turned off or code is uploaded)");
        } else {
            result("Applied to Robot", v.passed(cfg) ? "No (unchecked)" : "No (failed)");
        }
        result("Values Before Tuning", before);
        result("KP", fmt(kP));
        result("Spin-up 0 → target (s)", time(v.spinUpSec));
        result("Recovery 90% → target (s)", time(v.recoverySec));
        result("Overshoot (%)", fmt(v.overshootPercent));
        result("Steady-state Error (RPM)", fmt(v.steadyError));
        result("Noise σ (RPM)", fmt(v.noise));

        // ShooterConfig.java에 있는 줄과 같은 모양. FTC DS integrated 앱이 이 글을 읽어 코드에 저장한다.
        code(Language.JAVA, String.format(Locale.US,
                "// config/ShooterConfig.java  (" + v.verdict(cfg) + ")\n" +
                "// tuned at %.0f RPM\n" +
                "public static double KS = %s, KV = %s, KP = %s;",
                cfg.target, fmt(kS), fmt(kV), fmt(kP)));
    }

    /** KV는 0.00253처럼 아주 작으므로 소수 일곱째 자리까지 쓴다. 큰 수는 짧게. */
    static String fmt(double v) {
        String s = String.format(Locale.US, Math.abs(v) >= 1 ? "%.2f" : "%.7f", v);
        return s.replaceAll("0+$", "").replaceAll("\\.$", ".0");
    }

    static String time(double sec) { return Double.isNaN(sec) ? "not reached" : fmt(Math.round(sec * 1000) / 1000.0); }

    // ───────────────────────── 공통 ─────────────────────────

    static final class Config {
        final double target, tolerance, overshootPercent;

        Config(double target, double tolerance, double overshootPercent) {
            this.target = target;
            this.tolerance = tolerance;
            this.overshootPercent = overshootPercent;
        }
    }

    /** 스텝 응답 측정 결과. */
    static final class StepStats {
        double riseSec = Double.NaN;   // target - tolerance 도달 시간
        double peak;                   // 최고 속도
        double windowMean, windowStd;  // 마지막 구간 평균 / 흔들림 (천천히 오르내리는 추세는 뺌)
        double lost;                   // 목표에서 벗어난 양의 합 ∫|target - v|dt (작을수록 빨리 회복)

        double overshootPercent(double target) { return Math.max(0, (peak - target) / target * 100); }
        double noise() { return windowStd; }
        double steadyError(double target) { return windowMean - target; }
    }

    static final class Feedforward {
        double kS, kV, voltsForTarget;

        double maxRpm12V() { return (12 - kS) / kV; }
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
        /** 공을 쏜 직후를 흉내 낸 시작 속도 (목표의 90%). 너무 낮추면 모터가 최대 파워로만 돌아 KP 차이가 안 보인다. */
        static final double DROP_RATIO = 0.9;
        /** 속도를 붙잡아 둘 때 쓰는 KP. 시험하는 KP와 상관없이 항상 같은 상태에서 출발하게 한다. */
        static final double HOLD_P = 0.01;
        /** 경기 때 루프는 다른 일도 하느라 느리다. 튜너만 빠르게 돌면 실제로는 떨리는 큰 KP를 고르게 되므로 맞춰 둔다. */
        static final double LOOP_SEC = 0.02;
        static final double SPEED_FILTER_SEC = 0.04;

        final Config cfg;
        double kP, kS, kV;
        DcMotorEx motor;
        /** 속도. 엔코더 속도는 순간 튐이 커서 짧은 EMA로 거른다 (튐을 진동으로 오판하지 않게). */
        double rpm;
        /** 이번 루프에 모터에 준 전압. */
        double volts;
        String status = "";
        private double voltage = 12, written = Double.NaN;
        private long lastStep, nextVoltage;

        ShooterOpMode(String name, String description, Config cfg) {
            super(name, description, false);
            this.cfg = cfg;
        }

        @Override
        protected final R runTuningOpMode() throws InterruptedException {
            motor = hardwareMap.get(DcMotorEx.class, HardwareNames.SHOOTER);
            motor.setDirection(ShooterConfig.FLYWHEEL_REVERSED ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER); // 허브의 PIDF를 쓰지 않고 파워를 직접 준다
            waitForStart();
            try {
                lastStep = System.nanoTime();
                rpm = measure();
                return runShooter();
            } finally {
                motor.setPower(0);
            }
        }

        /** null을 반환하면 중단된 것으로 본다. */
        abstract R runShooter() throws InterruptedException;

        boolean active() { return opModeIsActive() && !isStopRequested(); }

        private double measure() { return motor.getVelocity() * 60 / ShooterConfig.TICKS_PER_REV; }

        private double readVoltage() {
            double lowest = Double.POSITIVE_INFINITY;
            for (VoltageSensor s : hardwareMap.voltageSensor) {
                double v = s.getVoltage();
                if (v > 6 && v < lowest) lowest = v;
            }
            return Double.isInfinite(lowest) ? 12.0 : lowest;
        }

        /** 다음 루프 시각까지 기다렸다가 속도를 읽어 돌려준다. */
        private double tick(long voltagePeriodNs) throws InterruptedException {
            while (active() && System.nanoTime() - lastStep < LOOP_SEC * 1e9) Thread.sleep(1);
            long now = System.nanoTime();
            double dt = (now - lastStep) / 1e9;
            lastStep = now;
            double measured = measure();
            rpm += dt / (SPEED_FILTER_SEC + dt) * (measured - rpm);
            if (now >= nextVoltage) {
                voltage = readVoltage();
                nextVoltage = now + voltagePeriodNs;
            }
            return measured;
        }

        private void write(double power) {
            power = Math.max(0, Math.min(1, power));
            volts = power * voltage;
            // NextFTC: 0.01보다 작은 변화는 보내지 않는다
            if (Double.isNaN(written) || Math.abs(written - power) > 0.01 || (power == 0 && written != 0)) {
                motor.setPower(power);
                written = power;
            }
        }

        /** 한 루프: 정해진 파워. */
        void drive(double power) throws InterruptedException {
            tick(100_000_000L);
            write(power);
        }

        /** 한 루프: FlywheelController와 같은 식으로 target RPM을 따라간다. */
        void follow(double target, double p) throws InterruptedException {
            double measured = tick(250_000_000L); // Flywheel도 전압을 0.25초마다 읽는다
            write((kS + kV * target + p * (target - measured)) / Math.max(voltage, 6));
        }

        void show(String line) {
            telemetry.addLine(status);
            telemetry.addLine(line);
            telemetry.update();
        }

        /** 모터를 끄고 거의 멈출 때까지 기다린다. 저절로 멈추는 데 오래 걸릴 수 있어 넉넉히 준다. */
        void coastToStop() throws InterruptedException {
            long end = System.nanoTime() + 20_000_000_000L;
            do {
                drive(0);
                show(String.format(Locale.US, "Waiting for the flywheel to stop  %.0f RPM", rpm));
            } while (active() && System.nanoTime() < end && Math.abs(rpm) > 60);
        }

        /** 속도를 목표의 90%로 떨어뜨렸다가 회복시키는 시험. 떨어진 뒤의 반응은 공을 쏜 직후와 같다. */
        StepStats recover(double seconds, double windowSec) throws InterruptedException {
            double low = cfg.target * DROP_RATIO;
            long begin = System.nanoTime();
            int near = 0;
            while (active() && near < 10 && System.nanoTime() - begin < 8_000_000_000L) {
                if (rpm > low * 1.01) drive(0); // 반대로 밀지 않고 저절로 느려지게 둔다
                else follow(low, HOLD_P);
                near = Math.abs(rpm - low) <= low * 0.012 ? near + 1 : 0;
                show(String.format(Locale.US, "Getting ready  %.0f / %.0f RPM", rpm, low));
            }
            return respond(seconds, windowSec, seconds);
        }

        /** 정지 상태에서 목표까지 올리는 시험. 목표에 닿고 1.5초 뒤에 끝낸다. */
        StepStats spinUp(double maxSeconds) throws InterruptedException {
            coastToStop();
            return respond(maxSeconds, 1.0, 1.5);
        }

        /** 목표 속도를 주고 응답을 측정한다. seconds가 지나거나, 목표에 닿고 afterRise초가 지나면 끝난다. */
        private StepStats respond(double seconds, double windowSec, double afterRise) throws InterruptedException {
            StepStats s = new StepStats();
            s.peak = -Double.MAX_VALUE;
            List<double[]> window = new ArrayList<>(); // {t, rpm}
            long start = System.nanoTime();
            double last = 0;
            while (active()) {
                follow(cfg.target, kP);
                double t = (lastStep - start) / 1e9;
                if (t >= seconds || t >= s.riseSec + afterRise) break;
                s.peak = Math.max(s.peak, rpm);
                s.lost += Math.abs(cfg.target - rpm) * (t - last);
                last = t;
                if (Double.isNaN(s.riseSec) && rpm >= cfg.target - cfg.tolerance) s.riseSec = t;
                window.add(new double[]{t, rpm});
                while (window.get(0)[0] < t - windowSec) window.remove(0);
                show(String.format(Locale.US, "Measuring response  %.0f / %.0f RPM", rpm, cfg.target));
            }
            int n = window.size();
            if (n > 2) {
                // 직선 추세를 뺀 나머지만 흔들림으로 본다. 안 그러면 천천히 오르는 것도 진동으로 오판한다.
                double st = 0, stt = 0, sv = 0, svv = 0, stv = 0;
                for (double[] w : window) { st += w[0]; stt += w[0] * w[0]; sv += w[1]; svv += w[1] * w[1]; stv += w[0] * w[1]; }
                double varT = stt / n - st / n * st / n;
                double varV = svv / n - sv / n * sv / n;
                double cov = stv / n - st / n * sv / n;
                s.windowMean = sv / n;
                s.windowStd = Math.sqrt(Math.max(0, varV - (varT > 0 ? cov * cov / varT : 0)));
            }
            return s;
        }

        /** 오버슈트 / 진동이 기준 안에 있는지 (= KP가 너무 크지 않은지). 느린 건 여기서 실패로 보지 않는다. */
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

    // ───────────────────────── 0) 방향 확인 ─────────────────────────

    /** 문제가 있으면 그 설명을, 없으면 ""을 돌려준다. */
    static final class DirectionCheck extends ShooterOpMode<String> {
        private static final double POWER = 0.25;
        /** 이보다 느리면 돌지 않는 것으로 본다. */
        private static final double MIN_RPM = 150;
        /** 이만큼 돌면 방향을 판단하기에 충분하다. */
        private static final double CLEAR_RPM = 500;
        private static final double MAX_SEC = 8;

        DirectionCheck(Config cfg) {
            super("Direction Check", "Turns the flywheel gently to check its direction and encoder. Watch that it turns in the shooting direction. Up to 8 seconds.", cfg);
        }

        @Override
        String runShooter() throws InterruptedException {
            status = "Checking the direction";
            double sum = 0, measureFrom = MAX_SEC - 0.5;
            int n = 0;
            long start = System.nanoTime();
            for (double t = 0; active() && t < measureFrom + 0.5; t = (System.nanoTime() - start) / 1e9) {
                drive(POWER * Math.min(1, t)); // 1초에 걸쳐 천천히 올린다
                // 충분히 돌면 그때부터 0.5초를 잰다
                if (Math.abs(rpm) > CLEAR_RPM) measureFrom = Math.min(measureFrom, t);
                if (t >= measureFrom) { sum += rpm; n++; }
                show(String.format(Locale.US, "%.0f RPM", rpm));
            }
            if (!active() || n == 0) return null;
            double mean = sum / n;
            String measured = String.format(Locale.US, " (measured %.0f RPM)", mean);
            if (Math.abs(mean) < MIN_RPM)
                return "No speed at low power. Check the motor cable, the encoder cable, and that the flywheel turns freely" + measured + ".";
            if (mean < 0)
                return "The measured speed is negative. Check FLYWHEEL_REVERSED in ShooterConfig.java and the motor and encoder cables" + measured + ".";
            telemetry.log().add("Direction OK" + measured);
            return "";
        }
    }

    // ───────────────────────── 1) KS, KV ─────────────────────────

    static final class FeedforwardId extends ShooterOpMode<Feedforward> {
        /** 목표의 이 비율로 속도를 붙잡아 둔다. 마지막에 목표를 한 번 더 재서 KV를 목표 속도에 정확히 맞춘다. */
        private static final double[] SPEEDS = {0.4, 0.6, 0.8, 1.0, 1.0};

        FeedforwardId(Config cfg) {
            super("Feedforward (KS, KV)", "Holds several speeds and measures the voltage each one needs. About 30 seconds.", cfg);
        }

        @Override
        Feedforward runShooter() throws InterruptedException {
            kS = 0;
            kV = 12.0 / 6000; // 첫 어림값 (6000rpm 모터). 한 점을 잴 때마다 실제 값으로 고친다
            List<double[]> samples = new ArrayList<>(); // {rpm, 전압}
            for (int k = 0; k < SPEEDS.length && active(); k++) {
                double goal = cfg.target * SPEEDS[k];
                status = String.format(Locale.US, "Measuring KS, KV %d/%d  %.0f RPM", k + 1, SPEEDS.length, goal);
                hold(goal);
                double[] sample = average(goal);
                if (sample == null || sample[0] < 100) return active() ? new Feedforward() : null;
                samples.add(sample);
                kV = sample[1] / sample[0];
                telemetry.log().add(String.format(Locale.US, "%.0f RPM needs %.2f V", sample[0], sample[1]));
            }
            if (!active()) return null;

            // 최소제곱 직선: 전압 = KS + KV · rpm
            double sx = 0, sy = 0, sxx = 0, sxy = 0;
            for (double[] s : samples) { sx += s[0]; sy += s[1]; sxx += s[0] * s[0]; sxy += s[0] * s[1]; }
            int n = samples.size();
            double slope = (n * sxy - sx * sy) / (n * sxx - sx * sx);
            double[] last = samples.get(n - 1);
            Feedforward r = new Feedforward();
            r.voltsForTarget = last[1] + slope * (cfg.target - last[0]);
            // KS는 마찰이라 음수일 수 없다. 어떤 KS를 쓰든 목표 속도에서 필요한 전압은 정확히 맞춘다.
            r.kS = Math.max(0, Math.min(2.4, (sy - slope * sx) / n));
            r.kV = slope > 0 ? (r.voltsForTarget - r.kS) / cfg.target : 0;
            return r;
        }

        /** 0.5초 평균 속도가 두 번 연속 거의 변하지 않을 때까지(최대 10초) 붙잡아 둔다. */
        private void hold(double goal) throws InterruptedException {
            long start = System.nanoTime(), from = start;
            double before = Double.NaN, sum = 0;
            int n = 0, quiet = 0;
            while (active() && System.nanoTime() - start < 10_000_000_000L && quiet < 2) {
                follow(goal, HOLD_P);
                sum += rpm;
                n++;
                if (System.nanoTime() - from >= 500_000_000L) {
                    double mean = sum / n;
                    quiet = Math.abs(mean - before) <= Math.max(5, mean * 0.003) ? quiet + 1 : 0;
                    before = mean;
                    sum = n = 0;
                    from = System.nanoTime();
                }
                show(String.format(Locale.US, "Waiting to settle  %.0f RPM", rpm));
            }
        }

        /** 1.5초 평균 {rpm, 전압}. */
        private double[] average(double goal) throws InterruptedException {
            double v = 0, p = 0;
            int n = 0;
            long end = System.nanoTime() + 1_500_000_000L;
            while (active() && System.nanoTime() < end) {
                follow(goal, HOLD_P);
                v += rpm;
                p += volts;
                n++;
                show(String.format(Locale.US, "Averaging  %.0f RPM  %.1f V", rpm, volts));
            }
            return n == 0 ? null : new double[]{v / n, p / n};
        }
    }

    // ───────────────────────── 2) KP ─────────────────────────

    static final class PSearch extends ShooterOpMode<Double> {
        private static final double MIN_P = 0.000625, START_P = 0.0025, MAX_P = 0.16;
        private static final double GROW = 2.0;
        /** 우연히 잘 나온 한 번에 속지 않게 KP마다 이만큼 반복해서 평균낸다. */
        private static final int REPEATS = 3;
        /** 가장 좋은 것보다 이 비율 이내면 "비슷하다"고 보고 더 작은 KP를 고른다. */
        private static final double SIMILAR = 1.15;
        /** 이만큼 연속으로 나아지지 않으면 (불안정하거나, 가장 좋은 것보다 빨라지지 않으면) 그만 키운다. */
        private static final int MAX_NO_GAIN = 2;

        PSearch(Config cfg, double kS, double kV) {
            super("Proportional (KP)", "Copies the 10% speed drop of a shot, 3 times for each KP, and picks the smallest KP that recovers fast enough. 1 to 2 minutes.", cfg);
            this.kS = kS;
            this.kV = kV;
        }

        @Override
        Double runShooter() throws InterruptedException {
            List<double[]> good = new ArrayList<>(); // {KP, lost}
            double least = Double.MAX_VALUE;
            int noGain = 0;
            for (double tryP = START_P; tryP <= MAX_P && active() && noGain < MAX_NO_GAIN; tryP *= GROW) {
                double lost = test(tryP, good);
                noGain = lost < least * 0.97 ? 0 : noGain + 1;
                least = Math.min(least, lost);
            }
            for (double tryP = START_P / GROW; good.isEmpty() && tryP >= MIN_P && active(); tryP /= GROW) test(tryP, good);
            if (!active()) return null;

            least = Double.MAX_VALUE;
            for (double[] g : good) least = Math.min(least, g[1]);
            double best = Double.NaN;
            for (double[] g : good) if (g[1] <= least * SIMILAR && !(g[0] >= best)) best = g[0];
            return best;
        }

        /** 한 KP를 REPEATS번 시험한다. 안정적이면 good에 넣고 lost를, 아니면 무한대를 돌려준다. */
        private double test(double tryP, List<double[]> good) throws InterruptedException {
            kP = tryP;
            StepStats mean = new StepStats();
            mean.riseSec = 0;
            for (int k = 0; k < REPEATS && active(); k++) {
                status = String.format(Locale.US, "Searching KP  KP = %s  (%d/%d)", fmt(kP), k + 1, REPEATS);
                StepStats s = recover(2.0, 0.7);
                mean.riseSec += s.riseSec / REPEATS;
                mean.peak += s.peak / REPEATS;
                mean.windowMean += s.windowMean / REPEATS;
                mean.windowStd += s.windowStd / REPEATS;
                mean.lost += s.lost / REPEATS;
            }
            if (!active()) return Double.MAX_VALUE;
            boolean ok = stable(mean);
            if (ok) good.add(new double[]{kP, mean.lost});
            telemetry.log().add("KP " + fmt(kP) + (ok ? " OK    " : " " + failReason(mean) + "  ") + describe(mean));
            return ok ? mean.lost : Double.MAX_VALUE;
        }
    }

    // ───────────────────────── 3) 검증 ─────────────────────────

    static final class Verify extends ShooterOpMode<Verification> {
        Verify(Config cfg, double kP, double kS, double kV) {
            super("Verification", "Runs stop → target and 90% → target with the values found, and decides whether they pass. About 40 seconds, mostly waiting for the flywheel to stop.", cfg);
            this.kP = kP;
            this.kS = kS;
            this.kV = kV;
        }

        @Override
        Verification runShooter() throws InterruptedException {
            status = "Verifying 1/2: stop → target";
            StepStats fromZero = spinUp(12.0);
            status = "Verifying 2/2: 90% → target";
            StepStats recovery = recover(4.0, 1.0);
            status = "Done. Keep hands away until the flywheel stops";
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
