# TaCZ 기능 대조표

[EN](FEATURE-COVERAGE.md) / **한국어**

현재 제작대 목록과 품목별 시험은 [고정 기본팩 대조표](DEFAULT-PACK-COVERAGE.ko.md)에 있다. [현재 HUD·제작·개조 대조](#현재-hud제작대개조-화면) 뒤에 세 장비 지원 시기의 기록을 이어 붙였다.

포팅판 main `011bbc2f1c9c2dccba4e1a18345ae09cc73f8421` 기준 대조표다. 원작 기준은 공식 TaCZ `1.2.0-hotfix-forge-mc1.20.1` 로컬 JAR과 소스 `4a038593b980b901941f54c397afc7854f8b017a`다. 현재 코드와 [검증 기록](VERIFICATION.ko.md)을 기존 캡처·출력·저장값과 대조했다. [공식 원작 기준판][up-release]

원작 JAR의 SHA-256은 `6b26506e73cfbc8ad56c39d4da09b9463dfa7e23b8b13389b80354e526548f5d`다.

## 현재 HUD·제작대·개조 화면

D-232 `d80e677`을 기준으로 고정 Forge JAR와 포팅판의 화면 경로를 대조했다. 아래 세 장비 기준의 역사적 표와 검증 범위가 다르다. [현재 부착물 및 저장 검증](ATTACHMENT-COVERAGE.ko.md)

| 항목 | 고정 Forge | 현재 Paper·Fabric 포팅 |
| --- | --- | --- |
| 본인 HUD | 총기·탄약 아이콘, 사격 모드 아이콘, 현 장탄과 별도 약실을 합산한 수치, 예비탄과 발열 막대. 팩 정의에 따라 백분율·무한 탄약 표시가 있다. HUD 설정, 관전자 제외와 바닐라 화면 숨김 조건을 쓴다. | 장탄과 약실을 분리하고 예비탄, 서버가 확정한 사격 모드, 장전·조준 상태를 글자로 표시한다. 오픈 볼트는 약실 가산을 표시하지 않는다. 인벤토리 직접 급탄 장비는 인벤토리 수량과 발열을 표시한다. 장비가 해제되거나 손의 장비가 바뀌거나 관전자가 되면 본인 HUD를 숨긴다. Fabric의 바닐라 채팅 앞 레이어와 함께 F1 숨김 조건을 따른다. |
| 부착물 제작대 | 분류·페이지·팩/손에 든 장비 필터와 선택한 제작품의 미리보기를 갖춘 전용 화면이다. | 통 기반 부착물 제작대를 열어 결과 칸 우클릭으로 104종을 한 바퀴 돌고 좌클릭으로 선택한 품목을 제작한다. 재료 칸에 보유·필요 수량이 나타나고 추가 재료는 결과 설명에 표시된다. 팩 아이콘은 Fabric에서 읽는다. 전용 목록·필터·3D 미리보기는 미구현이다. |
| 개조 화면 | 전용 장비 미리보기, 슬롯별 호환 목록, 가상 기본 선택과 어댑터, 능력치 도식을 갖춘 화면이다. | 총구·손잡이·조준경·개머리판·탄창과 탄약 개조 공용 칸을 사용한다. 레이저 호환 장비는 클라이언트가 지원을 알렸을 때만 9칸 창에서 여섯 번째 부품 칸을 연다. 5칸 창에서는 레이저를 그대로 보존한다. 실물 교환·회수와 기존에 정한 가상 복귀 범위를 지원하며 범용 어댑터 선택·능력치 화면은 미구현이다. |

격리 JVM에서 두 플랫폼의 실제 제작대 표시·선택 경로를 통해 각각 104종의 결과 ID·수량·이름과 이전 토큰 거절을 확인했다. Fabric 아이콘은 104종을 각각 폴더·ZIP에서 디코딩해 결과와 미리보기의 아이콘 해석을 대조했다. LPVO 슬롯 아이콘은 원본 72×72으로 검사하며, Contender 자원이 누락됐을 때 EXP3 그림 대신 기본 아이템 표시를 쓴다. 개조 화면의 빈 조준경 안내는 실제 호환 판정과 일치한다. HUD는 다른 칸으로 이동하거나 해제 상태를 받으면 남아 있던 수치를 표시하지 않으며, 선택형 모드의 승인 대기 중에는 단발로 표시하지 않는다. 고정 모드는 장전·조준 중에도 표시한다. 내장 장비도 장착품의 용량 표식을 읽어 HK416D 3단계의 99/100 + 1처럼 표시한다.

Paper에서 5칸·9칸 선택을 권한·채널을 제어한 서버 시험으로 확인했다. 이전 Fabric 두 버전의 실제 접속·거래는 D-232의 검증 기록에 해당한다. 이번에는 창과 OS 입력을 사용하지 않았으며 비교 PNG는 CPU 도식이다. GPU 출력, 실화면 가독성 및 최신 설치본에서의 이전 클라이언트 재접속은 미검증이다.

## 한눈에 보기

| 범위 | 증거가 있는 범위 | 주요 남은 범위 |
| --- | --- | --- |
| 장비와 입력 | Paper 26.4와 Fabric 26.4 통합 서버의 Glock 17·Desert Eagle·M4A1. M4A1은 단발·연사 전환까지. | 기본 조작의 물리 입력부터 서버 승인까지, 나머지 장비와 추가 총기 조작. |
| 개조와 게임 화면 | M4A1 EXP3·개머리판 장착, 분리, 저장과 아이템 반환. 총기 3종·탄약 3종·부품 2종의 로컬 아이콘과 3D 준비 상태에 따른 기본 호버. | 다른 부착 슬롯과 효과, 원작 전체 개조 화면, 더 넓은 렌더 조합의 검증. |
| 제작과 월드 | 지원 품목의 생존 제작, 철 탄약함, 통 기반 제작대 세 종류의 로컬 월드 모델. 세 제작대의 설치·회수·이동·재시작. | 나머지 레시피와 원작 월드 블록, 표적·진열·진척도. |
| 저장과 서버 | Paper 26.4 및 Fabric 싱글 게임 동작. 같은 Paper JAR의 1.21.4 로드와 PDC·제작대 복원. 시험용 인벤토리 어댑터를 쓴 Glock 17 Velocity 이동. | 추가 서버·클라이언트 조합의 전체 게임 동작과 실제 서버 간 인벤토리 연동. |
| 팩과 외부 연동 | 고정 기본팩 일부의 로컬 모델·텍스처·선택 애니메이션·음원·아이콘 로딩. | 일반 건팩 로딩과 서버 동기화, Lua 실행, 외부 모드 호환 실측. |

**증거 읽는 법** · *실게임·시험 입력*은 실제 게임에서 콘솔 주입, 시험 모드의 PLAY 패킷 또는 게임 UI·블록 상호작용 호출을 사용한 결과다. *출력 캡처*는 실제 화면·영상·게임 프로세스 디지털 음향이 남은 경우다. *서버 검사*는 전체 클라이언트 플레이를 거치지 않은 로딩, 코덱, 상태 또는 저장 왕복이다. *코드 확인*은 구현 경로를 확인했고 해당 시나리오의 실행 증거는 남아 있지 않은 경우다. *미구현*은 기준 코드에서 원작 기능의 대응 경로를 찾지 못한 경우다. *미검증*은 적힌 조건의 증거가 없는 경우다. 각 검증 결과는 당시 단계와 명시한 환경에 해당한다. 물리 마우스·키보드 입력의 종단 검증은 남아 있다.

## 장비 목록과 입력·조작

| 기능 | `011bbc2` 구현 | 검증과 남은 범위 |
| --- | --- | --- |
| Glock 17, `tacz:glock_17` | 9mm, 기본 탄창 17, 단발, 지급 및 생존 제작. | Paper 26.4와 Fabric 싱글의 실게임·시험 입력. 장착·격발·장전, 탄창과 약실 분리, 저장 ID 복원. [Paper 첫 장비][glock] · [싱글][solo] · [생존 제작][pistolcraft] |
| Desert Eagle, `tacz:deagle` | .50 AE, 기본 탄창 7, 단발, 지급 및 생존 제작. | Paper의 실게임·시험 입력 및 본인·관전자 캡처. 싱글은 빈 장전 후 저장 복원을 확인했다. 구형 Fabric은 Glock을 계속 쓸 수 있고 새 Paper에서 Desert Eagle을 쓰려면 갱신이 필요하다. [두 권총][deagle] · [장전·음향][deaglereload] |
| M4A1, `tacz:m4a1` | 5.56×45, 기본 탄창 30, 단발·연사, 지급 및 생존 제작. 새 소총은 연사, 모드 필드가 없는 기존 아이템은 단발로 복원한다. | 두 환경의 실게임·시험 입력. 탄수와 모드를 복원했고 M4A1을 지원하는 이전 Fabric의 단발도 확인했다. [M4A1 실게임][m4] · [모드 검증][auto] |
| 장비 카탈로그 | 위 세 ID가 현행 `GunType` 항목이다. 지원 탄종은 9mm·.50 AE·5.56×45다. | 소스와 검증 기록이 일치한다. HK416D를 포함한 다른 항목은 원작 목록에 있다. [포팅 카탈로그][port-guns] · [원작 총기 색인][up-guns] · [고정팩 미구현 목록](#고정팩-미구현-목록) |
| 장비 선택과 ADS | 주손 장착, 장착 지연, 핫바 전환 시 이전 요청 무효화, 사용 버튼을 누르는 동안 조준을 요청하는 경로. | 장착·슬롯 전환·조준 진입과 해제를 실게임·시험 입력으로 확인했다. 물리 버튼에서 요청으로 이어지는 경로는 미검증이다. [Glock 첫 장비][glock] · [M4A1 실게임][m4] · [입력 코드][port-client] |
| 공격·장전·모드·개조 키 | 공격, 사용 버튼 ADS, `R` 장전·취소, `G` M4A1 모드, `Z` 개조와 `/taczrefit` 명령. | 물리 바인딩은 코드 확인이다. 후속 동작은 콘솔·PLAY 주입과 위젯 시험으로 실행했다. [Fabric 바인딩][port-client] · [모드 검증][auto] · [개조 검증][refit] |
| 단발과 반복 사격 | 승인 요청마다 서버가 최대 한 발을 처리한다. M4A1 반복 요청에 선택 모드를 사용하며 두 권총은 단발이다. | 중복과 만료 순번, 모드 변경, 장전·슬롯 경계를 실게임·시험 입력으로 확인했다. Paper에서 승인 24발에 양 시점 표시와 재생 시작이 각각 24회였다. 물리 누르기·떼기는 미검증이다. [서버 판정][glock] · [M4A1 연사][auto] |
| 장전과 취소 | 빈 장전·잔탄 장전 시간, 예비탄 검사, 급탄, 급탄 전후 취소, 본인 HUD. | 권총의 관전자 장전·취소와 음원 누락·신구 혼용을 실게임·시험 입력으로 확인했다. 급탄 뒤 취소해도 이미 옮긴 탄은 유지된다. 검증 범위는 구현된 탄창 장전과 취소다. [관전자 장전][reload] · [Desert Eagle][deaglereload] · [Glock 음원 폴백][cancel] |
| 추가 조작과 장비 계열 | 점사 모드, 수동 볼트·펌프, 오픈 볼트, 탄별 장전, 수동 탄 빼기, 검사, 근접, 엎드리기, 과열과 특수 급탄·투사체 동작은 미구현이다. | 원작 조작과 팩 정의를 확인했다. 전력 질주·웅크리기와 조준·사격이 겹치는 조합은 미검증이며 포팅판 보행 시험은 일부 조합에 해당한다. [원작 입력][up-input] · [원작 조작][up-shooter] · [팩 스크립트][up-scripts] |
| 명중과 투사체 | 양 서버에 시험용 레이 판정, 피해와 기본 탄착 효과가 있다. | Paper의 Glock 명중 시험에서 대상 체력 변화를 확인했다. 총기별 탄도·산포·낙차·관통, 헤드샷·방어구, 산탄·폭발, 표적 연동, 원작 탄피·탄착 재현은 남아 있다. [Paper 명중 검증][glock] · [Paper 코드][port-paper] · [내장 서버 코드][port-single] · [원작 투사체][up-bullet] |

## 장착·시각·개조

| 기능 | `011bbc2` 구현 | 검증과 남은 범위 |
| --- | --- | --- |
| 실제 팔과 ADS·이동 | 지원 장비 모델, 플레이어 팔·소매, 가늠쇠 정렬, 조준 전환, 보행과 반동, 개발용 모델 폴백. | Glock의 기본·슬림, 좌우 주손과 FOV 70/90 일부 조합, 보행과 정지의 출력 캡처가 있다. M4A1 주손은 앵커 정렬까지 대조했다. 손 전체의 접점은 미검증이다. 원작 영상의 장착과 보행 일부가 확인됐으며, 같은 조건의 원작 ADS·사격·장전 및 양 백엔드 전체 조합은 남아 있다. [실제 팔][arms] · [보행 사격][walk] · [M4A1 파지][flash] · [원작 렌더][up-render] |
| 사수 시점 반동 | 현재 장비의 승인 발사에서 로컬 팩 곡선으로 사수의 플레이어 회전에 차분을 적용한다. 연속 발사는 이미 움직인 회전 위에서 새 곡선을 시작한다. | 공식 70종 폴더·ZIP, 두 서버 경로의 수신 기록 및 바닐라 방향 계산을 격리 JVM에서 대조했다. 실제 접속·GPU·물리 입력은 미검증이다. [07 검증 범위](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| 부착물 시점 반동 | 승인된 장착 슬롯의 상하·좌우 가산·백분율·곱셈과 장비별 재정의를 적용한다. 저장 동봉품 및 M4A1 OEM 선택을 포함한다. | 공식 직접 798조합·실물 36종, 교환·분리, 폴더·ZIP 손상 대체와 같은 고정 난수열을 격리 JVM에서 대조했다. 표시 전용 외형, 스크립트, 밀림·기타 능력치는 별도 범위다. [05 검증 범위](PORT-CHECKLIST.ko.md#05-부착물) |
| 부착물 조준 시간 | 현재 장착품의 조준 시간을 한 번 계산한다. 일반 조준점 90%, 승인 발사의 반동 배율과 카메라 입력은 이전·현재 사수 틱 사이의 원시 진행도를 사용한다. 해제·반전·부품 변경은 현재 진행도에서 이어진다. | 실물 83종 및 공식 직접 2,110조합과 SVD 내장 PSO-1의 250ms를 격리 JVM에서 대조했다. 대표 5조건의 30·60·120fps에서 Forge의 틱 경과+1ms와 부분 틱을 직접 재생했다. 실접속은 미검증이다. [05 검증 범위](PORT-CHECKLIST.ko.md#05-부착물) |
| 조준 중 월드·모델 시야각 | 팩의 월드·모델 곡선을 각각 적용하고 프레임 시각으로 두 시야각을 평활화한다. 동일 장비의 조준 방향과 배율이 바뀌면 진행 중인 시야각에서 이어가고, 장비·시점·세션 전환 시 이전 평활 상태를 비운다. | 원작 작업자 시각을 통제한 18,666프레임을 제품 카메라 콜백과 수치 대조했다. GPU 화면과 원작 작업자의 실게임 스케줄은 미검증이다. [06 검증 범위](PORT-CHECKLIST.ko.md#06-조준경과-화면-효과) |
| 조준 중 손·총기 자세 | M4A1 기본 가늠쇠·REAP-IR과 SVD 내장 PSO-1에서 손 전용 평활화 뒤 팩의 위치 축별·회전 곡선을 적용한다. 두 조준경의 비조준 높이는 원작의 카메라축 방향을 따른다. M4A1 기본 가늠쇠의 위치 보정을 유지하면서 사격 중 별도로 더하던 손 피치를 조준 진행도에 따라 줄인다. | 원작 발사 시계를 정정한 같은 시드·시야각의 CPU 재생에서 월드 방향 고정 표적의 완전 가림은 장착 650ms 사격에서 0~33.3ms였다. 1650ms 사격의 중앙 수평 반동 시드에서는 Forge 116.7~166.7ms, Fabric 0ms였다. Fabric 전후 비교의 84조건과 수평 반동 시드를 바꾼 108조건에서 완전 가림과 전체 가림 감소는 그대로였다. Forge 왼손은 반사 대조다. 실제 GPU 합성·실접속·이동 중 표적 가시성은 미검증이다. [07 검증 범위](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| 기본 M4A1 방향별 보행 | 기본 가늠쇠의 본인 1인칭 지상 비질주에 로컬 팩의 전진·후진·옆걸음·조준 보행, 발사 뒤 대기와 관절 영향을 합성한다. 대각선에서는 전·후진을 우선하고 좌우 옆걸음은 같은 트랙을 이어 간다. 트랙을 바꿀 때 직전 혼합 자세에서 원작의 4제곱 감속 곡선을 사용하며, 혼합 중인 보행 대상은 시계를 전진시키기 전의 위상에서 읽는다. 보행과 정지 뒤 잔여 바닐라 흔들림을 제거하며, 해당 트랙이 없으면 기존 표시를 사용한다. | 양손·흔들림 설정·30·60·120fps의 CPU 재생에서 방향 전환, 가늠쇠 위치, 정지·재출발과 누락·복구를 확인했다. 비조준 정지의 Forge 호흡은 Fabric 기존 정지 자세에 합성되지 않으므로 절대 위치 차이가 남는다. 원작 시계 정정은 발사 후 첫 300ms의 루트 자세에만 영향을 줬다. 보행 트랙과 발사 구간 밖의 정지·재출발 표본은 같았다. Forge 왼손은 반사 대조다. GPU 합성·실접속·물리 입력과 이동 중 월드 표적은 미검증이다. [07 검증 범위](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| 기본 M4A1 질주·점프·착지 | 기본 가늠쇠의 본인 1인칭에서 팩의 질주 시작·거리 연동 반복·정지 종료를 연결한다. 점프의 공중 유지 자세를 혼합하고, 같은 질주로 착지하면 거리 기준점을 유지한 채 반복 트랙으로 복귀한다. 트랙 누락·손상 시 기존 표시를 사용한다. | 폴더팩으로 고정 Forge 러너와 Fabric 총기·양팔 제출을 양손·흔들림 설정·30/60/120fps에서 대조했다. 착지 복귀 42건에서 프레임과 거리 기준점이 일치했다. Forge 왼손은 반사 대조다. 월드 카메라 합성·GPU 화면·실접속·물리 입력은 미검증이다. [07 검증 범위](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| 기본 M4A1 핫바 전환 | 본인 1인칭에서 M4A1·Glock 17을 기본 M4A1로 바꿀 때 이전 모델에 팩의 수납을 재생한다. 빈손과 일반 아이템에서는 수납 없이 새 렌더 스택과 장비 상태가 맞는 첫 제출에서 꺼내기를 0초부터 시작한다. 승인 사격·장전·조준과 유효한 H가 우선한다. | 폴더팩에서 26.4 손 틱·상태 추출·총기와 양팔 제출을 고정 Forge 콜백과 대조했다. 막대기 출발 252조건에서 첫 제출이 0초였으며, 두 판의 최초 제출 시각에는 차이가 남는다. 30/60/120fps, 양손·흔들림 설정, 지상·일반/긴 점프를 확인했다. 수신 지연은 모사했으며 GPU 화면·실접속·물리 입력은 미검증이다. [07 검증 범위](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| 기본팩 총기의 첫 꺼내기 | 빈손·일반 아이템에서 다른 칸으로 전환하면 현재 실물과 장비 상태가 일치한 첫 본인 1인칭 제출에서 기본 꺼내기를 시작한다. 승인 동작과 이미 끝난 꺼내기는 우선 시각을 유지한다. SPAS-12도 확인된 모드와 탄창·약실에 맞는 별도 클립을 첫 제출에 고른다. 늦은 모드 응답으로 재생 중인 꺼내기를 바꾸지 않는다. H는 같은 실물에서 직전에 제출한 클립과 진행도를 사용한다. | 60fps에서 기본팩 70종의 빈손·막대기 출발과 EXP3 장착 M4A1을 격리 재생했다. 고정 Forge 막대기 출발 콜백과 첫 클립을 대조했다. D-295 H 182조건과 SPAS-12 348조건을 다시 재생했다. 저장 모드와 장탄·약실을 실제 스택과 맞춘 72조건을 포함한다. 모드 승인 시 일반 조준점을 복귀시키고, 아직 혼합 중인 H 표시·음원은 원작처럼 이어졌다. Paper·Fabric의 격리 서비스에서 저장 모드 발행과 첫 모드 변경 틱을 확인했다. GPU 화면·실접속·물리 입력은 미검증이다. [07 검증 범위](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| SPAS-12 모드 전환 자세·소리 | 사수의 실제 모드 변경이 확인되면 탄창과 약실 상태에 맞는 전환 트랙을 재생한다. 빠르게 왕복하면 진행 중인 트랙이 끝난 뒤 최신 모드로 이어진다. 꺼내기·H·사격·장전은 각자 지정한 관절을 우선하며 전환음은 로컬 팩의 키 시각에 재생한다. 같은 장비로 1인칭에 복귀하면 직전 손 회전을 첫 제출에 한 번 적용한다. 흔들림 설정이 켜져 있으면 같은 장비의 마지막 회전을 월드 렌더와 시야 컬링에도 적용하며, 손 숨김과 3인칭 중에는 마지막 샘플이 유지된다. | 정지 상태에서 첫 베이스 갱신을 맞추면 30/60/120fps 각각 시작 52건·음원 64건이 일치했다. 격리 재생에서 복귀 22건과 전환음 180건을 유지했다. 원작의 가변 카메라 이벤트로 yaw·pitch·roll과 기본 조준기 배율 1.5를 확인했고, 월드 회전 7,870개 표본을 맞췄다. 120fps의 16개 반올림 잔차는 최대 0.028°다. Forge는 오른손만 재생했다. GPU 화면·실접속·실제 청감은 미검증이다. [07 검증 범위](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| SPAS-12 사격·장전 시작 월드 카메라 | 승인 사격은 팩 회전을 모드 전환 베이스에 합성하고 장전 시작은 해당 클립을 사용한다. 월드 렌더와 시야 컬링에는 같은 회전이 적용된다. | 고정 Forge의 실제 이벤트와 Fabric 승인 경로의 격리 비교에서 27,288개 표본을 대조했다. 사격 1,510개와 장전 시작 2,116개가 0.002° 이내로 개선됐다. 장전 반복·종료·취소 시점의 일치, 독립적인 Forge 왼손, 실접속·GPU 화면은 미검증이다. [07 검증 범위](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| SPAS-12 장전 반복·종료 월드 카메라 | 승인된 반복과 종료 단계에서 팩 회전을 월드와 시야 컬링에 적용한다. 자연 종료와 승인 취소는 같은 종료 클립을 쓴다. | 양 서버 격리 서비스에서 단계 통지 30개를 포함한 송신 기록 195개와 저장 상태 1,440개가 일치했다. 탄수와 클립 진행도를 맞춘 3,404개 중 2,796개가 0.002° 이내로 개선됐다. 같은 경과 시간의 최대 오차는 1.228°로, 원작의 단계 시작 시점과 혼합 차이가 남았다. [07 검증 범위](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| 기본 M4A1 동일 실물 빠른 복귀 | 수납 중 같은 슬롯과 실물로 돌아와 기존 장비 상태가 여전히 유효하면 총기와 양팔을 복구한다. 중간 장비의 수신 여부를 확인하며, 대상이 불명확한 새 번호의 동작에는 기존 실물 확인 알림이 필요하다. | 60/120fps 4조건의 복귀 433프레임과 승인 사격 4건을 26.4 손 틱·추출·제출로 대조했다. 새 번호를 받은 왕복·지연·실물/슬롯/세션 교체·반동·오디오 요청을 별도로 확인했다. 수신 지연은 모사했고 GPU 화면·실접속은 미검증이다. [07 검증 범위](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| 기본 M4A1 복귀 후 지연 장비 상태 | 짧은 재전환은 미확인 효과를 계속 막는다. 다른 슬롯의 다른 실물을 정상적으로 꺼내 총기·양팔을 제출하면 이전 대기를 종료한다. 같은 세션·번호·슬롯·실물의 확인은 자세 캐시가 만료돼도 유효하다. | 구형 채널의 후속 정상 교체에서 양손·60/120fps의 총기·양팔 796프레임과 승인 사격 4건을 확인했다. 식별이 계속 모호하면 기본 자세를 사용한다. 서버 알림 순서와 승인 효과는 격리 JVM에서 대조했다. [07 검증 범위](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| 기본 M4A1 핫바 교체 후 질주 | 손 틱에서 수납을 시작하고 완료한다. 새 렌더 스택을 처음 제출할 때 꺼내기를 시작하고 후속 클라이언트 틱에서 질주를 연다. 승인 동작은 우선한다. | 60fps 일반 점프에서 첫 꺼내기 2050ms·질주 첫 혼합 2100ms가 고정 Forge와 일치했다. 지상·일반 점프의 M4A1과 Glock 17 전환을 양손·30/60/120fps로 확인했다. 긴 공중의 질주 대기와 빈손의 렌더 스택 시차도 대조했다. [07 검증 범위](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| 관전자 모델·장전·섬광 | 지원 장비의 별도 관전자 표시, 신형 권총 빈 장전과 잔탄 장전 구분, M4A1 건팩 총구의 섬광과 기존 효과 폴백. 탄수는 장착자에게만 표시한다. | Paper에서 Fabric 두 창의 화면과 이벤트를 대조했다. 권총 신구 혼용에서는 종전 클립이 나올 수 있다. 통합 월드 손님은 장착품 정지 자세와 일부 개머리판 변화를 확인했다. 손님 전체 조작·효과 수신은 미검증이다. [관전자 파지][observer] · [장전 클립][reload] · [M4A1 섬광][flash] · [통합 월드 관전자][stockrefit] · [원작 3인칭][up-third] |
| HUD와 효과음 | 본인의 탄창·예비탄·모드 표시, 지원 사격·장전 큐와 건팩 음향 누락 시 서버 폴백. | Glock·Desert Eagle과 M4A1 일부 시험에서 게임 프로세스별 디지털 음향을 녹음하고 재생 시작과 취소·폴백 로그를 대조했다. 해당 장면의 출력이 확인됐다. 절대 영상·음향 지연, 주관적 청감, 전체 거리별 혼합과 원작 음향 재현은 미검증이다. [Glock 음향][audio] · [Desert Eagle 음향][deaglereload] · [M4A1 출력][auto] · [원작 HUD][up-hud] |
| M4A1 EXP3 | `tacz:sight_exp3`, 로컬 가늠점과 1.5× 조준, 관전자 모델과 가늠쇠 폴백. 해제 시 원래 아이템을 돌려주며 재고가 가득 차면 부품을 보존한다. | 실게임·시험 입력, 화면, 직렬화, 재시작 복원을 확인했다. Paper 1.21.4는 직렬화 범위다. 물리 Z·클릭, 원작 대응 장면과 Velocity 이동은 미검증이다. [조준경][optic] · [개조 반환][refit] · [원작 개조 화면][up-refit] |
| M4A1 개머리판 | 제작한 M4A1의 기본 `tacz:stock_m4ss`. 분리·재장착 시 부품 메타데이터가 유지되고 ID만 저장된 예전 아이템도 표준 부품을 돌려받는다. | Paper와 싱글의 실게임·시험 입력, 재시작 복원. 설치한 부품의 리소스가 없으면 기본 모델을 쓴다. 현행 클라이언트는 빈 슬롯을 비워 표시하며 예전 클라이언트에서는 기본 OEM이 보일 수 있다. [제작 기본 부품][stock] · [반환·폴백][stockrefit] |
| 나머지 개조와 부착물 | 범용 OEM·외형 변형·잠금·슬롯 어댑터와 무게·이동·산포 등 추가 능력치 적용이 남아 있다. | 고정 팩의 현행 제작·장착 범위와 남은 검증은 체크리스트 05·06을 따로 집계한다. [05 부착물](PORT-CHECKLIST.ko.md#05-부착물) · [06 조준경과 화면 효과](PORT-CHECKLIST.ko.md#06-조준경과-화면-효과) · [원작 능력치 적용][up-props] |
| 메뉴 아이콘과 아이템 이름 | 총기 제작대·인벤토리·핫바의 지원 총기, 해당 메뉴의 탄약과 두 부품 아이콘. 세 총기의 생성 기본 호버는 2D 아이콘과 독립적으로 3D 준비 상태를 반영한다. | 재접속·월드 재개, 일반 아이템, 리소스 누락과 구형 클라이언트 화면·저장값을 대조했다. 모루 이름과 설명은 보존됐으며, 기존 생성 기본 이름과 글자가 완전히 같은 사용자 이름은 현재 저장값으로 구별할 표식이 없다. [부착물][iconsatt] · [탄약][iconsammo] · [총기][iconsgun] · [기본 호버][tooltip] |

### 단독 탄약과 부착물 표시

Fabric 26.4는 기본팩 낱탄 25종과 제작형 부착물 104종의 기본 외형을 손, 바닥, 액자, 선반 및 아이템 진열 엔티티에 표시한다. 원작의 바닥·고정 자세를 사용하며 선반의 배치와 아이템 진열 엔티티의 선택 자세는 바닐라 렌더러가 처리한다. 원작 총기 걸이판과 진열 케이스도 단독 탄약·부착물을 고정 자세로 그린다.

격리 JVM에서 폴더·ZIP 팩과 Paper·Fabric 아이템 표식을 조합해 월드 제출 2,064건과 좌우 손 제출 2,064건을 대조했다. 탄약 19종과 부착물 86종은 3D, 나머지 24종은 2D다. 3D 자원이 손상되면 유효한 아이콘을 사용하고, 표시 자원이 없으면 바닐라 아이템 외형을 사용한다. 실제 GPU 출력, 거리별 모델 전환, 미장착 조준경의 특수 렌즈와 원작 전용 진열 블록은 별도 범위다.

미장착 EXP3·552·T2·1P87·Coyote·OKP-7·SRS-02의 1인칭에서는 원본 접안면과 텍스처 알파로 발광 조준선을 자른다. 겹친 접안면은 하나로 합치며 몸체와 앞 테두리의 기존 깊이 검사를 유지한다. 원작은 접안면을 스텐실에 기록한 뒤 조준선을 그린다. 양손 CPU 투영 192표본에서 렌즈 안팎 픽셀, 앞 테두리 가림과 색상이 원작 경로를 재구성한 결과와 일치했다. 폴더·ZIP 로더, 리소스 누락 대체, 3인칭·월드와 총기 장착 로딩을 격리 JVM에서 대조했다. 실제 GPU 화면과 그 밖의 미장착 조준경은 추가 검증 범위다.

APM4s와 UH-1을 단독으로 든 상태에서는 원작의 조준 진행도가 0이다. 원작의 원형 스텐실 반전 영역은 열리지 않아 렌즈가 닫힌 상태로 남고 발광 조준선과 UH-1 계기 아이콘은 보이지 않는다. UH-1은 총기 인수가 없으면 탄수를 비우고 거리 칸에 `--- m`을 제출한다. 포팅판도 글리프를 원본 위치와 깊이에 두며, CPU 표본에서는 글리프가 렌즈 또는 몸체에 가려졌다. APM4s의 장착 높이·깊이 보정 및 UH-1의 장착 탄수·거리 표시와 별개다.

권총형 RMR·SRO·ACRO·DeltaPoint·FastFire·PK-06을 단독으로 들면 고정 Forge는 좌우 1인칭에서 3D 모델을 선택하고 조준 입력 없이 접안면 스텐실로 발광 조준선을 제한한다. Fabric도 해당 여섯 품목의 1인칭에 이 경계를 적용한다. 격리 JVM과 CPU 투영으로 좌우 접안면의 중심·경계·바깥, 겹친 면과 투명한 뒷면, 앞 테두리의 깊이 가림을 대조했다. 폴더와 ZIP에서 총기 장착·3인칭·월드 표시 및 아이콘 대체를 회귀 확인했다. GPU에서의 최종 색 합성과 장면 깊이는 미검증이다.

T1의 단독 1인칭 3D 모델은 조준 입력 없이 접안면 안에 발광점을 표시한다. FMP13은 조준 진행도 0에서 렌즈 안쪽 조준선을 숨기고 닫힌 접안면과 테두리의 별도 표식을 발광으로 표시한다. 두 품목의 양손 중심·경계·바깥과 테두리 가림을 CPU 투영으로 대조했다. 폴더·ZIP의 장착·3인칭·월드 제출과 리소스 누락 대체도 격리 JVM에서 확인했다. FMP13의 열화상 합성은 미지원이며 실제 GPU 화면은 미검증이다.

Scout·MK4ERT·Contender를 단독으로 들면 조준 진행도 0에 접안면이 닫히고 안쪽 조준선이 가려진다. 원작의 기본 접안면 확장은 단독 1인칭의 닫힌 면에 적용한다. Scout와 MK4ERT의 전면 대물렌즈에는 모델에 지정된 발광을 적용한다. Contender의 대물렌즈는 일반 조명을 사용한다. Scout는 부품에 저장된 4.5배와 10배 중 어느 쪽이든 단독 표시가 같다. 양손 접안면 중심·경계·바깥과 반대쪽 대물렌즈를 CPU로 대조했고 폴더·ZIP에서 장착·3인칭·월드 및 리소스 누락 대체를 확인했다. 실제 GPU 장면과 렌즈 합성은 미검증이다.

직전 CPU 비교의 색상·알파 차이 121점은 고정 Forge JAR에서 채집한 정점과 공통 래스터 정밀도로 대조했을 때 일치했다. 별도의 주변 자세에서 원작이 제거하는 뒷면이 포팅판에서 보이는 경우를 확인해 세 품목의 단독 1인칭 컷아웃에 뒷면 제거를 적용했다. 닫힌 접안면, 원본 UV, 장착 상태와 다른 표시 문맥의 제출 정점은 격리 JVM에서 회귀 확인했다.

TA31·C79·QMK152도 단독 1인칭에서 접안면을 닫고 안쪽 조준선을 숨긴다. 원작의 접안면 확장과 뒷면 제거를 적용하고, TA31의 외부 발광 표식과 QMK152의 발광 대물렌즈를 표시한다. C79는 원작 스텐실과 같이 접안면 안쪽에 겹치는 몸체를 가린다. 양손을 격리 JVM과 CPU 투영으로 대조했다. 직전 Scout·MK4ERT·Contender의 잔여 색상·알파 129점은 공통 경계·깊이 규칙에서 일치했다. 실제 GPU 렌즈 합성은 미검증이다.

Retro·M1866·Springfield 1873은 단독 1인칭에서 원작처럼 안쪽 조준선을 숨기고, 확장한 접안면과 뒷면 제거를 사용한다. M1866과 Springfield 1873은 모델의 발광 대물렌즈를 표시한다. 양손과 폴더·ZIP을 확인한 108개 CPU 표본에서 발광의 누락·추가는 0픽셀이었다. PSO-1은 숨김 내장품이며 SVD의 기존 표시를 사용한다. 단독 아이템을 추가하지 않았다. 이전 TA31·C79·QMK152의 차이 166점 중 165점이 공통 경계·깊이 규칙에서 일치했다. TA31의 남은 한 점은 삼각형과 텍셀 경계에 걸려 투영 정밀도에 따라 달라졌다. 실제 GPU 화면과 렌즈 합성은 미검증이다.

98k·MK5HD·XL50을 단독으로 들면 원작의 확대 접안면은 닫힌 상태다. 양손 1인칭에 원본 접안면 확장과 뒷면 제거를 적용한다. MK5HD의 발광 대물렌즈와 보조 조준부는 닫힌 확대 접안면과 별개다. 총기 없이 든 MK5HD에는 `AMMO` 표식만 표시하며 탄수는 비운다. MK5HD의 5·25·1.25배와 XL50의 6·10배는 장착 상태의 보기 선택에 적용한다. XL50 거리계는 확대 조준선에 속하므로 단독 상태에서 보이지 않는다. 실제 GPU 화면과 XL50 열화상 합성은 미검증 범위다.

ELCAN·HAMR·LPVO·Vudu는 단독 1인칭에서 원작의 닫힌 확대 접안면과 뒷면 제거를 사용한다. HAMR 대물렌즈의 발광과 HAMR·Vudu 보조 조준점은 닫힌 확대 렌즈와 별도로 표시한다. 저장 배율은 장착 시 보기 전환에만 반영된다. `AMMO` 표식을 위한 `text_show` 읽기는 MK5HD에 한정하며, 다른 조준경에 잘못된 문구 설정을 넣어도 모델이 로드되는지 폴더·ZIP에서 확인했다. 양손 CPU 대조와 장착·3인칭·월드 표시 회귀까지 확인했다. 실제 GPU 화면과 렌즈 합성은 미검증이다.

미장착 AMG 10·XM157·REAP-IR은 확대 접안면을 닫고 원작의 뒷면 제거를 사용한다. AMG 10의 상단 조준점은 해당 접안면에서만 보인다. XM157의 대물렌즈는 발광하며 거리계는 미장착 상태의 `--- M`을 원본 위치와 깊이에 제출한다. 배율별 보기는 장착 상태에서 적용한다. 공식 부착물 레시피의 조준경 36개 ID는 이전 33종과 이번 3종으로 모두 대조했다. 조준경 색인 47종 중 레시피가 없는 기본 부품 7종과 변형 4종은 제작형 검증 범위에서 제외했다. XM157의 `--- M`과 MK5HD의 `AMMO`, 대조군 UH-1의 `--- m`은 양손·접안부와 대물부 방향의 240개 CPU 자세에서 글리프 위치·정렬·알파와 최종 가시성이 일치했다. 세 표기는 모두 이 자세에서 정상 뒷면 제거, 접안면 스텐실 또는 본체 깊이에 가려졌다. 폴더·ZIP의 글리프 제출 240쌍도 일치했다. GPU 실화면은 미검증이다. REAP-IR의 열화상 합성과 XM157의 탄착 예측은 별도 범위다.

제작형 36종의 미장착 특수 효과를 팩 정의와 Forge 렌더 호출로 대조했다. 조준 진행도 0에서 확대 접안면 22종은 닫힌다. 비확대 조준점 14종과 복합형 4종의 보조 조준점은 그 상태에서도 각각의 접안면을 통해 제출된다. XM157은 복합 렌더 분기를 타지만 별도의 보조 접안면이 없다. 실시간 거리 측정과 열화상 마스크는 장착 조준 조건이 필요하다. 원작 확대 렌즈 합성의 실제 GPU 적용은 미검증이다.

미장착 3인칭 손에서는 M1866 조준경·Springfield 1873 조준경·TA31·HAMR·MK4ERT·MK5HD·QMK152·Scout·XM157·FMP13의 최대 밝기 파트를 복원했다. 폴더·ZIP의 432쌍에서 위치와 UV를 대조했고, 40쌍에서 3인칭 손의 발광만 달라졌다. FMP13은 포팅판의 기존 접안부 외형을 살리면서 그 면과 테두리의 밝기를 적용한다. 원작의 직전 1인칭 렌더에 따른 접안면 가시성 변화는 별도 관측값이다.

## 제작과 월드

| 기능 | `011bbc2` 구현 | 검증과 남은 범위 |
| --- | --- | --- |
| 생존 제작 | 통 기반 제작대 세 종류. 총기 제작대는 지원 총기 3종, 탄약 제작대는 해당 탄약 3종, 부착물 제작대는 EXP3와 M4A1 개머리판을 제작한다. | Paper 26.4 비운영자와 Fabric 싱글의 실게임·시험 입력. 품목별 결과·재료, 재료 부족·인벤토리 가득 참, 중복·만료·창 닫기 요청과 제작품의 탄약·저장을 단계별로 확인했다. 원작 레시피 전반, 분류·필터 및 팩 레시피 불러오기는 남아 있다. [첫 총기 레시피][guncraft] · [총기 선택][pistolcraft] · [첫 탄약 레시피][ammostart] · [탄약 선택][ammocraft] · [EXP3][expcraft] · [개머리판][stockcraft] · [원작 레시피][up-recipes] · [포팅판 레시피][port-recipes] |
| 설치된 제작대 세 모델 | 기존 통 표식으로 설치 위치의 모델 세 종류를 선택한다. 같은 이름의 일반 통은 보존하며 포팅판은 한 칸 외형을 유지한다. | 두 환경에서 파괴·한 개 회수·인접 배치·청크 재추적·재시작의 화면과 게임 상태를 확인했다. 옮긴 뒤 M4A1·5.56·EXP3를 제작했다. 탄약 제작대 UV만 누락되면 해당 제작대만 통으로 표시되고, 무팩이면 세 제작대 모두 통으로 표시된다. 구형 조합은 총기 제작대 표시를 유지한다. 제작 요청에는 Fabric이 필요하다. [제작대 회수][relocate] · [첫 월드 모델][worldgun] · [세 월드 모델][world] · [원작 제작대 색인][up-bench-index] · [원작 블록 등록][up-blocks] · [Paper 제작대][port-workbench] |
| 철 탄약함과 장전 공급 | 레벨 0 철 함, 보관·회수, 한 가지 탄종, 슬롯 순서에 따른 직접 급탄. 본인 예비탄은 같은 탄종의 낱탄과 함을 합산한다. 탄약 제작대는 보관품 보존을 위해 빈 철 함만 소비하는 포팅판 규칙을 사용한다. | 세 탄종, 낱탄·함 혼합, 재고 부족, 급탄 전후 취소와 저장을 실게임·시험 입력으로 검증했다. [철 함 보관][box] · [직접 급탄][boxfeed] · [원작 탄약함][up-box] |
| 크리에이티브 탄약함 | 탄종 지정형과 전 탄종 공용형의 관리자 지급, 슬롯 순서 급탄, 본인 무한 예비탄 표시 및 실탄·무한탄 순서에 따른 탄창 회수. | Paper 26.4와 Fabric 26.4 싱글에서 저장·재접속, 실탄 반환, 서버 컨테이너 클릭의 최초 지정 및 표본 보존을 확인했다. 클라이언트의 유한·무한 예비탄 문자열 전환과 구형 Fabric의 상태 수신도 확인했다. 물리 입력과 GPU HUD는 미검증이다. [지급과 사용](CREATIVE-AMMO-BOX.ko.md) |
| 나머지 월드 기능 | 원작 다중 블록 제작대 형태와 범용 제작대 등록, 별도 철·금·다이아몬드 보관 블록 및 강화, 표적 블록·광산 수레, 조각상, 일반·발광 걸이판, 진열 케이스의 아이템·블록·메뉴 동작은 미구현이다. | 원작 등록 목록 확인 범위다. 현재 구현은 통 기반 제작대와 철 함 아이템을 다룬다. [원작 블록][up-blocks] · [아이템][up-items] · [엔티티][up-entities] · [메뉴][up-containers] · [레시피 유형][up-crafting] |
| 전리품·진척도·관리 | 포팅판에는 상태·검사용 명령, 지급과 개발용 도구가 있다. 원작 전리품 주입, 크리에이티브 목록, 진척도 트리거, 총기 성장·경험치, 팩 리로드·목록·변환·잠금·시험탄·디버그 도구 전반은 미구현이다. | 첫 접속의 상태·PDC 검사와 지급 시험 증거가 있다. 나머지는 원작 소스 목록 범위다. [포팅 명령][port-plugin] · [원작 명령][up-commands] · [전리품][up-loot] · [진척도][up-advancement] · [원작 아이템 데이터][up-item-state] |

## 저장과 서버 환경

| 기능 | `011bbc2` 구현 | 검증과 남은 범위 |
| --- | --- | --- |
| Paper 26.4와 Fabric 26.4 접속 | PLAY HELLO/WELCOME, 세션·장착·순번 검사, 구형 불리언과 신규 제작대 종류를 포함한 선택 채널. | 서버와 Fabric 두 대의 핸드셰이크를 확인했다. 격리 월드에서 실제 게임과 선별한 혼용 조합을 시험했다. 시험 응답의 팩 지원값은 false였다. [첫 접속][connection] · [Paper 게임 검증][glock] · [제작대 호환][world] · [신규 코덱][port-world-kind] |
| Paper 1.21.4 | 같은 플러그인 산출물, API `1.21.4`, Java 21 바이트코드. | 서버 검사에서 #232 로드, ItemStack PDC 왕복과 세 제작대 재시작 복원을 확인했다. 26.4와 같은 JAR을 썼다. 전체 클라이언트 플레이·메뉴 및 서로 다른 Minecraft 버전 연결은 미검증이다. [첫 검증][connection] · [최신 저장 검증][world] · [빌드 검사][port-ci] |
| 아이템 저장과 재접속 | 총 ID, 탄창·약실, 모드, 지원 부착물과 반환 데이터, 구분된 탄약 및 철 함 내용. Paper는 PDC, 내장 Fabric은 아이템 커스텀 데이터와 기본 월드 저장을 쓴다. | 실게임·시험 입력과 재접속·월드 재개 및 저장 검사를 수행했다. 이미 급탄된 수량은 중단 후에도 유지됐고 해당 연결 경계에서 조준·반동·음향 임시 상태를 지웠다. 검증한 수량 정산 외의 장전 진행 타임라인 재개 규칙은 미검증이다. [총 저장][pistolcraft] · [개조][refit] · [개머리판][stockrefit] · [탄약 저장][ammocraft] · [상태 코드][port-state] |
| Fabric 통합 서버와 LAN | 통합 서버 소유자의 전투 경로. LAN 손님의 장비 표시는 좁은 범위에 해당한다. Fabric 패키지는 클라이언트 환경으로 선언돼 있다. | 소유자의 게임과 월드 재개를 확인했다. 손님은 장착 아이템의 정지 모습과 일부 개머리판 변화를 확인했다. LAN 손님의 서버 권위 전투 전체와 Fabric 전용 서버는 미검증이며 현행 전투 수신은 소유자 조건을 사용한다. [통합 서버][solo] · [손님 표시][stockrefit] · [수신 코드][port-single] |
| Velocity 서버 이동 | 두 Paper 26.4 백엔드 사이의 Glock 17 이동을 시험했다. 시험 어댑터가 ItemStack 전체를 전달하고 세션 초기화가 이전 조준·렌더·음향 추적을 지운다. | 격발 및 급탄 전후 인계, 재접속과 중복 정산을 시험 입력으로 확인했다. 실제 외부 인벤토리 플러그인, 새로운 M4A1 모드·부품 인계, 프록시 전역 효과와 이전 음향이 실제 청감상 멈췄는지는 미검증이다. [Velocity][velocity] · [모드 범위][auto] · [조준경 범위][optic] · [세션 코드][port-session] |
| 렌더 백엔드 | Fabric 26.4 Vulkan과 M4A1 일부 OpenGL 장면. | OpenGL 조준 보행 단발을 포함해 모델·관전자·ADS 화면 증거가 있다. 양 백엔드에서 세 장비 모두에 같은 자세·손·조준·부품·관전자 조합을 재현하는 검증은 남아 있다. [M4A1 백엔드 증거][m4] |

## 건팩·Lua·외부 연동

| 기능 | `011bbc2` 구현 | 검증과 남은 범위 |
| --- | --- | --- |
| 공식 로컬 기본팩 | 각 Fabric 인스턴스의 `config/taczport/gunpack`에서 지원 하위 집합을 읽는다. 지원 장비의 공식 지오메트리·텍스처·선택 클립·음원, 해당 아이콘과 제작대 모델을 로컬에서 쓴다. | 한 아이콘 또는 제작대 UV 누락을 포함해 렌더·기능별 폴백을 기록했다. 시험 JAR은 원작 에셋을 제외한다. 지원 범위는 기록에 적힌 장비와 리소스 단위다. [Glock 건팩][packglock] · [총기 아이콘][iconsgun] · [제작대 모델][world] · [포팅 로더][port-models] |
| 일반 건팩과 데이터 동기화 | 임의 팩 검색·색인, 일반 레시피·태그·부착물 해석, 팩 호환 협상·전송, 재로드, 잘못되거나 다른 정의의 교체 처리는 미구현이다. | 소스와 핸드셰이크에서 고정 로컬 하위 집합을 확인했다. 커뮤니티 건팩 조합, 서로 다른 팩을 쓰는 서버 사이의 이동과 저장품에 연결된 정의 불일치의 종단 검증은 남아 있다. [핸드셰이크][connection] · [원작 팩 로더][up-packs] · [공용 데이터][up-common] · [클라이언트 데이터][up-client] · [팩 동기화][up-sync] |
| Lua와 설정 | 원작 Lua 동작·애니메이션 런타임, 스크립트 API, 설정 화면과 서버·공통·클라이언트 설정 전반의 동기화는 미구현이다. 지원 동작은 포팅 코드에서 처리하고 애니메이션은 선택한 클립을 로컬에서 읽는다. | 원작 규칙은 소스에서 확인했다. 포팅판에서 원작 게임·애니메이션 Lua 스크립트를 실행해 검증한 기록은 없다. [팩 스크립트][up-scripts] · [Lua 애니메이션 상태 기계][up-lua] · [원작 설정][up-config] |
| 외부 연동 | 원작 JEI·KubeJS·Cloth Config·Oculus·OptiFine·Shoulder Surfing·PlayerAnimator·Controllable·Carry On·Accelerated Rendering 연동과 원작 모드 API 전반에 대응하는 포팅 구현은 없다. | 원작의 연동·이벤트·API 소스로 목록을 확인했다. 각 포팅판 조합은 미검증이다. Refabricated 코드와 화면은 비교 자료다. Forge 애드온 바이너리의 범용 실행은 승인 범위 밖이다. [원작 연동][up-compat] · [원작 API][up-api] · [Refabricated 비교 근거][walk] |

## 고정팩 미구현 목록

고정 JAR의 색인에는 총기 70종과 탄약 25종이 있다. 분류는 팩 키를 그대로 썼다. 위의 세 총기만 현행 포팅판에서 선택할 수 있다. 아래 ID는 기준 원작에 있고 포팅 구현에는 없는 항목이다.

| 원작 총기 분류 | 남은 원작 ID |
| --- | --- |
| 권총 | `b93r`, `cz75`, `deagle_golden`, `hk_mk23`, `lonetrail`, `m1911`, `m9a4`, `p320`, `rhino357`, `taurus500`, `taurus943`, `tec_9`, `timeless50` |
| 소총 | `ak12`, `ak47`, `ak74m`, `aug`, `fn_fal`, `g36k`, `hcar`, `hk416d`, `hk_g3`, `m16a1`, `m16a4`, `mcx_spear_lt`, `mk18`, `qbz_191`, `qbz_95`, `qr_24`, `scar_h`, `scar_l`, `type_81`, `urgi` |
| DMR | `m1866`, `mk14`, `scar_mk20`, `sks_tactical`, `spr15hb` |
| 기관단총 | `hk_mp5a5`, `hk_mp7a1`, `p90`, `ump45`, `uzi`, `vector45` |
| 산탄총 | `aa12`, `db_long`, `db_short`, `m1014`, `m1897`, `m870`, `spas_12` |
| 저격총 | `ai_awp`, `hm50b`, `kar98`, `m107`, `m700`, `m95`, `mrad`, `springfield1873`, `svd` |
| 기관총 | `fn_evolys`, `m249`, `minigun`, `pkm`, `rpk` |
| 발사기 | `m320`, `rpg7` |

- **탄약** · 색인 25개 중 현행 탄약은 `9mm`, `50ae`, `556x45`다. 남은 ID는 `12g`, `22wmr`, `300blk`, `308`, `30_06`, `338`, `357mag`, `40mm`, `45_70`, `45acp`, `46x30`, `500mag`, `50bmg`, `545x39`, `57x28`, `58x42`, `68x51fury`, `762x25`, `762x39`, `762x54`, `792x57`, `rpg_rocket`다. [탄약 색인][up-ammo]
- **부착물** · 원작 색인 128개는 scope 47, muzzle 22, stock 18, extended_mag 18, grip 16, laser 7이며 OEM 항목과 탄약 개조가 포함된다. 현행 M4A1에서 설치·제작 경로가 있는 부품은 `sight_exp3`와 `stock_m4ss`다. [부착물 색인][up-attachments]
- **기타 정의** · 제작대 표시 색인은 `gun_smith_table`, `ammo_workbench`, `attachment_workbench`다. 내장팩에는 총기 레시피 70파일, 탄약 25파일, 부착물 104파일, Lua 13파일도 있다. 수치는 고정 JAR 파일 목록의 집계다. [제작대 색인][up-bench-index] · [레시피][up-recipes] · [Lua][up-scripts]

## PRD 완료 기준 대조

| 기준 | 확보한 증거 | 남은 확인 |
| --- | --- | --- |
| 1. 두 클라이언트 첫 장비 | PLAY 확인 메시지, Glock 서버 판정·탄약과 양 시점. 후속 제한된 Velocity 시험에서 서버 이동도 확인했다. | 실제 바인딩의 물리 입력 종단. |
| 2. 서버 환경과 저장 복원 | Paper #67, Fabric 싱글, 동일 Java 21 Paper JAR의 1.21.4, 제한된 Velocity와 그래픽 백엔드 표본을 확인했다. | Vulkan·OpenGL의 동일 자세 조합, 실제 인벤토리 연동을 통한 이동, 이동 전후 팩이 다른 조합, Paper 1.21.4 전체 클라이언트 동작. |
| 3. 원작 기능 대조표와 조작 비교 | 이 문서에 기능별 구현, 근거와 제한을 정리했다. 일부 원작 소스와 기준 프레임을 대조했다. | 표의 미구현 항목, 같은 조건의 원작 사격·관전자 장면과 나머지 기능 조합. |
| 4. 건팩과 외부 호환 | 고정 기본팩 일부와 리소스 누락 폴백을 확인했다. | 다른 팩, 스크립트 실행, 서버 팩 동기화, 외부 모드 검증표. |
| 5. 공개·배포 검사 | 공개 README에 원작 기준·라이선스·비공식 안내·제보처·시험 범위가 있다. 빌드 워크플로에 산출물 호환 검사가 있다. | 1.0 전체 완료 기준과 배포 후보 설치 검증. 이 표는 개발판 기준이다. [README](../README.md) · [CI 정의][port-ci] |

## 다음 세 작업

1. **현행 세 총기의 제품 입력 경로를 종단 검증한다.** [Fabric 입력][port-client], [접속 상태][port-session], [공용 요청 판정][port-window]을 기준으로 한다. 일치하는 26.4 설치본, 물리 입력을 기록할 수 있는 시험 세션, 경계 상황을 반복할 기존 패킷 시험 경로가 필요하다. **완료 기준** — 실제 공격, 사용 버튼을 누르고 떼는 ADS, `R` 장전·취소, `G` 전환과 연사 중지, `Z` 개조와 클릭을 클라이언트·서버·관전자 로그와 대조한다. Paper 26.4와 통합 서버 소유자, 슬롯·화면·포커스·종료 경계, 같은 조건의 Vulkan/OpenGL 표본을 포함한다. 승인·탄수·효과와 물리 입력/시험 주입의 출처를 각 실행에 기록한다.
2. **총기 식별자와 탄종을 분리하고 HK416D 한 종으로 정의 로딩을 검증한다.** [GunType][port-guns]은 총기 열거형에서 탄약을 찾고, [IronAmmoBox][port-box]도 같은 열거형으로 일치를 판단한다. 총기 ID·탄종 ID·기존 저장 태그를 분리하고, 기존 5.56×45를 공유하는 HK416D로 장비 정의 로딩과 새 탄종 비용을 분리해 확인한다. 1번 기준 시험과 지원 정의 필드·호환 처리 합의가 선행한다. **완료 기준** — 승인된 로컬 정의를 읽은 HK416D를 양 서버 권한 환경에서 제작·장착·표시하고 기존 5.56×45 낱탄과 철 함으로 단발/연사 사용을 확인한다. 저장·재접속/재개 뒤 ID·탄수·모드를 복원한다. 기존 M4A1 탄약과 세 총기 저장을 유지하고, 잘못되거나 지원 범위 밖인 정의에서는 기존 아이템을 보존한다. 동일 Java 21 Paper 산출물의 1.21.4 PDC와 로컬 에셋 경계를 확인한다. [HK416D 정의][up-hk416d] · [기존 아이템 코덱][port-items]
3. **B93R 한 종으로 빠진 발사 모드인 점사를 구현·검증한다.** 고정 정의에 점사·단발과 기존 9mm가 있다. [GlockState][port-state], [요청 유효 범위][port-window], [기존 공용 프로토콜][port-codec]을 재사용하고 모드 확장의 혼용 호환을 확인한다. 2번 공용 탄종·정의 로딩과 1번 물리 입력 기준이 필요하다. **완료 기준** — 원작 점사·단발의 트리거 규칙을 대조하고, 두 서버 권한 환경에서 승인된 발 수, 탄수, 사수·관전자 표시와 소리, 중복·재전송 차단, 장전·슬롯·세션 변경과 종료 경계를 확인한다. 물리 트리거는 별도 기록으로 확인하고 저장 재개 뒤 모드, 기존 권총·M4A1·구형 접속을 회귀 검증한다. [B93R 정의][up-b93r] · [원작 모드 선택과 입력][up-input]

[connection]: VERIFICATION.ko.md#첫-접속-검증
[glock]: VERIFICATION.ko.md#glock-17-첫-장비-개발-검증
[packglock]: VERIFICATION.ko.md#외부-glock-17-건팩-프로토타입
[arms]: VERIFICATION.ko.md#glock-17의-실제-1인칭-팔과-가늠쇠
[walk]: VERIFICATION.ko.md#glock-17-보행과-단발-사격
[observer]: VERIFICATION.ko.md#glock-17-관전자-파지와-조준
[reload]: VERIFICATION.ko.md#glock-17-관전자-빈-장전과-잔탄-장전
[audio]: VERIFICATION.ko.md#glock-17-건팩-총성과-장전음
[velocity]: VERIFICATION.ko.md#velocity에서-glock-17-서버-이동과-재접속
[solo]: VERIFICATION.ko.md#fabric-264-싱글플레이-glock-17
[deagle]: VERIFICATION.ko.md#desert-eagle과-기존-glock-17-동시-검증
[deaglereload]: VERIFICATION.ko.md#desert-eagle-빈-장전과-급탄-후-취소
[cancel]: VERIFICATION.ko.md#glock-17-음원-누락-상태의-급탄-후-취소
[m4]: VERIFICATION.ko.md#m4a1-첫-장비-검증
[flash]: VERIFICATION.ko.md#m4a1-관전자-총구-섬광과-팔-파지
[auto]: VERIFICATION.ko.md#m4a1-단발연사-모드와-저장
[optic]: VERIFICATION.ko.md#m4a1-exp3-홀로그래픽-조준경
[refit]: VERIFICATION.ko.md#exp3-개조-화면과-인벤토리-반환
[expcraft]: VERIFICATION.ko.md#부착물-제작대와-exp3-제작
[ammostart]: VERIFICATION.ko.md#탄약-제작대와-m4a1-게임-예비탄
[relocate]: VERIFICATION.ko.md#부착물탄약-제작대-회수와-재설치
[box]: VERIFICATION.ko.md#철-탄약함-보관과-회수
[boxfeed]: VERIFICATION.ko.md#철-탄약함에서-직접-장전
[guncraft]: VERIFICATION.ko.md#총기-제작대와-m4a1-생존-제작
[pistolcraft]: VERIFICATION.ko.md#총기-제작대의-glock-17desert-eagle-선택
[ammocraft]: VERIFICATION.ko.md#탄약-제작대의-탄종-선택
[stock]: VERIFICATION.ko.md#제작한-m4a1의-기본-개머리판
[stockrefit]: VERIFICATION.ko.md#m4a1-개머리판-분리와-재장착
[stockcraft]: VERIFICATION.ko.md#부착물-제작대의-m4a1-개머리판-제작
[iconsatt]: VERIFICATION.ko.md#게임-메뉴의-로컬-부착물-아이콘
[iconsammo]: VERIFICATION.ko.md#게임-메뉴의-로컬-탄약-아이콘
[iconsgun]: VERIFICATION.ko.md#게임-메뉴의-로컬-총기-아이콘
[tooltip]: VERIFICATION.ko.md#3d-모델-로드-상태에-따른-장비-기본-호버
[worldgun]: VERIFICATION.ko.md#월드에-설치한-총기-제작대-모델
[world]: VERIFICATION.ko.md#월드에-설치한-세-제작대-모델
[up-release]: https://github.com/MCModderAnchor/TACZ/releases/tag/1.2.0-hotfix-forge-mc1.20.1
[up-guns]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/index/guns
[up-ammo]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/index/ammo
[up-attachments]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/index/attachments
[up-bench-index]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/index/blocks
[up-recipes]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/recipes
[up-scripts]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/scripts
[up-hk416d]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/data/guns/hk416d_data.json
[up-b93r]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/data/guns/b93r_data.json
[up-input]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/input
[up-shooter]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/entity/shooter
[up-bullet]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/entity/EntityKineticBullet.java
[up-render]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/event/FirstPersonRenderGunEvent.java
[up-third]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/animation/third
[up-hud]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/gui/overlay/GunHudOverlay.java
[up-refit]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/gui/GunRefitScreen.java
[up-props]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/resource/modifier
[up-scope]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/renderer/scope
[up-blocks]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/init/ModBlocks.java
[up-items]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/init/ModItems.java
[up-entities]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/init/ModEntities.java
[up-containers]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/init/ModContainer.java
[up-crafting]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/crafting
[up-box]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/item/AmmoBoxItem.java
[up-loot]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/loot
[up-advancement]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/advancement
[up-commands]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/command/sub
[up-item-state]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/api/item/nbt/GunItemDataAccessor.java
[up-packs]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/resource/GunPackLoader.java
[up-common]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/resource/CommonAssetsManager.java
[up-client]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/resource/ClientAssetsManager.java
[up-sync]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/resource/network/GunPackSync.java
[up-lua]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/api/client/animation/statemachine
[up-config]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/config
[up-compat]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/compat
[up-api]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/api
[port-guns]: ../common/src/main/java/io/github/minsuho/taczport/gun/GunType.java
[port-box]: ../common/src/main/java/io/github/minsuho/taczport/gun/IronAmmoBox.java
[port-recipes]: ../common/src/main/java/io/github/minsuho/taczport/gun/WorkbenchCrafting.java
[port-state]: ../common/src/main/java/io/github/minsuho/taczport/gun/GlockState.java
[port-window]: ../common/src/main/java/io/github/minsuho/taczport/gun/GlockActionWindow.java
[port-codec]: ../common/src/main/java/io/github/minsuho/taczport/protocol/GlockProtocol.java
[port-client]: ../fabric/src/main/java/io/github/minsuho/taczport/fabric/GlockClient.java
[port-single]: ../fabric/src/main/java/io/github/minsuho/taczport/fabric/GlockSingleplayer.java
[port-paper]: ../paper/src/main/java/io/github/minsuho/taczport/paper/GlockService.java
[port-items]: ../paper/src/main/java/io/github/minsuho/taczport/paper/GlockItems.java
[port-session]: ../fabric/src/main/java/io/github/minsuho/taczport/fabric/PortClient.java
[port-models]: ../fabric/src/main/java/io/github/minsuho/taczport/fabric/gunpack
[port-workbench]: ../paper/src/main/java/io/github/minsuho/taczport/paper/PaperWorkbench.java
[port-world-kind]: ../common/src/main/java/io/github/minsuho/taczport/protocol/WorkbenchKindVisual.java
[port-plugin]: ../paper/src/main/java/io/github/minsuho/taczport/paper/PortPlugin.java
[port-ci]: ../.github/workflows/build.yml
