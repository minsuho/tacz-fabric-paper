# TaCZ for Fabric & Paper 구현 체크리스트

2026-12-21 · [포팅판 2890c9c 기반](https://github.com/minsuho/tacz-fabric-paper/tree/2890c9c) · 기준 원작 TaCZ 1.2.0 hotfix / Forge 1.20.1 · 대상 Fabric 26.4 싱글 및 Paper 26.4

**기본팩 제작 목록은 총기 70종, 탄약 25종, 부착물 104종까지 연결됐다.** 실제 플레이에서 차이가 큰 부분은 손에 든 아이템, 크리에이티브 탄약, 전용 화면, 부착물 효과, 사격 판정과 애니메이션이다. 품목 수만으로 전체 이식률을 계산하지 않는다.

- `[x]`는 그 줄에 적은 범위의 구현 또는 검증을 확인했다는 뜻이다. 전체 장비에서 원작과 동일하다는 뜻은 아니다.
- `[ ] 구현`은 빠진 기능, `[ ] 보완`은 일부 구현된 기능의 남은 부분, `[ ] 검증`은 근거가 부족해 확인할 부분이다. 검증만 남은 기능을 미구현으로 세지 않는다.
- 본문은 작업 단위, 부록은 품목 단위다. 한 항목을 마치면 해당 줄만 체크하고 근거와 기준 커밋을 갱신한다.

**대조 범위** · [원작 입력·명령·설정 색인](#부록-원작-대조-색인)을 함께 확인했다. 모든 내부 분기·외부 팩·모드 조합을 전수 검증한 목록은 아니다.

## 기능별 집계

| 영역 | 완료 | 구현 필요 | 보완 | 검증 |
|---|---:|---:|---:|---:|
| [손에 든 아이템과 크리에이티브](#01-손에-든-아이템과-크리에이티브) | 12 | 1 | 0 | 2 |
| [HUD와 메뉴](#02-hud와-메뉴) | 13 | 5 | 5 | 1 |
| [총기 조작과 장전](#03-총기-조작과-장전) | 5 | 2 | 4 | 2 |
| [명중과 월드 판정](#04-명중과-월드-판정) | 3 | 0 | 2 | 7 |
| [부착물](#05-부착물) | 4 | 5 | 3 | 2 |
| [조준경과 화면 효과](#06-조준경과-화면-효과) | 4 | 3 | 2 | 3 |
| [모델·모션·소리](#07-모델모션소리) | 3 | 2 | 4 | 4 |
| [제작·보관·월드](#08-제작보관월드) | 3 | 5 | 2 | 2 |
| [팩·서버·도구](#09-팩서버도구) | 3 | 2 | 2 | 5 |
| [호환성과 출시 검증](#10-호환성과-출시-검증) | 5 | 0 | 0 | 7 |
| **합계** | **55** | **25** | **24** | **35** |

남은 84개 항목 중 35개는 검증 과제다. 부록의 199개 품목은 이 표에 중복 집계하지 않았다.

[부록으로 이동](#부록-기본팩-품목별-체크)

## 01 손에 든 아이템과 크리에이티브

- [x] 총기를 들면 지원하는 로컬 팩의 총기 모델을 표시한다. 3인칭에서는 왼손·오른손 주손 모두 총기 자세가 활성일 때 모델을 한 번 제출하고 보조 손 아이템을 숨긴다.
- [x] 인벤토리·핫바·제작 미리보기에서 지원 품목의 아이콘을 표시한다.
- [x] 총기에 장착된 부품의 모델을 표시한다. 기본 외형과 실물을 구분한다.
- [x] 낱탄의 기본 손 표시를 적용한다. 격리 JVM에서 공식 25종의 3D 19종·2D 6종 선택과 폴더·ZIP 폴백을 확인했다.
- [x] 미장착 부착물의 기본 손 표시를 적용한다. 격리 JVM에서 제작형 104종의 3D 외형 86종·2D 아이콘 18종을 확인했다.
- [ ] 검증 · 실제 GPU 화면에서 양손·보조 손, 총기 조준·장전·교체 때의 가림과 전환 시간, 바닥·액자·선반·진열의 월드 배치와 조명을 확인한다. 본인·관전자 좌우 주손의 제출과 3인칭 장착점 반전은 격리 JVM에서 확인했다. 포팅판은 3인칭에서 논리적 보조 손을 판단한다.
- [x] 공식 제작형 조준경 36종의 미장착 기본 외형을 격리 JVM과 CPU 투영으로 대조했다. EXP3·552·T2·1P87·Coyote·OKP-7·SRS-02·T1과 권총형 RMR·SRO·ACRO·DeltaPoint·FastFire·PK-06은 원본 접안면으로 발광 조준선을 자른다. APM4s·UH-1·FMP13은 단독으로 든 조준 진행도 0 상태에서 닫힌 렌즈를 유지한다. UH-1은 원본 깊이로 거리 칸 `--- m`을 제출하고, FMP13은 닫힌 렌즈와 둘레 표식에 발광을 적용한다. 양손·3인칭·월드·누락 대체를 격리 JVM과 CPU 투영으로 대조했다. [검증 범위](FEATURE-COVERAGE.ko.md#단독-탄약과-부착물-표시)
  - Scout·MK4ERT·Contender는 단독 1인칭에서 닫힌 접안면에 원작 기본 확장을 적용한다. Scout·MK4ERT는 전면 대물렌즈에 발광을 적용하며, Scout의 저장 배율은 단독 표시를 바꾸지 않는다. 양손·팩 누락 및 장착 회귀는 격리 JVM과 CPU 투영으로 대조했다.
  - 세 조준경의 단독 1인칭은 원작과 같은 뒷면 제거를 적용한다. 기존 색상·알파 차이 121점은 고정 Forge 정점을 채집해 CPU 픽셀 경계·깊이 정밀도를 공통으로 적용했을 때 같은 좌표에서 일치했다. 주변 자세의 뒷면 노출은 별도로 재현했다. 실제 GPU 화면 확인은 남아 있다.
  - TA31·C79·QMK152의 단독 1인칭은 닫힌 접안면과 원작의 확장·뒷면 제거를 적용한다. C79는 접안면 안에 겹치는 몸체를 가리며, TA31의 외부 표식과 QMK152의 대물렌즈는 발광한다. 직전 Scout·MK4ERT·Contender 잔여 129점은 공통 CPU 경계·깊이 규칙에서 일치했다. 실제 GPU 합성은 미검증이다.
  - Retro·M1866·Springfield 1873의 단독 1인칭에도 닫힌 접안면과 뒷면 제거를 적용한다. M1866·Springfield 1873의 대물렌즈 발광을 포함해 양손 108개 CPU 표본을 확인했다. PSO-1은 SVD 내장품으로 폴더·ZIP의 장착 표시와 단독 아이템 거절을 확인했다. TA31·C79·QMK152의 직전 166점 중 공통 경계·깊이 규칙에서 165점이 일치했고 TA31 1점은 래스터 정밀도에 따라 달라졌다. 실제 GPU 합성은 미검증이다.
  - 98k·MK5HD·XL50을 단독으로 들 때 닫힌 확대 접안면과 뒷면 제거를 적용한다. MK5HD는 발광 대물렌즈, 별도 보조 조준부와 고정 `AMMO` 표식을 그린다. 저장 배율은 단독 외형에 영향을 주지 않고, XL50 거리계는 단독 상태에 표시되지 않는다. 실제 GPU 화면과 XL50 열화상 합성은 미검증 범위다.
  - 미장착 ELCAN·HAMR·LPVO·Vudu에 닫힌 확대 접안면과 뒷면 제거를 적용한다. HAMR의 발광 대물렌즈와 HAMR·Vudu의 보조 조준점을 별도로 표시한다. 두 손과 폴더·ZIP을 확인했고, MK5HD의 `AMMO` 설정은 다른 조준경의 모델 로딩에 사용하지 않는다. 실제 GPU 화면은 미검증이다.
  - 미장착 AMG 10·XM157·REAP-IR에 닫힌 확대 접안면과 뒷면 제거를 적용한다. AMG 10의 상단 조준점과 XM157 대물렌즈의 발광을 확인했다. 인덱스에만 있는 기본 부품·변형 11종은 제작형 집계에서 제외했다.
  - XM157의 `--- M`, MK5HD의 `AMMO`, 대조군 UH-1의 `--- m`을 양손·접안부와 대물부 방향의 240개 CPU 자세에서 비교했다. 양쪽 글리프 정렬·알파와 최종 가시성이 일치했다. 정상 뒷면 제거와 깊이·접안면 마스크를 반영하면 세 글자 모두 검사 자세에서 완전히 가려졌다. 폴더·ZIP의 글리프 제출은 240쌍에서 일치했다.
- [ ] 검증 · 공식 제작형 조준경의 미장착 렌즈·조준선·글리프와 최종 가림을 실제 GPU 화면에서 확인한다.
- [x] 공식 제작형 조준경 36종의 미장착 특수 효과 적용 범위를 고정 Forge 호출과 팩 정의로 대조했다. 비확대 조준점 14종과 복합형 보조 조준점 4종은 일반 미장착 1인칭에도 제출된다. 확대 접안면 22종은 조준 진행도 0에서 닫힌다. Forge의 렌즈 장면 합성에는 조준 진행도와 GPU 조건이 필요하다. 열화상·탄착 예측은 06에서 별도로 추적한다.
  - 미장착 3인칭 손에서 최대 밝기가 빠졌던 10종의 대물렌즈·몸체·접안부 표식을 복원했다. 36종의 양손 1·3인칭 및 바닥·액자를 폴더·ZIP에서 비교한 432쌍 중 40쌍에서 의도한 발광만 달라졌다. 실제 GPU 합성은 위 검증 항목에 남겼다.
  - FMP13의 최초 3인칭, 1→3→1인칭, 장착·해제, 두 플레이어 교차 순서를 격리 JVM에서 대조했다. 고정 Forge는 1인칭 처리 뒤 공유 모델의 접안면이 숨겨진 채 남아 이어지는 3인칭의 유효 발광 정점이 12개에서 8개로 줄었다. Fabric은 같은 팩 자원을 쓰는 양손·두 플레이어의 미장착 렌더에서 접안면과 발광 정점 12개를 유지했다. 장착 조준의 깊이 면·조준점 및 해제 뒤 제출도 확인했다. 실제 GPU 화면은 미검증이다.
- [x] 바닥에 떨어진 탄약·부품, 액자·선반·진열 엔티티의 기본 단독 외형을 표시한다. 고정 원작의 바닥·고정 자세와 Fabric 렌더 제출을 비교하고, 기본팩 129종의 월드 2,064표본 및 좌우 손 2,064표본을 격리 JVM에서 확인했다. 폴더·ZIP, Paper와 Fabric의 아이템 표식, 일반·개명품, 제작 미리보기와 팩 누락 대체 표시를 대조했다. [표시 지원 범위](FEATURE-COVERAGE.ko.md#단독-탄약과-부착물-표시)
- [x] 관리자 지급형 탄종 지정 탄약함을 지원한다. 낱탄으로 처음 지정하고 관리자 명령으로 변경하거나 초기화한다. 격리 Paper와 Fabric 싱글의 컨테이너 클릭 처리에서 5.56과 12g의 최초 지정 각 1회 및 표본·함 보존을 확인했다. 같은 클릭을 다시 처리해도 추가 지정은 없었다. [지급과 사용](CREATIVE-AMMO-BOX.ko.md)
- [x] 관리자 지급형 전 탄종 공용 탄약함을 지원한다. 지원하는 총기의 장전과 직접 급탄에 사용하며 본인 HUD는 무한 예비탄을 표시한다.
- [x] 원작의 크리에이티브 사격 소비 설정과 대표 보충 규칙을 대조했다. Forge는 기본 `true`일 때 일반 발사의 장탄을 차감하고 `false`일 때 차감 단계를 건너뛴다. 두 설정에서 크리에이티브의 일반 장전과 인벤토리 직접 급탄은 함 없이도 보충되며, M1014의 첫 약실 급탄은 실재고를 확인하는 별도 Lua 경로를 탄다. 포팅판은 D-238에 따라 모드와 무관하게 맞는 함을 소지했을 때만 무한 급탄을 허용한다. 두 환경의 56개씩은 현재 JAR의 격리 경로로 확인했고 실제 재접속은 기존 근거, GPU HUD는 미검증으로 구분했다. [대조 결과](CREATIVE-AMMO-BOX.ko.md#고정-forge-설정-대조)
- [ ] 구현 · 크리에이티브 전용 목록과 건팩 사이드바, 팩별 필터·페이지 이동을 지원한다.
- [x] 격리 Paper 26.4 실접속과 Fabric 26.4 싱글 내장 서버에서 관리자 지급·거절, 생존 전환, 두 급탄 순서의 저장·재접속과 실물 반환을 확인했다. 구형 Fabric은 무한 예비탄 상태를 받고 연결을 유지했다. [검증 범위](CREATIVE-AMMO-BOX.ko.md#검증)

## 02 HUD와 메뉴

- [x] 본인 HUD에 탄창과 약실을 합친 장탄 수, 기존 장착 탄창 용량, 예비탄, 모드, 조준·장전, 지원 장비 발열을 표시한다. 개방 노리쇠는 약실을 더하지 않고, Minigun은 인벤토리에서 바로 쓰는 수량만 표시한다. 유한 예비탄 표시는 원작처럼 최대 9,999발이다. 지정형·공용 크리에이티브 탄약함 소지에 따른 무한 표시는 D-238·239의 `∞`를 유지한다. 장비 해제·관전·상태 불일치 시 숨긴다.
  - 고정 팩 70종은 모두 숫자 표시이며 장전 자체의 무한 옵션은 꺼져 있다. 한영·320/854px·강제 유니코드와 큰 글꼴의 HUD CPU 108쌍과 숨김 54쌍, 기존 재로드 208쌍을 대조했다. 10,000발은 수신 경계 시험 입력이며 실제 GPU 화면은 미확인이다.
- [x] 한·영 상태 문구와 팩 이름을 적용한다. 제작 기본 ID만 선택 언어 → 영어 → 기존 이름 순으로 표시한다. 사용자 지정 이름은 보존한다.
- [x] 충분한 공간에 이름과 정보가 한 줄로 들어가면 원작과 같은 우하단을 우선한다. 긴 이름은 줄이고, 정보와 이름 글자를 함께 넣을 수 없으면 이름과 정보를 여러 줄로 나눈다. 글리프와 그림자의 실제 경계를 기준으로 이미 제출된 바닐라 HUD와의 겹침을 피한다.
- [x] 공식 총기 70종의 제작 기본명과 사용자 이름, 한영 전환, 폴더·ZIP·표시 팩 누락을 검증했다. 320·480·854px와 유효 GUI 1·2배, 26.4 기본 글꼴 및 광폭 비트맵 리소스팩을 대조한 격리 CPU 37,800쌍에서 화면 밖 표시 9,608→0, 바닐라 HUD 교차 22→0을 확인했다. 유한·무한 예비탄, 장전·조준·발열·사격 모드와 저장된 이름을 확인했다.
- [x] Minecraft 26.4 강제 유니코드 옵션의 실제 글꼴 공급자 선택과 12·16px 비트맵 리소스팩을 격리 JVM에서 대조했다. 여러 줄은 글리프와 그림자의 높이로 간격을 정하고, 원래 크기의 여러 줄을 빈 영역에 놓을 수 없을 때만 글꼴을 기본 HUD 줄 높이에 맞춘다. 공식 총기 70종·한영·기본명/개명·GUI 배율을 포함한 CPU 62,720쌍에서 줄 간 겹침 9,666→0, 바닐라 HUD 교차 1,106→0, 화면 밖 표시 0을 확인했다. 정상 53,054쌍의 문구와 좌표는 같았다.
- [x] 격리된 동일 클라이언트에서 26.4 리소스 재로드 관리자가 글꼴·언어와 포팅판 표시 팩 리스너를 적용하는 경로를 검증했다. 강제 유니코드 켜기·끄기, 한영 전환, 12·16px 글꼴 팩 적용·교체·해제와 같은 팩 재로드 뒤 대표 4종의 프레임 208쌍이 동일 설정의 초기 로드와 일치했다. 화면 밖 표시·겹침·후속 HUD 좌표 변형은 없었다.
  - 표시 팩 색인은 백그라운드에서 읽어 리소스 재로드가 끝나기 전에 교체한다. 색인을 지연시킨 격리 CPU 시험에서 로딩 화면이 걷힌 첫 프레임의 내부 ID 표시가 M249 9건·MK23 8건에서 0건으로 줄었다. 연속 재로드는 최신 결과를 적용하며, 팩 제거·손상 때는 기존 아이템 이름, 요청한 언어만 없을 때는 영어를 사용한다. 사용자 지정 이름과 저장 형식을 보존한다.
- [ ] 검증 · 실제 GPU 화면과 옵션 화면에서 재로드 전환, 장비명·탄수·모드와 바닐라 또는 다른 모드 HUD의 겹침을 확인한다. 다른 배포 리소스팩 글꼴도 대조한다.
- [x] M249·HK Mk23 제작품의 모루 이름과 저장 데이터를 대조했다. 격리 Paper 서버와 Fabric 싱글 JVM의 실제 제작 결과 생성기·모루 로직을 각각 16개 표본으로 확인했다. 제작품에 같은 ID를 바로 입력하면 새 결과가 없고, 개명 또는 초기화 후 그 ID를 다시 입력하면 제작품과 전체 저장 데이터가 같다. 이 이력을 구분하려면 출처를 새로 저장해야 하므로 기존 판정을 적용한다. 동일 문자라도 서식 또는 구성 요소가 다르면 HUD가 사용자 이름의 문자를 표시한다. 이름을 초기화한 총기는 본인 HUD에서 공식 팩 이름을 복구한다. 직접 ‘종이’ 또는 ‘Paper’로 개명한 이름은 유지한다. 해당 팩 이름을 찾을 수 없으면 기존 아이템 이름으로 대체한다. 두 환경의 저장품을 한영·320/854px로 대조한 Fabric HUD CPU 128개 중 초기화 32개가 공식 이름을 표시했고 다른 96개는 같았다. 명시적 개명, 일반 종이, 팩·언어 재로드도 격리 CPU로 확인했다. 메뉴 실입력과 GPU 화면은 미확인이다.
- [x] 본인 HUD에서 공식 팩의 총기 그림과 승인된 사격 모드 그림을 표시한다. 고정 Forge HUD는 탄종 그림 없이 수량을 그리므로 포팅판은 공식 탄종 슬롯 그림을 사용한다. 기본팩 70종은 빈 상태 그림을 따로 참조하지 않아 빈 총기·과열 잠금에 붉은 표시를 사용한다. 사용자 팩에서 빈 상태 그림을 제공하면 우선 사용한다. 기존 텍스트 위 빈 공간을 사용하며 자원이 없거나 손상되면 나머지 그림과 텍스트를 표시한다. 폴더·ZIP의 70종과 모드 승인·재로드·누락 및 복원, 한영·큰 글꼴·좁은 폭·숨김을 격리 CPU로 대조했다. 원본 자산은 동봉하지 않으며 GPU 화면은 미확인이다.
- [x] 고정 Forge가 등록한 수치 막대는 Minigun 발열 막대다. 별도의 장전·조준 진행 막대는 확인되지 않았다. 조준점 아래의 발열 막대는 원작 프레임의 너비·색 전환과 과열 적·황 점멸을 사용한다. 잠금 중에는 냉각 중에도 막대 바로 아래에 한영 과열 경고를 표시하며 원작처럼 GUI 10틱마다 빨강과 노랑을 교대한다. 큰 글꼴의 실제 글리프가 막대를 침범하면 필요한 만큼 아래에 놓는다. 막대와 경고를 겹침 없이 표시할 공간이 없으면 기존 총기 상태 줄이 과열을 계속 알린다. 로컬 프레임 PNG가 없어도 기본 테두리와 같은 경고 규칙을 사용한다. 좁은 폭 및 큰 글꼴에서 표시가 이미 제출된 바닐라 HUD와 교차하면 배치를 조정한다. 총기 HUD는 넓은 한 줄에서 우하단, 좁은 폭에서는 기존 가독성 배치를 사용한다. 색 함수는 고정 JAR에서 실행했고 배치는 CPU 검증이다.
- [x] 로컬 표시 정의가 `ammo_count_style: percent`이고 장착품의 탄창 용량을 확인할 수 있으면 본인 HUD의 장탄을 백분율로 표시한다. 약실이 있는 장비는 장탄에 약실을 더하고, 장착 탄창 용량만 분모로 쓴다. 예를 들어 용량 24발에 약실까지 25발이면 `104%`다. 장착 탄창의 용량 표식, 장비별 고정 용량 또는 기존 장착품의 버전 1 규칙에서 용량을 확인하며 확인할 수 없는 경우 숫자를 표시한다. 인벤토리 직접 급탄도 기존 숫자·무한 표시를 사용한다. 별도 폴더·ZIP 시험팩으로 빈 상태, 약실, 기본과 확장 용량, 표시 정의 누락·손상·복구를 CPU 대조했다. 고정 기본팩 70종은 숫자를 유지했다. 실제 외부 배포 팩 및 GPU 화면은 미확인이다.
- [ ] 보완 · 원작 총기 정의의 `reload.infinite`는 장전 시 탄약을 소비하지 않는 서버 측 기능과 연결된다. 포팅판은 이 옵션을 지원하지 않는다. D-238·239에 따른 탄약함 소지 및 서버의 무한 예비탄 상태에서만 HUD에 `∞`를 표시한다. 시험팩에서 로컬 플래그만 설정된 유한·빈 예비탄과 서버가 승인한 무한 예비탄을 구분하는 것을 확인했다.
- [x] 본인 1인칭에서 인식한 총기의 일반 조준점은 로컬 팩에 있는 원작 기본 `DOT_1`을 사용한다. 장전과 개조 중, 또는 조준 진행도 90%를 넘으면 숨긴다. 팩의 `show_crosshair` 예외를 적용하며 실물 조준기를 장착한 SPAS-12는 완전 조준에서 숨긴다. 일반 아이템·관전·3인칭은 바닐라 규칙을 따르고 HUD를 숨기면 조준점도 숨긴다. 기본 점 자원이 없거나 손상되면 원래 보이는 조건에서 바닐라 조준점을 사용한다. 폴더·ZIP, 장비 전환, Minigun 과열, 누락·손상·재로드를 격리 JVM에서 확인했다. GPU 화면과 Forge 대비 전환 시간은 미확인이다.
- [ ] 보완 · 원작의 다른 조준점 선택·총기 살펴보기·외부 카메라 연동과 명중·헤드샷·처치 피드백, 피해량·처치 집계 및 상호작용 안내를 확인한다.
- [x] 통 기반 제작대에서 우클릭으로 품목 순환, 좌클릭으로 제작한다. 부착물 104종의 결과·개수·이름과 폴더·ZIP 아이콘을 대조했다.
- [ ] 구현 · 원작 제작 전용 화면의 분류·페이지·팩 필터·들고 있는 총기 필터·자동 선택을 지원한다.
- [ ] 보완 · 전용 화면에 선택품 미리보기, 재료별 보유량·부족량, 제작 가능 상태를 표시한다.
- [x] 개조 키로 기존 슬롯 메뉴를 열고 장착·교체·분리한다. 기존 5칸과 레이저 지원 9칸 창을 구분한다. 9칸 창의 실제 부품 칸은 6개다.
- [ ] 구현 · 원작 개조 전용 화면의 3D 미리보기, 장착점과 호환 후보, 가상 선택지, 어댑터 전환, 교체 전후 능력치 비교를 지원한다.
- [ ] 보완 · 인벤토리·제작대·호버에서 총기명·탄종·부품명과 세부 설명의 번역, 표시 숨김과 누락 시 대체 표시를 대조한다. 본인 HUD 이름 보정은 저장된 아이템명을 바꾸지 않는다.
- [ ] 구현 · 원작 설정 화면과 팩 로딩 진행 화면, 건팩 폴더 열기를 지원한다.
- [ ] 구현 · 진열장 잠금·해제 안내와 조준한 진열장·걸이판의 선택 영역을 표시한다.
- [ ] 구현 · 총기 레벨 상승 알림과 개조·표적 명중 진척도 알림의 발생 조건을 연결한다.
- [ ] 보완 · 호버의 전체 ID 표시 옵션, 처치 표시 유지 시간과 피해량 초기화 시간을 개별 설정으로 확인한다.

## 03 총기 조작과 장전

- [x] 장비 선택·교체, 조준, 발사, 장전, 모드 변경, 개조, 지원 조준경 배율 전환을 연결했다. 기본 키는 장전 R, 모드 G, 개조 Z, 배율 V다.
- [x] 지원 장비별 단발·연사·점사, 점사 중 실제 처리한 발의 차감과 모드 저장을 구현했다.
- [x] 빈 탄창·잔탄 장전, 급탄 전후 정산과 취소, 슬롯 변경·재접속 시 상태 보존을 대표 경로에서 확인했다.
- [x] Kar98 클립·개별 삽입과 볼트, M870 개별 장전과 별도 순환, M1014 한 발 삽입, 리볼버·단발 장비별 장전 경로를 구현했다.
- [x] Taurus 500 등 충전식 입력, Minigun 인벤토리 직접 급탄·발열·냉각·과열 잠금, M320·RPG7 단발 장전을 연결했다.
- [ ] 보완 · M1014의 원작 두 발 삽입 분기와 Kar98 빈 클립 장전 취소 시점 차이를 원작과 맞출지 결정한다.
- [ ] 구현 · 수동 탄약 빼기, 총기 검사, 원작 전용 상호작용 키와 근접 공격을 지원한다. 부품 교체 때 탄약 반환은 이미 별도 처리한다.
- [ ] 보완 · 엎드리기·포복, 질주·웅크림·점프 중 조준과 사격 제한, 이동 속도와 자세 전환을 대조한다.
- [ ] 보완 · 자동 장전, 누르고 조준·토글 조준, 포복 키 설정과 동작 중 입력 우선순위를 맞춘다.
- [ ] 검증 · 70종별 장착·해제 지연, 발사 간격, 장전 중단·재개, 마지막 탄·약실·슬라이드·볼트, 연속 입력과 지연 승인까지 한 표로 비교한다.
- [ ] 구현 · 부활 시 자동 장전 설정을 적용한다. 생존의 재고 차감과 크리에이티브 보충, 연료형 장비 분기를 구분한다.
- [ ] 검증 · 총기 사용 중 기본 블록·엔티티 상호작용을 막거나 허용하는 목록, 단축바 전환과 사용 키 충돌을 확인한다.
- [ ] 보완 · 총기 없이 포복할 수 있는 조건과 포복 중 상하 시야 한도를 서버 설정에 맞춘다.

## 04 명중과 월드 판정

- [x] 서버에서 기본 명중·피해·엄폐와 탄약 소비를 처리한다. 블록 표면의 기본 탄착 표시가 있다.
- [x] 12게이지 지원 장비에서 한 발 차감과 여러 산탄의 명중을 구분한다.
- [x] M320·RPG7에 월드별 투사체·충돌·폭발 처리를 연결했다. M320은 블록을 보존하며 RPG7은 월드 규칙과 서버 보호를 따른다.
- [ ] 보완 · 일반탄의 기존 즉시 판정과 원작 발사체 이동, 사거리·시간·낙차·산포·거리별 피해 차이를 장비별로 대조한다.
- [ ] 보완 · 관통·재질별 반응, 헤드샷·방어구·피해 배율, 피격 반응과 피해 원인 처리를 원작 규칙에 맞춘다.
- [ ] 검증 · 유리·물·엄폐 경계, 움직이는 대상, 탑승·관전, PvP 허용 여부, 보호 구역과 청크 경계에서 중복 피해나 강제 로딩을 확인한다.
- [ ] 검증 · 사수·관전자·피격자 사이의 발사 시점과 실제 명중, 탄착·소리·피해 표시를 같은 장면으로 비교한다.
- [ ] 검증 · 서버의 발사 시각 동기화와 지연·재발사 간격 검사, 피격 영역의 과거 위치 보정과 기록 시간 한도를 비교한다.
- [ ] 검증 · 공중 비조준 사격의 산포 규칙, 공통 탄속·피해·방어 무시·헤드샷 배율과 대상별 머리 판정 영역을 대조한다.
- [ ] 검증 · 팀 피해 규칙과 피해 제외 대상 목록을 구분하고 예외 설정의 적용 순서를 확인한다.
- [ ] 검증 · 탄착 시 종 울림과 유리 파괴, 통과·파괴 대상 목록, 블록 경도와 블록·엔티티 발화 조건을 확인한다.
- [ ] 검증 · 폭발의 블록 파괴·발화·밀치기 설정과 관전자에게 보이는 거리, 블록 탄착 효과 전송 범위를 확인한다.

## 05 부착물

- [x] 제작형 104종의 결과 ID·수량과 직접 장착 2,552조합이 고정 팩과 일치한다. 직접 장착 가능한 제작 부품이 있는 장비는 66종이다.
- [x] 실물 교환·회수 시 원본 이름·설명·태그를 보존한다. 동봉 실물과 가상 기본 외형을 구분하고 빈 슬롯에서 아이템이 복제되지 않게 한다.
- [x] 재료·공간 부족, 중복·만료 요청, 비호환 거절 및 팩 누락·복구를 시험했다.
- [x] 확장 탄창의 용량과 지원 장비별 장전 시간·클립을 적용했다. 탄약 개조품은 확장 탄창과 한 칸을 공유하며 교체 시 탄창 속 탄만 돌려주고 약실은 유지한다.
- [ ] 구현 · FMJ·HP·I·HE·Slug·Overpressure Recoil 6종의 개별 게임 효과와 해제 시 원상 복귀를 적용한다.
- [ ] 보완 · 개머리판·손잡이·총구·기타 부품별 반동, 조준 시간, 무게, 이동·산포 등 속성 계산과 장비별 재정의·중첩 규칙을 적용한다.
- [ ] 구현 · 소음 억제와 전용 발사음, 부품에 따른 섬광·연기 변경을 적용한다.
- [ ] 구현 · 6H3·M9 총검의 근접 동작과 판정을 연결한다. 실물 장착·회수는 완료됐다.
- [ ] 구현 · 레이저 5종과 Ranger의 광선·표적점·점등·색상·조작 및 관전자 표시를 연결한다.
- [ ] 검증 · 원작 양각대의 적용 장비·작동 조건과 포팅 범위를 확인한다.
- [ ] 구현 · 슬롯 어댑터 6종의 선택과 장착 조건을 지원한다. 원작 선택 시 허용 941조합 중 343개가 직접 장착과 겹치지 않는다.
- [ ] 보완 · OEM·가상 부품 선택과 잠금, 외형 변형 및 Variant 저장을 지원한다. ACRO·DeltaPoint·FastFire·PK-06 소총형 4종은 별도 변형이다.
- [ ] 검증 · 원작 전체 직접 허용 2,856조합 중 제작형 외 304조합을 가상·내장·변형·숨김 기준으로 대조한다. 전부 생존 제작 대상으로 간주하지 않는다.
- [ ] 보완 · 레이저의 거리별 감쇠와 색상 선택의 서버 반영·재접속·타인 표시를 각각 확인한다.

## 06 조준경과 화면 효과

- [x] 제작형 광학 부품 36종의 거래·저장과 기본 조준 표시를 연결했다. AUG·P90 내장과 SVD 기본 PSO-1, M107 등 동봉 Contender를 구분한다.
- [x] Scout·MK5HD·XL50·ELCAN·HAMR·LPVO·Vudu·AMG 10·XM157 등 지원 모델의 배율을 실물별로 저장한다. 교환·이동·재접속 후 배율을 복원한다.
- [x] UH-1 탄수·거리, XL50·XM157 거리 표시를 연결했다. 2틱 주기와 미로드 경계 처리를 검사했다.
- [x] 지원 조준기의 접안부 경계·앞 테두리 가림, 선택한 보기와 조준선, 98k·P90 보행 및 AUG 반동 일부를 보정했다.
- [ ] 보완 · 원작 렌즈 전용 장면 합성, 스텐실·깊이·가장자리, 이중 렌즈와 보조 조준기의 화면 처리를 맞춘다.
- [ ] 구현 · FMP13·XL50·REAP-IR의 열화상과 전용 후처리를 적용한다. 엄폐된 대상이 노출되지 않는지 확인한다.
- [ ] 구현 · XM157 탄착 예측 표식을 거리계와 구분해 구현한다.
- [ ] 검증 · AUG 조준 해제 866.667ms 표본과 다른 확대경의 해제 시차를 실제 프레임에서 확인한다. 제출 종료와 테두리 가림을 따로 본다.
- [ ] 검증 · P90 이동 시 수평 잔차, 조준경별 CPU 경계 픽셀, 좌우 주손, 시야각과 화면 흔들림 전환을 실제 GPU에서 대조한다.
- [ ] 검증 · 물리 배율 키, 빠른 교환과 지연 요청, 이전 클라이언트의 표시와 서버 저장이 서로 맞는지 확인한다.
- [ ] 구현 · 조준 배율별 마우스 감도와 화면 거리 계수를 적용한다. 배율과 시야각만 변경되는 경우와 구분한다.
- [ ] 보완 · 접안부 확장 설정의 켜짐·꺼짐과 크기 변경, 이동 시 시야각 변화와 피격 흔들림 설정을 대조한다.

## 07 모델·모션·소리

- [x] 기본팩 모델·텍스처·애니메이션과 일부 로컬 음원을 읽고 누락 시 대체 표시 또는 기본음을 사용한다.
- [x] 본인의 팔·소매와 조준, 발사·장전 클립, 관전자 파지와 일부 장전·발사 동작을 연결했다.
- [x] 대표 장비의 1인칭 탄피·본인과 관전자 총구 섬광, 사격·장전 소리와 취소 처리를 확인했다.
- [ ] 보완 · 장비별 팔·손 접점, 기본·슬림 스킨, 좌우 주손과 보조 손, 총기 전환·검사·근접 모션을 맞춘다.
- [ ] 구현 · 발사 시 플레이어의 실제 시점과 조준 방향에 총기별 수직·수평 반동을 적용하고, 연사 중 누적과 발사 후 복귀를 구현한다. 현재 총기와 팔의 반동 애니메이션만으로는 조준 방향이 바뀌지 않는다.
- [ ] 보완 · 이동·사격·장전·순환 동시 재생, 손 카메라·관절 제약·월드 카메라 반동의 혼합을 장비별로 대조한다.
- [ ] 보완 · 관전자의 조준·자세·재장전·부품 교체, 탄피 배출 방향과 수명, 섬광·연기·예광·탄흔·피격 입자의 적용 범위를 넓힌다.
- [ ] 보완 · 근거리와 원거리 총성 혼합, 실내외·감쇠·연속음·재장전 중단·볼트음과 부품별 음향을 대조한다.
- [ ] 검증 · 실제 사수·관전자 각각의 녹화와 녹음으로 지연·중복·누락을 확인한다. 소리 이벤트 로그만으로 청감을 판정하지 않는다.
- [ ] 구현 · 총성에 대한 중립·적대 몹의 반응과 각 반응 거리 설정을 연결한다.
- [ ] 검증 · 일반·소음·기타 총기음과 표적의 전달 거리, 피격음·일반음·고빈도 음원의 동시 재생 한도와 1인칭 모션 음원 추적을 확인한다.
- [ ] 검증 · 탄흔 수명·사라지는 시점, 기본·추가 피격 입자와 거리, 사수 예광 표시, 총구 연기 설정을 대조한다.
- [ ] 검증 · 원거리 모델 단순화, 3인칭 보조 손·단축바 총기 표시, 진열물 반투명 처리와 정적 모델 캐시를 대조한다.

## 08 제작·보관·월드

- [x] 총기·탄약·부착물 제작대 3종의 통 기반 설치·월드 모델·회수·재설치·재시작을 시험했다.
- [x] 기본팩 총기 70종과 탄약 25종을 제작 목록에 연결했다. 실사용 탄종 23종은 대표 장비 장전 차감을 확인했다.
- [x] 철 탄약함에 단일 탄종을 넣고 회수한다. 낱탄과 함을 합산해 예비탄을 표시하고 슬롯 순서로 공급한다.
- [ ] 보완 · 원작 다중 블록 제작대의 크기·배치·파괴·상호작용과 외부 제작대 등록을 지원한다.
- [ ] 구현 · 금·다이아몬드 탄약함과 강화 경로, 철·금·다이아몬드 보관 블록 및 전용 화면을 지원한다.
- [ ] 검증 · 내용물이 있는 탄약함을 재료로 쓸 때 원작과 비교한다. 현재 탄약 제작대는 빈 철 함만 소비한다.
- [ ] 구현 · 고정 표적·표적 광산 수레의 설치, 이동과 피격·점수 표시를 지원한다.
- [ ] 구현 · 조각상, 일반·발광 총기 걸이판, 진열 케이스의 보관·렌더·회수와 저장을 지원한다.
- [ ] 보완 · Blood Strike 그림 2종(ETHAN·STRIKER)의 획득·표시와 기타 레시피 해석 실패를 구분한다. 현행 서버의 `tacz:misc/blood_strike_1`은 문자열 ID 검사에서 제외됐다. 출력 유형과 적용 대상을 먼저 확인한다.
- [ ] 구현 · 원작 전리품 주입, 진척도 트리거, 장비별 경험치와 성장 기능을 대조해 반영한다.
- [ ] 구현 · 진열장 잠금·해제와 보관품 접근 권한, 걸이판에 놓을 수 있는 아이템의 허용·제외 규칙을 지원한다.
- [ ] 검증 · 탄약함 중첩 한도와 설치·보관·회수 때의 수량, 제작대 레시피 필터를 서버 설정과 대조한다.

## 09 팩·서버·도구

- [x] 로컬 기본팩 폴더와 지원 ZIP·JAR, Paper 서버팩과 싱글 월드 팩을 읽는다. 팩 누락·복구와 중복 색인 처리를 대표 경로에서 검증했다.
- [x] Fabric 클라이언트와 Paper의 버전·선택 채널 확인, 싱글 내장 서버 경로, 장비 ID·탄약·모드·부품 저장과 재접속을 확인했다.
- [x] Paper 상태·검사·개발용 지급 명령과 개조 명령을 제공한다.
- [ ] 보완 · 외부 건팩의 임의 ID, 레시피·태그·재료, 리소스 충돌·우선순위와 사용자 정의 장비를 지원한다.
- [ ] 구현 · 원작 게임 동작용 Lua와 애니메이션 Lua, 설정 반영·재로딩과 오류 격리를 지원한다. 현재 지정 동작과 클립 재생은 별도 구현이다.
- [ ] 보완 · 서버와 클라이언트의 팩 버전·데이터 일치, 동기화 진행·실패 안내, 재접속·서버 이동 시 갱신을 확인한다.
- [ ] 구현 · 설정·팩 목록·리로드·변환·덮어쓰기·부품 잠금·시험탄·툴팁 숨김·디버그·걸이판 부하 시험 등 원작 관리 명령과 권한을 대조한다.
- [ ] 검증 · 원작 설정별 기본값, 저장 위치와 서버별 적용 범위를 대조한다. 사용자 화면 설정과 서버 판정 설정을 분리한다.
- [ ] 검증 · 모드별 지원표를 만든다. JEI·KubeJS·Cloth Config, Oculus·OptiFine, Shoulder Surfing·PlayerAnimator·Controllable, Carry On·Accelerated Rendering과 대상 플랫폼의 대체 연동을 구분한다.
- [ ] 검증 · 타 모드의 총기 이벤트·API 사용, 충돌 시 기능 비활성화와 원인 안내를 확인한다.
- [ ] 검증 · 클라이언트 팩 다운로드 주소 설정, 최초 접속과 팩 갱신 실패 시 안내·재시도 및 서버별 데이터 격리를 확인한다.
- [ ] 검증 · 기본팩 디버그 설정과 지연 로딩, 자원 새로고침 시 캐시 해제·번역명 갱신을 확인한다.

## 10 호환성과 출시 검증

- [x] Paper 26.4 비운영자 생존과 Fabric 26.4 싱글에서 단계별 거래·저장 시험을 진행했다. 104종은 여러 단계의 누적 근거다.
- [x] 동일 Paper 플러그인으로 Java 21·Paper 1.21.4 로드와 PDC 왕복을 시험했다. 1.21.4 클라이언트 지원을 의미하지 않는다.
- [x] Velocity 아래 두 Paper 서버 사이에서 시험용 인벤토리 어댑터로 Glock 17 이동·상태 초기화를 확인했다.
- [x] 일부 구형 Fabric의 접속, 기존 슬롯 창, 서버 저장 보존을 확인했다. 확장 용량 표시와 모션 지원은 버전별로 다르다.
- [x] 기준 커밋에서 공용 테스트 212개 및 [GitHub 빌드와 Java 21 호환 검사](https://github.com/minsuho/tacz-fabric-paper/actions/runs/50543344058)가 통과했다.
- [ ] 검증 · 같은 최종 설치본으로 싱글·Paper·Velocity 전환, 팩 불일치, 장전·격발·부품 교체 직후 접속 종료와 중복 정산을 재시험한다.
- [ ] 검증 · 실제 인벤토리 연동 플러그인과 부품별 데이터 보존, 서버 전환 후 남는 소리·표시·요청을 확인한다.
- [ ] 검증 · LAN 손님의 전투·제작·관전자 범위를 확인한다. Fabric 전용 서버는 현행 클라이언트 패키지의 검증 범위 밖이다.
- [ ] 검증 · Vulkan과 OpenGL에서 같은 입력·구도·시간으로 실제 원작과 포팅판의 사수·관전자 영상을 비교한다. 기존 일부 캡처와 최신 CPU 검사를 구분한다.
- [ ] 검증 · 실제 키와 마우스로 발사·장전·조준·개조·배율·숨김·화면 전환을 확인한다. 최신 HUD의 실제 글리프와 화면 합성은 미확인이다.
- [ ] 검증 · 다인전·연속 사격·대량 진열·팩 재로딩 때 서버 틱, 클라이언트 프레임, 메모리·텍스처 해제와 네트워크 부하를 측정한다.
- [ ] 검증 · 배포 직전 설치용 JAR, 신규 설치와 업데이트, 제거·복구, 출처·라이선스·비공식 안내, 지원표와 알려진 문제를 최종 확인한다. 개발 브랜치의 빌드 성공과 설치용 릴리스는 구분한다.

**범위 밖** · 원작 수정 에셋 재배포, 모든 Minecraft 버전 지원, Forge 애드온 JAR의 범용 실행은 현재 목표에 포함하지 않는다.

## 부록 기본팩 품목별 체크

아래 체크는 **제작 목록과 직접 장착 집계**에만 적용한다. 명칭은 고정 팩의 한국어 이름, 영어 이름, ID 순으로 사용한다. 모든 짧은 ID의 네임스페이스는 `tacz:`다. 장비별 모션·소리·효과 완성 여부는 본문에서 관리한다.

### 총기 70종 · 제작 목록

괄호 안은 해당 총기에 직접 장착 가능한 제작형 부착물 수다. 0개인 장비도 총기 제작은 가능하다.

#### 지정사수소총 · 5종

- [x] 윈체스터 1866 소총 · `m1866` (7개)
- [x] Mk14 EBR · `mk14` (67개)
- [x] SCAR-MK20 지정사수 소총 · `scar_mk20` (66개)
- [x] SKS 전술소총 · `sks_tactical` (62개)
- [x] SPR-15 HB "궁수" · `spr15hb` (62개)

#### 기관총 · 5종

- [x] FN EVOLYS 기관총 · `fn_evolys` (61개)
- [x] M249 기관총 · `m249` (47개)
- [x] M134 미니건 · `minigun` (0개)
- [x] PKM 다목적 기관총 · `pkm` (34개)
- [x] RPK · `rpk` (49개)

#### 권총 · 15종

- [x] 베레타 93R · `b93r` (16개)
- [x] CZ 75 · `cz75` (13개)
- [x] 데저트 이글 .50 · `deagle` (23개)
- [x] 황금 데저트 이글 .357 · `deagle_golden` (22개)
- [x] 글록 17 · `glock_17` (18개)
- [x] MK23 공격용 권총 · `hk_mk23` (19개)
- [x] .30-06 론 트레일 핸드캐논 · `lonetrail` (29개)
- [x] M1911 · `m1911` (9개)
- [x] 베레타 M9A4 · `m9a4` (18개)
- [x] P320 · `p320` (18개)
- [x] .357 라이노 리볼버 · `rhino357` (14개)
- [x] 토러스 "격노하는 사냥꾼" 핸드캐논 · `taurus500` (27개)
- [x] .22 모델 943 리볼버 · `taurus943` (0개)
- [x] TEC-9 · `tec_9` (28개)
- [x] Timeless .50 Z-타입 · `timeless50` (17개)

#### 소총 · 21종

- [x] AK-12 돌격소총 · `ak12` (61개)
- [x] AKM · `ak47` (45개)
- [x] AK-74M · `ak74m` (61개)
- [x] AUG · `aug` (37개)
- [x] FN FAL 전투소총 · `fn_fal` (55개)
- [x] G36K · `g36k` (61개)
- [x] H.C.A.R "중형 대응 돌격소총" · `hcar` (47개)
- [x] HK-416A5 · `hk416d` (61개)
- [x] HK-G3 전투소총 · `hk_g3` (66개)
- [x] M16A1 제식소총 · `m16a1` (37개)
- [x] M16A4 제식소총 · `m16a4` (67개)
- [x] M4A1 카빈 · `m4a1` (62개)
- [x] MCX Spear LT · `mcx_spear_lt` (61개)
- [x] MK18 MOD 1 · `mk18` (63개)
- [x] QBZ-191 돌격소총 · `qbz_191` (61개)
- [x] QBZ-95 "장궁" · `qbz_95` (49개)
- [x] QR-24 "프로토타입" 돌격소총 · `qr_24` (59개)
- [x] SCAR-H 전투소총 · `scar_h` (66개)
- [x] SCAR-L 돌격소총 · `scar_l` (61개)
- [x] 81-1식 제식 소총 · `type_81` (15개)
- [x] URGI 돌격소총 · `urgi` (63개)

#### 발사기 · 2종

- [x] M320 유탄발사기 · `m320` (0개)
- [x] RPG-7 · `rpg7` (0개)

#### 산탄총 · 7종

- [x] AA12 산탄총 · `aa12` (42개)
- [x] 더블배럴 산탄총 · `db_long` (4개)
- [x] 소드-오프 더블배럴 산탄총 · `db_short` (5개)
- [x] M1014 전투 산탄총 · `m1014` (20개)
- [x] M1897 “트렌치 건” · `m1897` (7개)
- [x] M870 펌프액션 산탄총 · `m870` (11개)
- [x] SPAS-12 다목적 산탄총 · `spas_12` (32개)

#### 기관단총 · 6종

- [x] HK-MP5A5 · `hk_mp5a5` (63개)
- [x] MP7A1 개인 방어 화기 · `hk_mp7a1` (42개)
- [x] P90 개인 방어 화기 · `p90` (35개)
- [x] UMP45 기관단총 · `ump45` (53개)
- [x] UZI · `uzi` (37개)
- [x] Vector 기관단총 · `vector45` (58개)

#### 저격총 · 9종

- [x] AWM · `ai_awp` (35개)
- [x] HM50B .50 구경 대물 저격소총 · `hm50b` (42개)
- [x] 마우저 Kar98k 소총 · `kar98` (4개)
- [x] M107 저격 소총 · `m107` (32개)
- [x] M700 저격 소총 · `m700` (39개)
- [x] M95 .50 구경 대물 저격소총 · `m95` (32개)
- [x] MRAD 저격 소총 · `mrad` (34개)
- [x] 스프링필드 1873 트랩도어 소총 · `springfield1873` (4개)
- [x] SVD · `svd` (37개)

### 탄약 25종 · 제작 목록

- [x] 12 게이지 산탄 · `12g`
- [x] .22 윈체스터 매그넘 · `22wmr`
- [x] .300 블랙아웃 탄약 · `300blk`
- [x] .308 윈체스터 탄약 · `308`
- [x] .30-06 스프링필드 탄약 · `30_06`
- [x] .338 라푸아 매그넘 탄약 · `338`
- [x] .357 매그넘 탄약 · `357mag`
- [x] 40mm 유탄 · `40mm`
- [x] 45-70 탄약 · `45_70`
- [x] .45 ACP 탄약 · `45acp`
- [x] 4.6mm 철갑탄 · `46x30`
- [x] .500 매그넘 · `500mag`
- [x] .50 AE 탄약 · `50ae`
- [x] .50 BMG 탄약 · `50bmg`
- [x] 5.45x39mm 탄약 · `545x39`
- [x] 5.56x45mm 탄약 · `556x45`
- [x] 5.7x28mm 철갑탄 · `57x28`
- [x] 5.8mm DBP87 탄약 · `58x42`
- [x] 6.8x51mm 퓨리 탄약 · `68x51fury` · 기본팩 사용 장비 없음
- [x] 7.62x25mm 토카레프 탄약 · `762x25` · 기본팩 사용 장비 없음
- [x] 7.62x39mm 탄약 · `762x39`
- [x] 7.62x54mm 탄약 · `762x54`
- [x] 8mm 마우저 탄약 · `792x57`
- [x] 9mm 탄약 · `9mm`
- [x] RPG-7 로켓 · `rpg_rocket`

### 부착물 104종 · 제작과 직접 장착

#### 조준기 36종 · 1,041조합

- [x] 빈티지 윈체스터 저격용 조준경 · `scope_1866_4x` · 1종 장착
- [x] 빈티지 스프링필드 조준경 · `scope_1873_6x` · 1종 장착
- [x] 마우저 4배율 경량 조준경 · `scope_98k` · 1종 장착
- [x] TA31 2배율 홀로그래픽 · `scope_acog_ta31` · 44종 장착
- [x] 볼텍스 AMG 10 조준경 · `scope_amg_10` · 44종 장착
- [x] C79 Heavy Duty Optical Sight · `scope_c79` · 44종 장착
- [x] 컨텐더 4배율 조준경 · `scope_contender` · 24종 장착
- [x] Elcan 4배율 조준경 · `scope_elcan_4x` · 44종 장착
- [x] HAMR 3배율 복합 광학 조준경 · `scope_hamr` · 44종 장착
- [x] 1-6x 저배율 가변 광학조준경 · `scope_lpvo_1_6` · 44종 장착
- [x] Mark 4 ER/T 8x 망원조준경 · `scope_mk4ert` · 18종 장착
- [x] Mark 5 HD 5-25x 가변 복합 광학 조준경 · `scope_mk5hd` · 18종 장착
- [x] QMK-152 3x 화이트 조준경 · `scope_qmk152` · 44종 장착
- [x] REAP-IR 2-4x 열화상 조준경 · `scope_reap_ir` · 44종 장착
- [x] Retro 3배율 조준경 · `scope_retro_2x` · 1종 장착
- [x] 표준 5-10x 망원조준경 · `scope_standard_8x` · 19종 장착
- [x] Vudu 1-6x 가변 복합 광학 조준경 · `scope_vudu` · 44종 장착
- [x] 펄사 XL50 6-10x 열화상 조준경 · `scope_xl50` · 18종 장착
- [x] XM157 4-8x 사격 통제 광학장치 · `scope_xm157` · 44종 장착
- [x] 1P87 반사 조준경 · `sight_1p87` · 49종 장착
- [x] 밀리텍 552 홀로그래픽 · `sight_552` · 49종 장착
- [x] 에임포인트 ACRO P-1 반사 조준경 · `sight_acro_pistol` · 8종 장착
- [x] APM4s Red Dot Reflex Sight · `sight_apm4s` · 49종 장착
- [x] 코요테 조준경 · `sight_coyote` · 49종 장착
- [x] 델타포인트 반사 조준경 · `sight_deltapoint_pistol` · 8종 장착
- [x] EXP3 홀로그래픽 · `sight_exp3` · 49종 장착
- [x] 패스트파이어 반사 조준경 · `sight_fastfire_pistol` · 8종 장착
- [x] FMP13 미니 열화상 조준경 · `sight_infitac_fmp13` · 8종 장착
- [x] OKP-7 반사 조준경 · `sight_okp7` · 49종 장착
- [x] PK06 반사 조준경 · `sight_pk06_pistol` · 8종 장착
- [x] RMR 미니 레드도트 · `sight_rmr_dot` · 8종 장착
- [x] SRO 미니 레드 도트 · `sight_sro_dot` · 8종 장착
- [x] 트리지콘 SRS-02 반사 조준경 · `sight_srs_02` · 49종 장착
- [x] T1 레드 도트 · `sight_t1` · 3종 장착
- [x] T2 레드 도트 · `sight_t2` · 49종 장착
- [x] UH-1 홀로그래픽 · `sight_uh1` · 49종 장착

#### 확장 탄창과 탄약 개조 18종 · 386조합

- [x] FMJ탄 · `ammo_mod_fmj` · 65종 장착
- [x] 고폭탄 · `ammo_mod_he` · 18종 장착
- [x] 할로우 포인트 탄 · `ammo_mod_hp` · 65종 장착
- [x] 소이탄 · `ammo_mod_i` · 65종 장착
- [x] 초고압 반동 탄약 · `ammo_mod_overpressure_recoil` · 1종 장착
- [x] 산탄총 슬러그 탄환 · `ammo_mod_slug` · 7종 장착
- [x] 중량 탄약 확장 탄창 · `extended_mag_1` · 29종 장착
- [x] 중량 탄약 확장 탄창 · `extended_mag_2` · 29종 장착
- [x] 중량 탄약 확장 탄창 · `extended_mag_3` · 29종 장착
- [x] 경량 탄약 확장 탄창 · `light_extended_mag_1` · 17종 장착
- [x] 경량 탄약 확장 탄창 · `light_extended_mag_2` · 17종 장착
- [x] 경량 탄약 확장 탄창 · `light_extended_mag_3` · 17종 장착
- [x] 산탄총 탄약 확장 탄창 · `shotgun_extended_mag_1` · 4종 장착
- [x] 산탄총 탄약 확장 탄창 · `shotgun_extended_mag_2` · 4종 장착
- [x] 산탄총 탄약 확장 탄창 · `shotgun_extended_mag_3` · 4종 장착
- [x] 저격소총 확장 탄창 · `sniper_extended_mag_1` · 5종 장착
- [x] 저격소총 확장 탄창 · `sniper_extended_mag_2` · 5종 장착
- [x] 저격소총 확장 탄창 · `sniper_extended_mag_3` · 5종 장착

#### 개머리판 12종 · 272조합

- [x] AK-12 공장제 개머리판 · `stock_ak12` · 27종 장착
- [x] 카본 골격 C5 개머리판 · `stock_carbon_bone_c5` · 27종 장착
- [x] CTR 중형 개머리판 · `stock_heavy_ctr` · 27종 장착
- [x] 프랑키 중형 개머리판 · `stock_heavy_spas_12` · 1종 장착
- [x] HK 슬림라인 개머리판 · `stock_hk_slim_line` · 27종 장착
- [x] M4SS 개머리판 · `stock_m4ss` · 27종 장착
- [x] 밀리텍 B5 개머리판 · `stock_militech_b5` · 27종 장착
- [x] 맥풀 MOE 개머리판 · `stock_moe` · 27종 장착
- [x] CMMG 립스톡 개머리판 · `stock_ripstock` · 27종 장착
- [x] SBA3 개머리판 · `stock_sba3` · 27종 장착
- [x] 맥풀 CTR 개머리판 · `stock_tactical_ar` · 27종 장착
- [x] 프랑키 전술 개머리판 · `stock_tactical_spas_12` · 1종 장착

#### 손잡이 13종 · 333조합

- [x] SI 전방 손잡이 · `grip_cobra` · 25종 장착
- [x] 맥풀 AFG 각진 전방 손잡이 · `grip_magpul_afg` · 25종 장착
- [x] 탈론 AFG1 핸드스탑 · `grip_magpul_afg_2` · 25종 장착
- [x] P-2 전방 손잡이 · `grip_osovets_black` · 26종 장착
- [x] RK-0 전방 손잡이 · `grip_rk0` · 26종 장착
- [x] RK-1 B25U 전방 손잡이 · `grip_rk1_b25u` · 26종 장착
- [x] RK-6 전방 손잡이 · `grip_rk6` · 26종 장착
- [x] SE-5 Express 전방 손잡이 · `grip_se_5` · 25종 장착
- [x] TD 전방 손잡이 · `grip_td` · 26종 장착
- [x] TROY 모듈식 각진 전방 손잡이 · `grip_troy` · 25종 장착
- [x] 나고마 군용 표준 수직손잡이 · `grip_vertical_military` · 26종 장착
- [x] Koch 레인저 중형 수직손잡이 · `grip_vertical_ranger` · 26종 장착
- [x] 탈론 SG2 전방 손잡이 · `grip_vertical_talon` · 26종 장착

#### 총구 20종 · 411조합

- [x] 6H3 총검 · `bayonet_6h3` · 1종 장착
- [x] M9 총검 · `bayonet_m9` · 6종 장착
- [x] .357 황금 데저트 이글 장총열 · `deagle_golden_long_barrel` · 1종 장착
- [x] 크툴루 K7 소염기 · `muzzle_brake_cthulhu` · 37종 장착
- [x] 사이클론 D2 소염기 · `muzzle_brake_cyclone_d2` · 37종 장착
- [x] 마스티프 산탄총 총구 제동기 · `muzzle_brake_mastiff_sg` · 5종 장착
- [x] 파이오니어 A3 소염기 · `muzzle_brake_pioneer` · 37종 장착
- [x] Timeless .50 구경 소염기 · `muzzle_brake_timeless50` · 1종 장착
- [x] T-Rex 헤비 소염기 · `muzzle_brake_trex` · 37종 장착
- [x] 산탄총 초크 · `muzzle_choke_sg` · 5종 장착
- [x] 템페스트 트라이던트 소염기 · `muzzle_compensator_trident` · 37종 장착
- [x] 나이트 QD 소음기 · `muzzle_silencer_knight_qd` · 39종 장착
- [x] 미라지 소음기 · `muzzle_silencer_mirage` · 14종 장착
- [x] 팬텀 S1 소음기 · `muzzle_silencer_phantom_s1` · 40종 장착
- [x] PO-2 "프틸롭시스" 소음기 · `muzzle_silencer_ptilopsis` · 14종 장착
- [x] 12 게이지 소음기 · `muzzle_silencer_sg` · 5종 장착
- [x] SOCOM RC1 소음기 · `muzzle_silencer_socom_rc1` · 39종 장착
- [x] Ursus 군용 표준 소음기 · `muzzle_silencer_ursus` · 39종 장착
- [x] 벌처 .50 구경 소음기 · `muzzle_silencer_vulture` · 3종 장착
- [x] Wraith 소음기 · `muzzle_silencer_wraith` · 14종 장착

#### 레이저 5종 · 109조합

- [x] 밀리텍 컴팩트 표적지시기 · `laser_compact` · 32종 장착
- [x] 로프로 전술 표적지시기 · `laser_lopro` · 22종 장착
- [x] NGAL 표적지시기 · `laser_ngal` · 22종 장착
- [x] 나이트스틱 컴팩트 표적지시기 · `laser_nightstick` · 32종 장착
- [x] PEQ6 통합 레이저 조명 모듈 · `laser_peq6` · 1종 장착

### 레시피가 없는 부착물 24종 · 분류 참고

아래는 제작 체크에서 제외한 원작 색인이다. 참조가 있다는 사실만으로 개별 효과나 실물 획득이 지원된다고 보지 않는다.

- `grip_cqr` · 생존 획득 경로 미확인 · 숨김
- `laser_peq15` · 생존 획득 경로 미확인 · 숨김
- `oem_barrel_cannon` · 내장·가상·전용 표시 참조 · 숨김
- `oem_grip_cover` · 내장·가상·전용 표시 참조 · 숨김
- `oem_m16a1_handguard_a2` · 내장·가상·전용 표시 참조 · 숨김
- `oem_m1897_bayonet` · 내장·가상·전용 표시 참조 · 숨김
- `oem_side_cover` · 내장·가상·전용 표시 참조 · 숨김
- `oem_sight_1` · 내장·가상·전용 표시 참조 · 숨김
- `oem_sight_2` · 내장·가상·전용 표시 참조 · 숨김
- `oem_sight_aug` · 내장·가상·전용 표시 참조 · 숨김
- `oem_sight_hk` · 내장·가상·전용 표시 참조 · 숨김
- `oem_stock_heavy` · 내장·가상·전용 표시 참조 · 숨김
- `oem_stock_light` · 내장·가상·전용 표시 참조
- `oem_stock_removed` · 생존 획득 경로 미확인
- `oem_stock_tactical` · 내장·가상·전용 표시 참조
- `oem_stock_unfolded` · 내장·가상·전용 표시 참조
- `scope_aug_default` · 내장·가상·전용 표시 참조 · 숨김
- `scope_pso_1` · 내장·가상·전용 표시 참조 · 숨김
- `sight_acro_rifle` · 소총형 변형
- `sight_deltapoint_rifle` · 소총형 변형
- `sight_fastfire_rifle` · 소총형 변형
- `sight_p90` · 내장·가상·전용 표시 참조 · 숨김
- `sight_pk06_rifle` · 소총형 변형
- `stock_psg` · 내장·가상·전용 표시 참조

## 부록 원작 대조 색인

아래는 고정 원작의 소스에서 찾은 대조 대상이다. 설정 이름은 동작 확인용이며 포팅판에서 같은 이름의 옵션을 제공한다는 뜻은 아니다. 본문에 중복 집계하지 않는다.

- 입력 클래스 12개 · Aim, Config, Crawl, FireSelect, Inspect, Interact, Melee, Refit, Reload, Shoot, Unload, Zoom
- 명령 클래스 11개 · AttachmentLockCommand, ConfigCommand, ConvertCommand, DebugCommand, DummyAmmoCommand, HideTooltipPartCommand, ListPackCommand, OverwriteCommand, PegboardStressCommand, ReloadCommand, RootCommand
- 설정 필드 91개 · 공개 정적 ForgeConfigSpec 값 선언 기준이다. 초기 로드와 공용 설정의 같은 이름도 선언 위치별로 센다.

### [KeyConfig](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/config/client/KeyConfig.java) · 3개

- `HOLD_TO_AIM`, `HOLD_TO_CRAWL`, `AUTO_RELOAD`

### [RenderConfig](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/config/client/RenderConfig.java) · 31개

- `ENABLE_LASER_FADE_OUT`, `RENDER_MUZZLE_SMOKE`, `DISABLE_THIRD_PERSON_OFFHAND_AND_HOTBAR_GUN_RENDER`
- `GUN_LOD_RENDER_DISTANCE`, `BULLET_HOLE_PARTICLE_LIFE`, `BULLET_HOLE_PARTICLE_FADE_THRESHOLD`
- `HIT_PARTICLE_ENABLE`, `HIT_EXTRA_PARTICLE_ENABLE`, `HIT_PARTICLE_MAX_DISTANCE`
- `CROSSHAIR_TYPE`, `HIT_MARKET_START_POSITION`, `HEAD_SHOT_DEBUG_HITBOX`
- `GUN_HUD_ENABLE`, `KILL_AMOUNT_ENABLE`, `KILL_AMOUNT_DURATION_SECOND`
- `TARGET_RENDER_DISTANCE`, `FIRST_PERSON_BULLET_TRACER_ENABLE`, `DISABLE_INTERACT_HUD_TEXT`
- `AUTO_SELECT_GUN_SMITH_TABLE_FILTER`, `RENDER_CREATIVE_PACK_SIDEBAR`, `DAMAGE_COUNTER_RESET_TIME`
- `DISABLE_MOVEMENT_ATTRIBUTE_FOV`, `GUN_HURT_BOB_MULTIPLIER`, `ENABLE_TACZ_ID_IN_TOOLTIP`
- `BLOCK_ENTITY_TRANSLUCENT`, `DISPLAY_GUN_VBO`, `STATIC_ITEM_GUN_VBO`
- `EXPERIMENTAL_SCOPE_LENS`, `SCOPE_THERMAL_ENABLE`, `ENABLE_OCULAR_INFLATE`
- `OCULAR_INFLATE`

### [ResourceConfig](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/config/client/ResourceConfig.java) · 1개

- `ENABLE_LAZY_CLIENT_ASSET_LOAD`

### [SoundConfig](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/config/client/SoundConfig.java) · 4개

- `HIT_SOUND_CONCURRENCY_LIMIT`, `DEFAULT_SOUND_CONCURRENCY_LIMIT`, `HIGH_FREQUENCY_SOUND_CONCURRENCY_LIMIT`
- `FIRST_PERSON_ANIMATION_SOUND_TRACKING`

### [ZoomConfig](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/config/client/ZoomConfig.java) · 2개

- `SCREEN_DISTANCE_COEFFICIENT`, `ZOOM_SENSITIVITY_BASE_MULTIPLIER`

### [AmmoConfig](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/config/common/AmmoConfig.java) · 14개

- `EXPLOSIVE_AMMO_DESTROYS_BLOCK`, `EXPLOSIVE_AMMO_FIRE`, `EXPLOSIVE_AMMO_KNOCK_BACK`
- `EXPLOSIVE_AMMO_VISIBLE_DISTANCE`, `PASS_THROUGH_BLOCKS`, `DESTROY_GLASS`
- `DESTROY_BLOCKS`, `DESTROY_BLOCK_HARDNESS_THRESHOLD`, `IGNITE_BLOCK`
- `IGNITE_ENTITY`, `IGNORE_TEAM_FRIENDLY_FIRE`, `ENABLE_BULLET_DAMAGE_IGNORE_LIST`
- `BULLET_DAMAGE_IGNORE_LIST`, `GLOBAL_BULLET_SPEED_MODIFIER`

### [GunConfig](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/config/common/GunConfig.java) · 8개

- `DEFAULT_GUN_FIRE_SOUND_DISTANCE`, `DEFAULT_GUN_SILENCE_SOUND_DISTANCE`, `DEFAULT_GUN_OTHER_SOUND_DISTANCE`
- `ENABLE_GUN_SOUND_ANGER`, `DEFAULT_GUN_SOUND_NEUTRAL_MOB_ANGER_DISTANCE`, `DEFAULT_GUN_SOUND_HOSTILE_MOB_ANGER_DISTANCE`
- `CREATIVE_PLAYER_CONSUME_AMMO`, `AUTO_RELOAD_WHEN_RESPAWN`

### [OtherConfig](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/config/common/OtherConfig.java) · 5개

- `DEFAULT_PACK_DEBUG`, `TARGET_SOUND_DISTANCE`, `SERVER_HITBOX_OFFSET`
- `SERVER_HITBOX_LATENCY_FIX`, `SERVER_HITBOX_LATENCY_MAX_SAVE_MS`

### [PreLoadConfig](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/config/PreLoadConfig.java) · 1개

- `override`

### [SyncConfig](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/config/sync/SyncConfig.java) · 22개

- `INTERACT_KEY_WHITELIST_BLOCKS`, `INTERACT_KEY_WHITELIST_ENTITIES`, `INTERACT_KEY_BLACKLIST_BLOCKS`
- `INTERACT_KEY_BLACKLIST_ENTITIES`, `GUN_PEGBOARD_WHITELIST_ITEMS`, `GUN_PEGBOARD_BLACKLIST_ITEMS`
- `ENABLE_TABLE_FILTER`, `BULLET_HIT_BLOCK_EFFECT_SEND_DISTANCE`, `SERVER_SHOOT_NETWORK_V`
- `SERVER_SHOOT_COOLDOWN_V`, `USE_HIP_FIRE_INACCURACY_WHILE_AIRBORNE`, `DAMAGE_BASE_MULTIPLIER`
- `ARMOR_IGNORE_BASE_MULTIPLIER`, `HEAD_SHOT_BASE_MULTIPLIER`, `WEIGHT_SPEED_MULTIPLIER`
- `HEAD_SHOT_AABB`, `AMMO_BOX_STACK_SIZE`, `CLIENT_GUN_PACK_DOWNLOAD_URLS`
- `ENABLE_CRAWL`, `ENABLE_CRAWL_WITHOUT_GUN`, `CRAWL_MAX_UP_ANGLE`
- `CRAWL_MAX_DOWN_ANGLE`

## 대조 근거

- [총기·탄약 제작과 장비별 차이](https://github.com/minsuho/tacz-fabric-paper/blob/ef2d6c2/docs/DEFAULT-PACK-COVERAGE.ko.md)
- [부착물별 범위와 예외](https://github.com/minsuho/tacz-fabric-paper/blob/ef2d6c2/docs/ATTACHMENT-COVERAGE.ko.md)
- [70종별 호환 원본 표](https://github.com/minsuho/tacz-fabric-paper/blob/ef2d6c2/docs/ATTACHMENT-COMPATIBILITY.tsv)
- [화면과 초기 기능 검증](https://github.com/minsuho/tacz-fabric-paper/blob/ef2d6c2/docs/FEATURE-COVERAGE.ko.md)
- [실행·시험 기록](https://github.com/minsuho/tacz-fabric-paper/blob/ef2d6c2/docs/VERIFICATION.ko.md)
- [기준 원작 소스](https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a) · 고정 JAR SHA-256 `6b26506e73cfbc8ad56c39d4da09b9463dfa7e23b8b13389b80354e526548f5d`

이전 기능표에는 세 장비만 지원하던 시점의 기록도 있다. 수량은 최신 기본팩·부착물 표를 우선하고, 이후 HUD 변경은 [폭 보정](https://github.com/minsuho/tacz-fabric-paper/commit/c8f9f9c)과 [이름 보정](https://github.com/minsuho/tacz-fabric-paper/commit/ef2d6c2)을 반영했다.
