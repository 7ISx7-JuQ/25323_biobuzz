package org.firstinspires.ftc.teamcode.config;

import com.bylazar.configurables.annotations.Configurable;

/**
 * 공 색 표시등 (goBILDA RGB Indicator Light, 3118-0808-0002). 서보 위치 값이 색을 정한다.
 * 제품 표: 꺼짐 0, 빨강 0.277, 주황 0.333, 노랑 0.388, 초록 0.500, 파랑 0.611, 보라 0.722, 흰색 1.0.
 */
@Configurable
public class LightConfig {
    public static double OFF = 0.0, YELLOW = 0.388, BLUE = 0.611, WHITE = 1.0;
    /** 표의 0.277 은 꺼지는 경계(1100 µs)와 거의 같아서 조금 올렸다. */
    public static double RED = 0.280;
    /** 상대 NECTAR 경고: 켜짐·꺼짐이 한 번씩 바뀌는 시간 (초). */
    public static double BLINK_S = 0.15;
}
