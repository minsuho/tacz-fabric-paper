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
