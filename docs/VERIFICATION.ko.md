# TaCZ for Fabric & Paper 검증

[EN](VERIFICATION.md) / **한국어**

## 첫 접속 검증

2026-12-15 · 이름 변경 전 개발 빌드 `0.1.0-dev`

기준판은 TaCZ `1.2.0-hotfix-forge-mc1.20.1`이다. 이 검증은 설치와 접속의 첫 단계인 Paper 플러그인 호환성, Fabric 채널 왕복, 시험용 아이템 PDC를 대상으로 했다. [기준 릴리스](https://github.com/MCModderAnchor/TACZ/releases/tag/1.2.0-hotfix-forge-mc1.20.1)

| 환경 | 확인 결과 |
| --- | --- |
| Paper 26.4 #67 ALPHA, Temurin 25.0.5.1+2 | 서버 기동, 플러그인 활성화, `taczport status` 및 `taczport verify` 통과 |
| Paper 1.21.4 #232 STABLE, Temurin 21.0.9+10 | 같은 플러그인 JAR로 서버 기동, 플러그인 활성화, 두 명령 통과 |
| Fabric 26.4, Loader 0.20.1, Fabric API 0.169.3+26.4, Temurin 25.0.5.1+2 | 두 클라이언트가 Paper 26.4에 동시 접속. 각 클라이언트의 요청 번호와 응답 번호, 공통 서버 세션이 일치 |
| 공용 메시지 코덱, Java 21 | 요청·응답 바이트 형식과 왕복, 잘린 메시지·초과 길이·잘못된 플래그 거부 확인 |
| 빌드 재현 | Gradle 9.8.2와 Loom 1.19.7로 빌드. 같은 작업 환경에서 전체 작업을 오프라인으로 다시 실행해 두 JAR의 SHA-256이 처음 빌드와 일치 |

Fabric 클라이언트는 루프백 주소의 Paper 26.4에 오프라인 시험 계정 두 개로 접속했다. 각 클라이언트가 보낸 `taczport:hello`에 대해 같은 번호를 담은 `taczport:welcome`을 받았다. 두 응답에서 프로토콜 1과 Minecraft 26.4를 확인했다. 서버 팩 지원은 `false`로 알렸다.

`taczport verify`는 스키마 번호와 고유 ID, 리비전을 시험용 종이 아이템의 PDC에 저장한다. 서버의 ItemStack 직렬화로 얻은 바이트에서 아이템을 복원한 뒤 값이 일치하는지 확인했다.

## 첫 검증 산출물

| 파일 | SHA-256 |
| --- | --- |
| `taczport-paper-0.1.0-dev.jar` | `795228b75a010d1f08de0d107418393b79bd8cede503c57eb3fdc9c0f35cbbe8` |
| `taczport-fabric-0.1.0-dev.jar` | `121fe00044772bc6d5e315e1d244922b88fa8da4ace8215ea0df8fed2cb2d562` |

Paper JAR은 `paper-api:1.21.4-R0.1-SNAPSHOT`으로 빌드했다. `api-version`은 `1.21.4`이며 플러그인과 포함된 공용 클래스의 바이트코드 버전은 Java 21이다. 두 서버에 설치한 파일과 오프라인 재빌드 파일의 해시가 일치했다.

## 후속 검증

- 첫 장비의 입력·서버 판정·탄약·본인과 관전자 표시 및 재접속 후 인벤토리 보존은 후속 실게임 시험에 포함한다.
- Velocity 서버 이동, Fabric 싱글플레이, Vulkan·OpenGL 표현 대조, 기본팩·외부 건팩, 원작 전 기능 및 외부 모드 호환은 아직 검증하지 않았다.

## 이름 변경 후 검증 절차

1. `git remote get-url origin`과 `git remote get-url --push origin`에서 새 주소를 확인한다. GitHub에서 저장소 ID와 공개 상태를 대조하고 `git ls-remote --refs origin`으로 원격 브랜치와 태그를 확인한다. [공개 저장소](https://github.com/minsuho/tacz-fabric-paper)
2. Gradle 프로젝트명이 `tacz-fabric-paper`인지 보고 두 JAR을 빌드한다. Fabric의 `fabric.mod.json`에서 표시명과 기존 모드 ID를, Paper의 `plugin.yml`에서 공백 없는 이름 및 API 버전을 확인한다.
3. 새 Paper JAR을 양쪽 검증 서버에 설치하고 같은 SHA-256인지 확인한다. 서버 로그의 플러그인 이름과 `taczport status`, `taczport verify` 응답을 확인한다. 아이템 키는 `taczport:verification_probe`를 유지한다.

## 이름 변경 검증 결과

2026-12-15 · 개발 빌드 `0.1.0-dev`

- 기존 공개 저장소와 새 주소의 GitHub 저장소 ID가 일치했다. 공개 상태와 로컬 origin의 가져오기·푸시 주소를 확인했다. 이름 변경을 검증할 당시 로컬과 원격에 커밋이 없었다. [공개 저장소](https://github.com/minsuho/tacz-fabric-paper)
- 이름을 반영한 JAR을 Paper 26.4 #67의 Java 25와 Paper 1.21.4 #232의 Java 21에 각각 설치했다. `TaCZFabricPaper` 활성화와 `version TaCZFabricPaper`의 프로젝트 설명, `taczport status`, `taczport verify`를 확인했다. 이전 빌드와 새 빌드에서 PDC의 루트 키 하나와 필드 키 세 개가 일치했다.
- Fabric JAR의 표시명은 **TaCZ for Fabric & Paper**이며 모드 ID는 `taczport`다. 이름 변경 전후 Fabric 클래스 바이트가 일치했다. 첫 검증의 서버 요청 번호와 두 클라이언트 응답 번호를 다시 대조했고, 이름 변경 빌드에서는 Fabric 재접속 시험을 생략했다.

| 파일 | SHA-256 |
| --- | --- |
| `tacz-fabric-paper-plugin-0.1.0-dev.jar` | `b27c4a279e9cb44a0e4fe1dbcb43a62ca930c663554119e9ee7f5c96a0f2adf7` |
| `tacz-fabric-paper-client-0.1.0-dev.jar` | `aa7b8c5bb0457b48068dfa7a787e9a923f3fa63676cdbebfd51540dc8f02cf3e` |

## Glock 17 첫 장비 개발 검증

2026-12-15 · 기준 커밋 `07927ac0668ed24709168d3334b5168953c6be31`

TaCZ 1.2.0 hotfix의 Glock 17 게임 데이터와 장착·조준·발사 처리, 탄창 장전 스크립트를 대조했다. 게임 기준의 단발, 탄창과 약실의 분리, 빈 상태와 약실에 탄이 남은 상태의 장전 시점을 구현했다. [기준 장비 정의](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/data/guns/glock_17_data.json) · [기준 장전 스크립트](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/scripts/xmag_reload_logic.lua)

| 시험 | 결과 |
| --- | --- |
| 공용 모듈 | 단발 및 마지막 약실 탄, 빈 상태·전술 장전, 중복 순번, 공급 전후 취소, 패킷 길이 및 기존 HELLO/WELCOME을 포함한 JUnit 6개 통과 |
| Paper 26.4 #67, Java 25.0.5.1+2, Fabric 26.4 클라이언트 두 대 | 실제 동시 접속과 HELLO/WELCOME, 지급·장착, 본인 HUD와 별도 관전자 사격·장전 수신 확인 |
| 서버 판정 | 같은 순번의 발사를 두 번 전달했을 때 `16+1 → 15+1`로 한 발 차감. 별도 적중에서는 시험 대상의 체력 `10 → 6` |
| 장전 정산 | 공급 전 취소와 슬롯 이동 전의 사격 요청 재전달에서 `15+1 / 예비 34` 유지. 장전 완료 뒤 `17+1 / 예비 32` |
| 이동과 재접속 | 서버가 플레이어를 이동시킨 동안 사격 시 수평으로 약 0.90블록 이동. 관전자 영상에서 이동·섬광을 확인. 재접속 및 추가 서버 재시작 후 같은 아이템 ID와 `17+1 / 예비 30` 복원 |
| Paper 1.21.4 #232, Java 21.0.9+10 | 같은 Paper JAR로 기존 PDC 검증과 Glock 17 아이템 검증 통과. 시험 상자에 저장한 아이템을 서버 재시작 뒤 같은 ID·탄창 7·약실 1로 복원 |

### 구현과 검증 범위

- Paper는 서버 세션·장착 세대·요청 순번을 확인한다. 장전 공급 시점에만 인벤토리의 예비탄을 차감하고 완성된 탄창·약실·아이템 ID를 ItemStack PDC 스키마 1에 저장한다. 기존 HELLO/WELCOME, PDC 확인 명령과 이슈 안내는 기존 경로를 유지한다.
- Fabric에는 공격, 사용 키를 누르는 동안의 조준, R 장전·취소가 연결되어 있다. Fabric 26.4의 조작 도구 빌드가 없어 이번 실게임에는 격리 서버의 콘솔 시험 플러그인이 Paper Messenger 수신기로 요청을 전달했다. 두 클라이언트의 수신·카메라·HUD·표시를 실제 게임으로 확인했다. 물리 키 입력부터의 전체 왕복은 미검증이다.
- 청록색 표식은 새로 만든 개발용 임시 모델이다. 원작 모델·텍스처·음원은 제품 JAR에 포함되지 않는다. 원작 모델·건팩 로더, 정밀한 가늠쇠 정렬과 손·장전 모션, Fabric 내장 서버 경로는 구현되지 않았다. OpenGL 대조와 Velocity 서버 이동은 미검증이다.
- Paper 1.21.4 검증은 동일 플러그인의 Java 21 로드와 월드 저장 복원을 대상으로 한다. 해당 버전의 Fabric 클라이언트 연결 시험은 하지 않았다. 제품 JAR에 콘솔 시험 플러그인은 포함되지 않는다.

### 검증 산출물

| 파일 | SHA-256 |
| --- | --- |
| `paper/build/libs/tacz-fabric-paper-plugin-0.1.0-dev.jar` | `5d4c1a1311bf36d7f650afd980dd93a16da86a55909f16a2e4d4d9f4c7b9d4e0` |
| `fabric/build/libs/tacz-fabric-paper-client-0.1.0-dev.jar` | `a54d3074233f7ede18f69d3443f2b80855e3095ebc4bd1550b3863fddf92798c` |

동일 Paper 해시를 두 설치에서 확인했다. 최종 Fabric 빌드로 두 클라이언트를 다시 연결해 HUD와 별도 관전자 영상을 확인했다. 이 시험은 공개 설치용 릴리스와 별도로 진행했다.

## 외부 Glock 17 건팩 프로토타입

2026-12-15 · 기준 커밋 `a42a7718981fd1af3bc2cf34753db22621f611a6`

Fabric은 각 클라이언트의 게임 폴더에 있는 `config/taczport/gunpack` 아래 `data/tacz`와 `assets/tacz`에서 고정 TaCZ 1.2.0 hotfix Glock 17을 읽는다. 원작 정의·형상·애니메이션·텍스처를 변경하지 않은 별도 로컬 사본으로 시험했다. 각 클라이언트는 시작할 때 자체 파일을 읽는다. [TaCZ 에셋 라이선스](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/readme.md#license)

- 원작 건팩의 관절 57개, 애니메이션 5개와 1024 × 1024 텍스처를 불러왔다. 장착 플레이어 본인과 별도 Fabric 관전자 화면에 외부 모델이 표시됐다. 필수 텍스처가 빠지면 청록색 개발용 모델이 표시된다.
- Paper 26.4 #67과 Fabric 26.4 두 대에서 서버 콘솔 시험으로 장착, 조준, 정지·이동 중 단발, 전술 장전을 확인했다. 두 번째 발을 쏠 때 0.90블록을 이동했다. 개발용 표시로 재접속해도 같은 아이템 ID와 탄창 17발·약실 1발·예비탄 31발이 유지됐다. 같은 Java 21 Paper JAR을 Paper 1.21.4 #232에서 실행해 PDC를 확인했다.
- 원작 Forge와 Fabric의 기본 FOV는 70이었다. 원작 영상에서 장착과 이동을 확인했다. 같은 조건에서 원작의 조준·사격·장전과 별도 관전자 화면은 미검증이다. Fabric 26.4용 공식 입력 도구가 없어 실제 공격·사용·R 입력은 미검증이다. 관전자는 마인크래프트의 양손 자세를 사용하며 두 장전 상태를 전술 장전으로 표시한다. 건팩 스크립트·음원·다른 총기 및 다른 렌더 백엔드는 검증 범위 밖이다.
- 개발 JAR에 원작 에셋 파일은 들어 있지 않다. Paper JAR은 `api-version: 1.21.4`와 SHA-256 `5d4c1a1311bf36d7f650afd980dd93a16da86a55909f16a2e4d4d9f4c7b9d4e0`을 유지한다. 시험한 Fabric JAR SHA-256은 `24975b0731d3803c7bca4cdf2dc4f7c779a458b6e1a9cd75c358891bfe70d54d`이다.

## Glock 17의 실제 1인칭 팔과 가늠쇠

2026-12-15 · 기준 커밋 `05db380a00fa365ddcc5f79cb8f366125422530f`

- Fabric 26.4에서 팩의 손 관절로 실제 플레이어 양팔과 각 소매 설정을 적용한다. 팩이 움직인 손 끝점을 유지하면서 기본 팔 메시의 비례를 보존했다. 기본 FOV 70에서 기본 모델, FOV 90에서 슬림 모델의 오른손·왼손 주 손을 각각 확인했다.
- 같은 조준 진행도가 장비 위치, 손 모델 FOV `60° → 45°`, 월드 확대에 반영된다. 두 기본 FOV에서 가늠점이 조준선과 수평으로 맞고 중심점 아래에 간격이 남는 것을 확인했다. 고정 Forge 원작은 동일 구도의 비조준 화면과 소스 동작으로 대조했다. 원작의 실제 조준 진입은 확인하지 못했다.
- Paper 26.4 #67과 Fabric 두 대에서 콘솔로 장착·조준 진입/해제·단발·전술 장전을 시험했다. 양쪽 장전 후 탄창 17발·약실 1발·예비탄 32발이었다. 별도 관전자에게 장비가 표시됐고 필수 텍스처 누락 시 개발용 모델로 복귀했다. 공식 Fabric 26.4 입력 도구가 없어 실제 공격·사용·R 입력은 미검증이다.
- Fabric JAR SHA-256은 `a3d5be74a71515b772140c499fac4cea2fa18c265f58d2db6f6d4e40591f11c0`다. Paper 26.4 #67과 1.21.4 #232에서 같은 Java 21 JAR로 공용 및 Glock PDC 왕복에 성공했다. 비교판 배포 JAR과 공개 소스의 팔·시점·FOV 흐름을 참고했으며, 구현은 Minecraft API와 클라이언트 자체 팩 경로를 사용한다. [고정 TaCZ 소스](https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a) · [Refabricated 비교판](https://modrinth.com/mod/tacz-refabricated-unofficial-port/version/aPiOQiFX)

## Glock 17 보행과 단발 사격

2026-12-15 · 기준 커밋 `3a8ceede89dcc851fb264d26e99fc2ec0806e817`

- 1인칭 손 패스의 기본 보행 위상은 이어지고 반동 중에는 보행 흔들림 폭이 작아진다. 서버가 승인한 발사가 건팩의 `shoot` 클립을 재생하고, 총과 실제 양팔에 짧은 공통 반동을 더한다. 월드 카메라, 팔 비례와 기존 조준 FOV를 유지했다. 고정 원작, 비교판 배포 JAR 디컴파일 및 두 공개 소스의 이동·사격 레이어를 참고했다. [고정 TaCZ 소스](https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a) · [Modrinth 비교판](https://modrinth.com/mod/tacz-refabricated-unofficial-port/version/aPiOQiFX) · [Sh1roCu 1.21.1](https://github.com/Sh1roCu/TACZ-Refabricated/tree/4b8dc175fe152fd552f587e2fe5c3e45d7bebb4d) · [q144 26.4](https://github.com/q14433686-arch/TaCZ_Refabricated_Unofficial/tree/89d243ea8774e2bac92713cf3e5f3c703cd98f4b)
- Paper 26.4 #67과 Fabric 26.4 두 대에서 양쪽 주 손·비조준/ADS의 정지 단발, 걷기만, 보행 단발을 변경 전후로 시험했다. 두 보행 조건의 콘솔 설정은 틱당 0.14블록이며 틱별 서버 실측에는 편차가 있었다. 최종 왼손 ADS에서 두 보행 조건은 10틱까지 1.400블록, 24틱까지 3.361블록으로 같았다. 양쪽에서 승인된 단발 4회로 탄창 `16 → 12`, 약실 1발을 확인했다. 별도 관전자에게 기존 사격 이벤트와 총기·섬광이 표시됐다.
- 텍스처 누락에서는 기존 개발용 모델로 표시됐다. Paper 26.4 #67과 Paper 1.21.4 #232에서 같은 Java 21 JAR로 두 PDC 확인 명령을 통과했다. 공식 Fabric 26.4 입력 도구가 없어 시험 콘솔로 확인했다. 실제 버튼 입력과 기준판의 대응 실게임 발사는 미검증이다.
- 시험한 Fabric JAR SHA-256은 `6eadd977e01b9abc7537c80613dce919e4d9723f50e91cdf844b21cb8e05bf9d`, Paper JAR SHA-256은 `5d4c1a1311bf36d7f650afd980dd93a16da86a55909f16a2e4d4d9f4c7b9d4e0`이다.

## Glock 17 관전자 파지와 조준

2026-12-15 · 기준 커밋 `e113c5da486ec233d3c6e42d831fe53f86ae2ca7`

- Fabric 26.4 두 대와 Paper 26.4 #67에서 기본·슬림 모델과 양쪽 주 손의 파지와 조준을 확인했다. 기본 오른손·슬림 왼손의 조준 진입·해제, 비조준/조준 보행 단발, 장전, 막대기 교체도 확인했다. 권총과 실제 양팔이 같은 기준으로 움직이고, 측면 조준에서 슬라이드 윤곽이 보였다.
- 건팩 폴더 부재와 필수 텍스처 누락에서 개발용 모델과 바닐라 팔을 확인했다. 빈 장전과 잔탄 장전 모두 관전자에게 시작과 공급 이벤트가 도착했다. 관전자 모션은 두 장전 유형에 전술 장전 클립을 사용한다.
- 공용 테스트 6개가 통과했다. 동일한 Java 21 플러그인으로 Paper 26.4 #67과 1.21.4 #232에서 PDC 및 Glock 상태 왕복을 확인했다. 시험 콘솔로 요청을 전달했으며 실제 클릭·키 입력과 원작 및 비교판의 대응 실게임은 미검증이다.
- 시험한 Fabric JAR SHA-256은 `b5957767669a11332a83c33a4ae802d15ce76027df9118979549ff64a8c5a228`, Paper JAR SHA-256은 `5d4c1a1311bf36d7f650afd980dd93a16da86a55909f16a2e4d4d9f4c7b9d4e0`이다.

## Glock 17 관전자 빈 장전과 잔탄 장전

2026-12-15 · 기준 커밋 `0ec43c42f18c4639a09da8cade80d60ac3490650`

- Paper 26.4 #67과 Fabric 26.4 두 대에서 같은 구도의 양 시점 영상을 확인했다. 신형끼리는 관전자가 빈 장전과 잔탄 장전 클립을 구분한다. 관전자 메시지의 탄창·약실·예비탄 필드는 계속 가려진다.
- 구형 Paper와 신형 Fabric, 신형 Paper와 구형 Fabric에서 장전 시작과 완료가 전달됐으며 관전자는 기존 잔탄 장전 클립을 사용했다. 급탄 전·후 취소, 슬롯 전환, 1인칭 보행 단발·관전자 조준, 텍스처 누락 폴백을 확인했다.
- 공용 테스트 7개와 동일 Java 21 JAR의 Paper 26.4 #67·1.21.4 #232 PDC 왕복을 통과했다. 시험 콘솔로 요청했으며 실제 키 입력과 원작·비교판의 대응 실게임은 미검증이다.
- 시험한 Fabric JAR SHA-256은 `f48baac0fb9b1d706345991ba13a2eb79ce2ea9264e794fc58bdccbc768a2a00`, Paper JAR SHA-256은 `a2d48983cc86721520f62220c5cae2afff3c46c4ed9a7724d58b749aa6bf8f0b`이다.

## Glock 17 건팩 총성과 장전음

2026-12-15 · 기준 커밋 `84446e62a672832031e7be1ac940f2c7c760324c`

- Paper 26.4 #67과 Fabric 26.4 두 대에서 사수와 관전자의 Windows 프로세스별 게임 출력을 녹음했다. 본인과 관전자에게 정지·보행 단발마다 각각 한 번 총성이 재생됐고, 빈 장전과 잔탄 장전은 각각 네 큐가 재생됐다. 급탄 전 취소와 슬롯 교체에서 남은 큐가 중단됐다.
- 팩 미설치·음원 누락과 구버전 혼용 양방향에서 기본 사격음을 확인했다. 신형 Paper는 기본 장전 시작음을 재생한다. 구형 Paper에서는 장전이 무음이다. 제품 JAR 두 개에서 원본 음원 항목은 없었다.
- 공용 테스트 8개와 동일 Java 21 JAR의 Paper 26.4 #67·1.21.4 #232 PDC 왕복을 통과했다. 실제 클릭·키, 원작·비교판의 대응 실게임 및 편집 영상의 절대 입출력 지연은 미검증이다.
- 시험한 Fabric JAR SHA-256은 `e4223c7bb780f3a7750a6b01265a67526d692dac110e139d44defdc9cf4c0e13`, Paper JAR SHA-256은 `67832f8efac491b6eeda1b1ba4e70b74a657621c279593ee757f5f5d90c3d345`이다.

## Velocity에서 Glock 17 서버 이동과 재접속

2026-12-15 · 기준 커밋 `8460a778c626b89eff76ab0adafa513bb0c192b8`

- Velocity 4.4.0 #1, Paper 26.4 #67 두 대, Fabric 26.4에서 기본 이동, 단발 직후 이동, 급탄 전후 이동, 급탄 전후 재접속을 확인했다. 총 ID와 퇴장 시 탄창·약실·예비탄은 복원 직후와 50틱 후에 일치했다. 중복 단발 요청은 한 번 정산됐다.
- 서버 간에는 시험용 전체 ItemStack 직렬화·복원을 사용했다. 같은 서버에 재접속할 때는 기본 인벤토리 저장을 사용했다. 외부 인벤토리 플러그인과 실제 키 입력은 미검증이다.
- Fabric PLAY 리스너가 사라진 첫 틱에 이전 조준·렌더·장전음 추적 상태가 정리됐음을 클라이언트 로그로 확인했다. 실제 소리 출력은 미측정이다. 단독 Paper 26.4와 Java 21 Paper 1.21.4 #232의 PDC 왕복 및 공용 테스트 8개를 통과했다.
- 시험한 Fabric JAR SHA-256은 `fa9bc37db733ffb5675946c77e0d6c93fe67b77adb18c3e469489bab5b99144f`, Paper JAR SHA-256은 `67832f8efac491b6eeda1b1ba4e70b74a657621c279593ee757f5f5d90c3d345`이다.

## Fabric 26.4 싱글플레이 Glock 17

2026-12-15 · 기준 커밋 `84511079ce0b25b9282b24ef4fe467cc315c3446`

- Fabric 26.4 내장 서버에서 월드 소유자 지급, 장착, 단발과 중복 요청, 급탄 전 취소, 빈·잔탄 장전을 확인했다. 월드를 다시 연 뒤 같은 총 ID, 탄창 16발, 약실 1발, 예비탄 15발이 유지됐고 저장 파일에서도 같은 값이 확인됐다.
- 장전 도중 싱글을 나와 Paper에 접속하면 이전 세션과 일시적인 게임 상태가 초기화됐다. Paper 26.4와 1.21.4의 동일 Java 21 JAR PDC 왕복, 단독 Paper 단발, Velocity의 단발·급탄 직후 이동, 공용 테스트 8개를 확인했다.
- 시험 모드가 실제 클라이언트의 PLAY 채널로 요청을 전송했다. 실제 클릭·키 입력, 화면 대조 및 소리 출력은 미검증이다. 현재 싱글플레이 경로는 내장 서버의 월드 소유자에게 적용된다.
- 시험한 Fabric JAR SHA-256은 `3c5eca98f998862f5f6bf777e2fbdf4f9eadb043ebc40fec0a6261d778fc63aa`, Paper JAR SHA-256은 `67832f8efac491b6eeda1b1ba4e70b74a657621c279593ee757f5f5d90c3d345`이다.

## Desert Eagle과 기존 Glock 17 동시 검증

2026-12-15 · 기준 커밋 `d0a0f017cc7045ef10a4e4c22f1884252f645303`

- Fabric 26.4 싱글과 Paper 26.4에서 Desert Eagle(기본 탄창 7발, .50 AE)과 기존 Glock 17(9mm)을 번갈아 사용했다. 장착·단발·잔탄 장전 시 해당 탄종만 차감됐고, 월드 재개방과 Paper 재접속에서 두 총 ID와 탄수가 유지됐다.
- 공식 팩을 읽은 1인칭에서 Desert Eagle의 모델·단발·잔탄 장전이 표시됐고, 팩 누락 때는 개발용 모델로 검증했다. 구형 Fabric에서는 Desert Eagle을 비활성화하며 혼용 양방향에서 기존 Glock 단발을 확인했다.
- 공용 테스트 10개와 같은 Java 21 플러그인의 Paper 26.4 #67·1.21.4 #232 PDC 왕복을 통과했다. 시험 요청을 주입했으며 실제 키 입력, Desert Eagle 빈 장전 실게임·별도 관전자, 실제 소리 출력과 원작의 대응 실게임은 미검증이다.
- 시험한 Fabric JAR SHA-256은 `791d88575d092f03ef2f0678cc1f2609a39354a19c16b080c40b7cbe4602aea3`, Paper JAR SHA-256은 `3c27a95e4cd779fea28e420f3f6bd3b5135986042b801a71f778208c7c9ab776`이다.

## Desert Eagle 빈 장전과 급탄 후 취소

2026-12-15 · 기준 커밋 `c72a6db6f862e19eb41d1e85c82e19d9f71697ca`

- Paper 26.4와 두 Fabric 클라이언트에서 사수와 관전자의 빈 장전·잔탄 장전 영상을 확인했다. 두 프로세스의 녹음에서 각각의 첫 큐를 공식 음원 파형과 대조했다. 두 권총을 교대해 조준 보행 단발도 확인했다.
- 급탄 직후 취소할 때 두 화면의 장전 모션이 정지 자세로 복귀했다. 이미 정산된 탄약은 유지됐다. 음원 누락 관전자도 취소 모션을 표시했고, 팩 또는 음원 누락과 구형 관전자는 서버 기본음을 사용했다.
- Fabric 싱글에서 빈 장전 뒤 월드를 다시 열었을 때 같은 Desert Eagle ID와 탄창 6발·약실 1발·예비 5발, 기존 Glock이 유지됐다. 공용 테스트 10개와 동일 Paper JAR의 26.4 및 1.21.4 두 권총 PDC 왕복을 통과했다. 실제 키 입력과 주관적 청감은 미검증이다.
- 시험한 Fabric JAR SHA-256은 `cc0e9e32c325f950cb3a944dccb053a4f834759285ce4cf9bab7d0740bfe8e2c`, Paper JAR SHA-256은 `3c27a95e4cd779fea28e420f3f6bd3b5135986042b801a71f778208c7c9ab776`이다.

## Glock 17 음원 누락 상태의 급탄 후 취소

2026-12-15 · 기준 커밋 `0adffe15cf1347f8b5362f38aed2174503868687`

- Glock 모델은 있고 장전 음원만 빠진 Paper 26.4와 Fabric 26.4 두 대에서 사수·관전자 모두 급탄 직후 취소 때 대기 자세로 복귀했다. 같은 총 ID와 탄창 16발·약실 1발·예비탄 17발은 유지됐다. 정상 빈 장전은 끝까지 재생했고, 급탄 전 취소는 탄약을 차감하지 않았다.
- 구형 Fabric·신형 Paper와 신형 Fabric·구형 Paper 모두 접속 및 정산을 확인했다. 이전 버전이 있는 취소 경로에는 기존 장전 모션을 유지한다. 싱글 재개 시 사수의 총 ID와 탄창 12발·약실 1발·예비탄 0발을 확인했다.
- 동일 Java 21 JAR의 Paper 26.4와 1.21.4 두 권총 PDC 왕복 및 공용 테스트 11개가 통과했다. 실제 게임 화면과 게임 프로세스의 디지털 출력을 기록했다. 요청은 시험 콘솔 또는 시험 패킷으로 보냈으며 실제 키 입력·주관적 청감은 미검증이다.
- 시험한 Fabric JAR SHA-256은 `35bd77086504ee50b3c3f71c4ec6c6adbdc08d94bf1b692369f5b67fece04d31`, Paper JAR SHA-256은 `5580824ce8acc23675063a44552c51c516e095bfa4ae060507a78b137b4b1937`이다.

## M4A1 첫 장비 검증

2026-12-15 · 기준 커밋 `950f745800b296e9710596389f0d82502d8f8994`

- 공식 로컬 건팩의 M4A1으로 Paper 26.4와 Fabric 싱글에서 지급·장착·조준·단발·잔탄 장전을 확인했다. Paper에서는 빈 장전과 별도 관전자도 확인했다. Vulkan과 OpenGL에서 표시됐으며 OpenGL에서 조준 보행 단발을 시험했다.
- 기본 탄창 30발과 별도 예비탄을 사용했다. Paper 재접속과 Fabric 월드 재개에서 Glock 17, Desert Eagle, M4A1의 ID와 탄약이 유지됐다. 구형 Fabric에서는 두 권총을 계속 사용했고, M4A1 텍스처가 빠진 환경은 개발용 모델·기본음을 사용했다.
- 공용 테스트 13개와 동일 Java 21 Paper JAR의 26.4 및 1.21.4 세 장비 PDC 왕복을 통과했다. 시험 콘솔과 패킷으로 동작을 요청했으며 실제 키 입력·주관적 청감과 1인칭 주손 접점은 미검증이다. 연사와 모드 전환은 이번 범위에 포함되지 않는다.
- 시험한 Fabric JAR SHA-256은 `a8d97bfe8d120e731a3135936fe601621b5365c6bec7fa20452ad1d37ec90e48`, Paper JAR SHA-256은 `f532334afdfe3a65508d9b1ef5520a75e2392a6b39dbeedbf2683e8f6d37e28d`이다.

## M4A1 관전자 총구 섬광과 팔 파지

2026-12-15 · 기준 커밋 `5caad2ca3af8d7c91aa254d6be38d4f3fa33990f`

- 별도 관전자 화면에서 정지 비조준·조준과 보행 조준 단발을 비교했다. 기준 비조준 대표 프레임은 불꽃과 총구가 약 130px 떨어졌고, 수정판은 건팩의 총구 관절에서 섬광이 나타났다. 같은 발을 본 구형 Fabric과 건팩이 없는 Fabric은 기존 불꽃을 한 번 받았다.
- 기본·슬림 체형과 좌우 주손 조합에서 실제 팔·소매를 유지했다. 주손의 가려진 면은 실제 팔 메시와 같은 행렬로 기준점을 대조했다. 이 측정은 접촉면 전체를 판정하지 않는다. 보행 시험의 발사 시 이동량은 기준 약 1.20블록, 수정 약 0.99블록이었다.
- Fabric 싱글의 승인 단발, 장전, 월드 재개와 동일 Java 21 Paper JAR의 26.4 및 1.21.4 PDC 왕복, 공용 테스트 13개가 통과했다. 시험 요청을 주입했으며 실제 키 입력은 미검증이다. 사수·관전자 게임 출력은 디지털로 따로 녹음했다.
- 시험한 Fabric JAR SHA-256은 `9eec5680addca4cb7f017542632540b0430785f6cb817e5abedf2cea254711c0`, Paper JAR SHA-256은 `5cbd6156b9e0463259f8cfa5b759780c681d7e5eeec51ef8bdeec14952261004`이다.

## M4A1 단발·연사 모드와 저장

2026-12-15 · 기준 커밋 `9676a8411ad18287576fa07e8e408449e11ca9cc`

- Paper 26.4와 Fabric 26.4 싱글에서 모드 전환, 중복 단발·연사 요청, 장전이나 슬롯 이동 시 중단을 시험했다. 기존 저장품은 단발로 열렸고 새 지급품은 연사로 시작했다. 재접속과 월드 재개에서 모드·총 ID·탄약이 유지됐다.
- Paper의 24발 연사에서 사수·관전자의 발사 표시와 소리 재생 시작을 각각 24회 확인했다. 두 게임 프로세스의 디지털 출력도 녹음했다. 기존 두 권총 및 구형 Fabric의 M4A1 단발을 확인했다.
- 공용 테스트 16개와 동일 Java 21 Paper JAR의 26.4·1.21.4 PDC 왕복을 통과했다. 콘솔과 시험 패킷을 사용했으며 실제 G 키·공격 버튼 홀드, Velocity 인계 및 발별 청감은 미검증이다.
- 시험한 Fabric JAR SHA-256은 `5ff1ae1690492955b9d8f73f4b87e67a47a4acd7f8690aa7c9e62bfea71eeb2d`, Paper JAR SHA-256은 `13213b8455d95fd3026ebef94c19680d76546be2a4b9334a512a8c9859a10559`이다.

## M4A1 EXP3 홀로그래픽 조준경

2026-12-15 · 기준 커밋 `149cdbb32c20e073e736114d3ea880b458ba08a0`

- Paper 26.4와 Fabric 26.4 두 대에서 EXP3 장착·해제, 사수의 1.5배 조준과 붉은 가늠점, 관전자 모델을 확인했다. Paper 재시작 뒤 같은 총 ID, 탄창 4발·약실 1발, 연사 모드와 EXP3가 복원됐다.
- Fabric 싱글에서 장착 상태와 해제 상태가 각각 월드를 다시 열었을 때 유지됐다. 구형 Fabric과 조준경 리소스 누락은 기존 기계식 조준기로, 전체 팩 누락은 개발용 모델로 표시됐다. 두 권총의 저장과 탄약은 유지됐다.
- 공용 테스트 17개와 동일 Java 21 Paper JAR의 26.4·1.21.4 조준경 장착·해제 직렬화 왕복을 통과했다. 시험 콘솔·시험 패킷을 사용했으며 실제 키·마우스, 원작 실게임, Velocity 이전은 미검증이다.
- 시험한 Fabric JAR SHA-256은 `c741dcc3e5ef2b0eb4d1d9a9a4bb8092a9de315d31bc6cfc9a686ecd425f38d5`, Paper JAR SHA-256은 `b17b5326f5d60d1c6683ec24dd46d857a2bd7a340c60a4fff01dc65c4886be85`이다.

## EXP3 개조 화면과 인벤토리 반환

2026-12-15 · 기준 커밋 `c6d4db455bb793bc79e48ce9ccf82998ef15674d`

- Paper 26.4와 Fabric 싱글의 같은 개조 화면에서 소지품의 EXP3를 장착하고, 총에서 해제해 원본 아이템을 반환했다. Paper의 검증 아이템은 장착 전후와 반환 뒤 직렬화 해시가 일치했다. 가득 찬 인벤토리에는 해제를 적용하지 않았다.
- 중복 요청, 화면을 닫은 이전 요청, 다른 총이나 슬롯으로 바꾼 뒤의 요청 및 재접속 뒤 이전 요청을 시험했다. Paper 재시작과 싱글 월드 재개에서 저장된 EXP3와 탄약·발사 모드를 확인했다.
- 구형 Fabric·무팩 환경의 사격과 저장, 동일 Java 21 Paper JAR의 26.4·1.21.4 PDC와 전체 EXP3 직렬화 왕복, 공용 테스트 19개를 통과했다. 시험 모드가 슬롯 위젯과 패킷을 사용했으며 실제 Z 키와 마우스는 미검증이다.
- 시험한 Fabric JAR SHA-256은 `df455218760e0e997303ce3c858c2b9b1d4a57b351d48473e2de7ced25e2d898`, Paper JAR SHA-256은 `7bfd55474e2588f3b706b6bb1f2b567521bc4116d936a7e246bf5b423d0c76d7`이다.
