# 25323 BIOBUZZ 로봇 코드 안내

버튼 배치는 `opmodes/teleop/CompetitionTeleOp`, 포트 표는 `config/HardwareNames` 맨 위 주석에 있다.

## 구조 (`src/main/java/org/firstinspires/ftc/teamcode/`)

| 폴더 | 역할 | 이럴 때 고친다 |
|---|---|---|
| `config/` | 튜닝 값, 포트, 필드 좌표 | 값을 측정했을 때 (대부분 여기만) |
| `game/`, `shooting/`, `util/` | 하드웨어 없는 계산. PC 에서 테스트됨 | 판별·조준·발사 순서를 바꿀 때 |
| `subsystems/` | 장치 하나당 클래스 하나 | 장치를 추가·교체할 때 |
| `commands/` | 여러 장치를 묶은 동작 | 줍기·발사 동작을 바꿀 때 |
| `robot/` | 로봇 전체, 발사 계획, 경기 상태 | 장치를 새로 등록할 때 |
| `opmodes/` | TeleOp, Auto, 시험용 | 버튼·오토 루틴을 바꿀 때 |
| `pedro/` | Pedro 설정과 튜너 | 주행 튜닝할 때 |

지킬 것
- 장치 하나는 `subsystems/` 의 클래스 하나만 만든다. 구동 모터와 Pinpoint 는 Pedro 만 쓴다.
- `NextRobot` 구현체는 `BiobuzzRobot` 하나뿐이어야 한다.
- Panels 에서 바꾼 값은 앱을 다시 켜면 사라진다. 찾은 값은 `config/` 에 적는다.
- 고친 뒤에는 `./gradlew :TeamCode:testDebugUnitTest`. 오토 위치를 바꾸면 벽·HIVE 충돌도 같이 검사된다.

## 로봇에서 처음 돌리는 순서

1. Configure Robot 을 포트 표대로 등록 (`turret` 은 **Servo** 로).
2. **Hardware Check**: 방향과 서보 위치 측정 → `config/` 의 "임의" 값 교체. 쐐기·터렛 링크는 처음엔 빼 둔다.
3. 튜너 페이지(http://192.168.43.1:10158): Mecanum → Pinpoint → Foresight. 결과를 `pedro/Constants` 에 넣고 `FORESIGHT_TUNED = true`.
   (Foresight 전에도 TeleOp 은 되고, Auto 만 막힌다.)
4. `ShooterConfig` 의 `KV`, `KP` 조정: 목표 RPM 과 실제 RPM 이 붙는지 확인.
5. **Shot Data Collect** 로 거리별 값 수집 → `config/ShotTables`. 멈춰서 잘 들어간 뒤에 `LEAD_GAIN`(이동 중 발사) 조정.
6. 오토 시작 위치가 정해지면 `AutoConfig`.
