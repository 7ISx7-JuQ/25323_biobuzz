package org.firstinspires.ftc.teamcode.shooting;

/**
 * 발사 순서 상태머신 (하드웨어 없음, 단위 테스트 대상).
 *
 * <pre>
 *  PREPARING  블로커 닫힘. 조준·속도·맨 앞 공이 모두 준비되면 → OPENING
 *  OPENING    블로커 여는 중, 급탄 안 함. 다 열리면 → FEEDING
 *  FEEDING    공을 밀어 넣음. 쏘고 나서 속도가 떨어지면 → RECOVERING
 *  RECOVERING 블로커는 연 채 급탄만 멈춤. 속도가 돌아오면 → FEEDING
 *  조준이 틀어지거나 다음 공을 쏘면 안 되면 언제든 → PREPARING (블로커 닫힘)
 * </pre>
 * 공 종류가 섞여 있으면 한 발마다 PREPARING 으로 돌아가서 RPM·통로 크기를 다시 맞춘다.
 */
public class ShotSequencer {
    public enum State { PREPARING, OPENING, FEEDING, RECOVERING }

    public enum Feed { STOP, INDEX, FIRE }

    /** 한 루프의 입력. */
    public static class Inputs {
        /** 터렛·후드·통로·쐐기가 목표에 있고 발사가 허용됨. */
        public boolean aimReady;
        /** RPM 이 발사 시작 범위 안 / 급탄 유지 범위 안. */
        public boolean speedReady, speedOk;
        /** 블로커가 다 열림. */
        public boolean gateOpened;
        /** 맨 앞 슬롯에 공이 있음 / 공이 하나라도 있음 / 공 종류가 섞여 있음. */
        public boolean frontPresent, anyBall, mixed;
        /** 다음 공이 쏴도 되는 공임 (상대 NECTAR 아님). */
        public boolean ballAllowed;
    }

    private State state = State.PREPARING;

    public void reset() { state = State.PREPARING; }

    public State state() { return state; }

    public void update(Inputs in) {
        boolean canContinue = in.aimReady && in.ballAllowed && in.anyBall && (in.frontPresent || !in.mixed);
        if (!canContinue) {
            state = State.PREPARING;
            return;
        }
        switch (state) {
            case PREPARING:
                if (in.frontPresent && in.speedReady) state = State.OPENING;
                break;
            case OPENING:
                if (in.gateOpened) state = State.FEEDING;
                break;
            case FEEDING:
                if (!in.speedOk) state = in.mixed ? State.PREPARING : State.RECOVERING;
                break;
            case RECOVERING:
                if (in.speedReady) state = State.FEEDING;
                break;
        }
    }

    public boolean gateOpen() { return state != State.PREPARING; }

    /** 피딩(인테이크 모터) 동작. 블로커가 닫힌 동안에는 맨 앞 슬롯이 비었을 때만 다음 공을 당겨 온다. */
    public Feed feed(Inputs in) {
        if (state == State.FEEDING) return Feed.FIRE;
        if (state == State.PREPARING && in.anyBall && !in.frontPresent) return Feed.INDEX;
        return Feed.STOP;
    }
}
