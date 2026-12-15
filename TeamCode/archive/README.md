# archive

2026-12-15 이전 코드 보관소. `src/` 밖이라 **빌드되지 않고 Driver Station 에도 나오지 않는다.** 참고용이며 수정하지 않는다.

| 폴더 | 내용 |
|---|---|
| `legacy/` | 11/21 대회 로봇 코드(SDK LinearOpMode). 측정값(쐐기·블로커 위치, PIDF, 예열 속도)의 출처 |
| `RobotMechanism_new/`, `root/` | 첫 NextFTC 시도 (TeleOP, Robot, MoveTest) |
| `regressionTest/` | RPM 회귀 테스트 초안 → 지금은 `opmodes/test/ShotDataCollect` |

다시 쓰려면 파일을 `src/main/java/org/firstinspires/ftc/teamcode/` 아래로 옮기고 `package` 를 맞춘다.
이때 `NextRobot` 구현체를 같이 옮기면 NextFTC 가 로봇을 못 만들므로(1개만 허용) `@Disabled` 를 붙인다.
