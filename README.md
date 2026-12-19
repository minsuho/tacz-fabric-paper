# TaCZ for Fabric & Paper

[한국어](README.md) | [English](README.en.md)

> 이 프로젝트는 TaCZ 비공식 포팅입니다. 여유 시간에 AI의 도움을 받아 혼자 개발하는 취미 프로젝트입니다. 업데이트나 이슈 답변이 늦을 수 있고, 일부 제보는 확인하지 못할 수도 있습니다. 테스트 범위가 제한적이므로 오류나 호환성 문제가 있을 수 있습니다. 이 포팅판에서 발견한 문제는 이 저장소의 Issues에만 제보해 주세요. [이슈 제보](https://github.com/minsuho/tacz-fabric-paper/issues)

현재 개발 빌드에서는 접속 시 서버 기능 확인, Paper 아이템 저장, Glock 17의 초기 동작을 검증했습니다. Fabric은 별도로 설치한 TaCZ 1.2.0 hotfix 건팩에서 Glock 17 모델을 불러올 수 있습니다. 사격과 장전의 서버 처리는 콘솔을 통해 시험했으며, 실제 마우스·키 입력부터 시작하는 검증은 남아 있습니다. [검증 기록](docs/VERIFICATION.ko.md)

[기능 대조표](docs/FEATURE-COVERAGE.ko.md) · [기본팩 제작대 대조표](docs/DEFAULT-PACK-COVERAGE.ko.md) · [부착물 대조표](docs/ATTACHMENT-COVERAGE.ko.md) · [변경 내역](https://github.com/minsuho/tacz-fabric-paper/commits/main/)

| 모듈 | 확인 대상 |
| --- | --- |
| Fabric 클라이언트 | Minecraft 26.4, Java 25, Fabric Loader 0.20.1, Fabric API 0.169.3+26.4 |
| Paper 플러그인 | Paper 26.4와 Paper 1.21.4, Java 21 바이트코드 |

<a name="build-and-installation"></a>

## 빌드와 설치

Java 25를 사용합니다. Windows에서는 `gradlew.bat build`, Unix 계열에서는 `sh ./gradlew build`로 빌드합니다. [공개 저장소](https://github.com/minsuho/tacz-fabric-paper)

- Fabric 클라이언트의 `mods/`에 `fabric/build/libs/tacz-fabric-paper-client-<버전>.jar`와 위 표의 Fabric API를 넣습니다. 모드 표시명은 **TaCZ for Fabric & Paper**입니다.
- Paper 서버의 `plugins/`에 `paper/build/libs/tacz-fabric-paper-plugin-<버전>.jar`를 넣습니다. Paper의 플러그인 이름은 `TaCZFabricPaper`입니다. 초기 검증 빌드에서 바꿀 때는 해당 인스턴스의 이전 포팅 JAR을 새 JAR로 교체합니다.

Paper에서는 `/taczport status`로 프로토콜과 서버를, `/taczport verify`로 아이템을 직렬화한 뒤 PDC의 값이 복원되는지 확인할 수 있습니다. 두 명령은 콘솔 또는 운영자 권한으로 실행합니다. Fabric의 응답 결과는 클라이언트 로그에 남습니다.

Fabric 싱글플레이에서는 월드 소유자가 빈 인벤토리 슬롯을 두 개 확보한 뒤 `/taczport give`로 Glock 17과 예비탄을 받을 수 있습니다. 주 손에 장착하고 `/taczport glock-status`를 실행하면 총 ID와 탄약을 확인할 수 있습니다. 장비는 마인크래프트 월드와 함께 저장됩니다.

Desert Eagle은 기본팩의 `tacz:deagle`이며 기본 탄창은 7발이고 .50 AE 예비탄을 따로 사용합니다. 싱글플레이에서는 `/taczport give-deagle`, Paper 운영자는 `/taczport give-deagle <플레이어>`로 지급합니다. Paper에서 Desert Eagle을 쓰려면 서버와 Fabric 클라이언트를 모두 업데이트해야 합니다.

M4A1은 기본팩의 `tacz:m4a1`이며 기본 탄창은 30발이고 `tacz:556x45` 예비탄을 따로 사용합니다. 싱글플레이에서는 `/taczport give-m4a1`, Paper 운영자는 `/taczport give-m4a1 <플레이어>`로 지급합니다. 이번 버전의 Fabric 클라이언트와 서버에서 기본 키 `G`로 단발·연사를 전환합니다. 새로 지급된 M4A1은 연사로 시작하며, 이전에 저장한 M4A1은 단발로 열립니다. 선택한 모드는 총기 아이템과 함께 저장됩니다.

주 손에 M4A1을 들고 최신 Fabric에서 `Z`를 누르거나 `/taczrefit`을 입력합니다. 인벤토리의 EXP3를 클릭해 장착하고, 가운데 칸을 클릭하면 같은 부착물을 빈 인벤토리 칸으로 돌려받습니다. 시험용 EXP3는 Paper 운영자가 `/taczport give-exp3 <플레이어>`로 지급하며 싱글플레이에서는 플레이어 이름을 생략합니다. EXP3 홀로그래픽(`tacz:sight_exp3`)은 총기 아이템에 저장됩니다. 조준경 리소스를 설치한 Fabric에서는 조준경 모델과 1.5배 조준 시야가 표시되고, 리소스가 없으면 기존 기계식 조준기를 사용합니다.

바닐라 작업대에서 `GCG / G G / IBI` 모양으로 부착물 제작대를 만듭니다. `G`는 유리, `C`는 레드스톤 횃불, `I`는 철 주괴, `B`는 상자입니다. 제작대를 설치하고 사용하면 인벤토리의 철 주괴 14개, 금 주괴 5개, 레드스톤 8개, 유리 블록 4개로 EXP3 한 개를 만들 수 있습니다. 일반·색유리·차광 유리 블록을 쓸 수 있습니다. 완성한 EXP3는 M4A1 개조 화면에 바로 장착할 수 있습니다.

<a name="optional-gun-pack"></a>

## 건팩 선택 설치

사용할 권한이 있는 TaCZ 1.2.0 hotfix 기본 건팩의 원본 사본을 각 Fabric 인스턴스의 `config/taczport/gunpack`에 둡니다. 기존 다섯 총기는 이 경로를 계속 사용합니다. 각 인스턴스에 건팩이 있어야 원작 모델이 표시됩니다. 기존 총기 모델이 없으면 개발용 표시를, 음원 경로를 읽을 수 없으면 서버 기본음을 사용합니다. [TaCZ 기준 릴리스](https://github.com/MCModderAnchor/TACZ/releases/tag/1.2.0-hotfix-forge-mc1.20.1)

새로 제작하는 팩 총기와 탄약은 최상위에 `data/`와 `assets/`가 있는 ZIP을 각 Fabric 클라이언트의 `config/taczport/gunpack-zips/`에 둡니다. 이 별도 폴더는 로컬 TaCZ 1.2.0 hotfix JAR도 읽습니다. 폴더와 압축 파일을 합쳐 전체 아이템 ID마다 색인 항목을 하나만 두세요.

Fabric은 총기·탄약 색인의 `display` 참조와 표시 정의의 `slot` PNG로 제작대 미리보기와 인벤토리 아이콘을 표시합니다. 총기는 `model`, `texture`, 선택 사항인 `animation`도 읽습니다. 아이콘이 없으면 기본 인벤토리 아이콘을 사용하고, 손 모델이 없으면 석궁 표시를 사용합니다. 손에 든 아이템이 동기화되고 3인칭 파지 관절이 있는 모델은 다른 플레이어에게 기본 자세로 보입니다.

<a name="optional-server-side-pack-recipes"></a>

## 서버 제작 레시피 선택 설치

Paper의 `plugins/TaCZFabricPaper/server-packs/`에 `data/`가 들어 있는 팩 폴더, 최상위에 `data/`가 있는 ZIP 또는 공식 TaCZ 1.2.0 hotfix JAR을 둡니다. Fabric 싱글플레이에서는 `saves/<월드>/taczport/server-packs/`를 사용합니다. 서버를 시작하거나 싱글 월드를 열면 읽습니다. 모델·텍스처·음원은 위의 클라이언트 경로에서 읽습니다.

TaCZ 총기·탄약 색인과 제작대 레시피를 읽습니다. 새 Fabric 클라이언트에서는 기존 총기·탄약 제작대에 지원되는 팩 품목도 표시합니다. 결과 칸을 우클릭해 품목을 바꾸고 좌클릭해 제작하면 일반 인벤토리에 들어옵니다. 새 장비는 현재 폐쇄 노리쇠·단발과 낱탄을 지원하고, 준비된 로컬 손 모델과 서버 기본 효과를 사용합니다. 지원 품목마다 레시피를 한 개만 두고 기존 제작대가 처리하는 재료를 사용하세요.

기존 품목은 팩 정의가 없거나 잘못됐거나 충돌하면 기본 레시피를 사용합니다. 새 품목은 서버나 월드에 호환 정의가 없을 때도 전체 팩 ID와 저장값을 보존합니다. 다시 사용하려면 호환 정의가 필요합니다. 거부된 입력은 서버 로그에 남습니다. 철 함의 신규 탄종 보관, 스크립트 동작과 팩 동기화는 후속 범위입니다.

<a name="upstream-and-licensing"></a>

## 원작과 라이선스

기준판은 MCModderAnchor와 TaCZ 기여자의 `1.2.0-hotfix-forge-mc1.20.1` 커밋 `4a038593b980b901941f54c397afc7854f8b017a`입니다. [TaCZ 기준 릴리스](https://github.com/MCModderAnchor/TACZ/releases/tag/1.2.0-hotfix-forge-mc1.20.1)

포팅 코드에는 [GNU GPL v3.0](LICENSE)을 적용합니다. 원작 기본팩 에셋은 [CC BY-NC-ND 4.0](https://creativecommons.org/licenses/by-nc-nd/4.0/)이며 현재 빌드에 들어가지 않습니다. [TaCZ 라이선스 공지](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/readme.md#license)
