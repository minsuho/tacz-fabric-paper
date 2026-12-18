# 기본팩 부착물 대조표

**한국어** / [EN](ATTACHMENT-COVERAGE.md)

고정 TaCZ `1.2.0-hotfix-forge-mc1.20.1`의 부착물 색인 128종, 공식 레시피 결과 104종, 총기 70종을 공개 main `bcfb8dc`와 대조했다. Contender·552·T2·1P87·Coyote·OKP-7·SRS-02·APM4s·UH-1·TA31·C79·QMK152·MK4ERT·Scout·Retro·M1866·Springfield 전용 조준경·RMR·SRO·권총형 ACRO·DeltaPoint·FastFire·PK-06 및 InfiTac FMP13·T1 단독 제작을 포함해 포팅판 부착물 제작대에는 **42종**이 있으며 양쪽 생존에서 제작·개조·복원을 확인했다. `tacz:misc/blood_strike_1`은 마인크래프트 그림 레시피여서 집계에서 제외했다.

[70개 장비 전체 호환표](ATTACHMENT-COMPATIBILITY.tsv) · [기본팩 대조표](DEFAULT-PACK-COVERAGE.ko.md) · [이전 화면과 실행 검증](VERIFICATION.ko.md)

## 집계

| 공식 슬롯 분류 | 공식 색인 | 공식 제작 | 포팅판 제작·양쪽 확인 |
| --- | ---: | ---: | ---: |
| `scope` | 47 | 36 | 27 |
| `stock` | 18 | 12 | 3 |
| `extended_mag` | 18 | 18 | 12 |
| `muzzle` | 22 | 20 | 0 |
| `grip` | 16 | 13 | 0 |
| `laser` | 7 | 5 | 0 |
| 합계 | 128 | 104 | 42 |

## 공식 허용과 포팅판 개조

Forge 원본 JAR의 `AbstractGunItem.allowAttachment`, `SlotAdapterHelper`, `AllowAttachmentTagMatcher`와 팩의 `allow_attachment_types` 및 중첩 태그를 대조했다. 호스트 기본 슬롯과 직접 허용 태그가 모두 맞는 조합은 **2,856개**다. 조준 어댑터를 선택했을 때 허용되는 조합은 941개이며, 그중 343개는 직접 허용에 없다. 어댑터 6개는 별도 색인이다. TSV는 어댑터 선택, 제작 동봉, 가상 내장, 장비별 효과 재정의를 구분한다. 이 집계는 팩 데이터와 호출 경로 분석이다.

제품의 `GunPackCatalog`와 Paper·Fabric 개조 경로에서 **42종·817개** 직접 장착 조합을 대조했다. 61종 모두 개조 메뉴를 열 수 있고 직접 장착 가능한 부품이 있다. `tacz:scope_contender`는 철괴 10개와 자수정 조각 2개로 1개를 단독 제작한다. 제작 동봉 6종은 모두 직접 재장착을 지원하며 직접 허용은 공식 범위 전체인 총 24종이다. AI AWP·M700·HM50B·M95·LoneTrail의 최초 회수·교체·재장착은 기존 M107과 구분해 양쪽 생존에서 확인했다. 개머리판 3종의 제작 동봉을 더하면 부품이 동봉되는 장비는 총 9종이다. 추가된 데저트 이글·MP5A5·MP7A1·M16A4·MK18·MRAD·SPR-15 HB·Taurus 500·UMP45·Vector의 공식 scope 슬롯과 #tacz:scope_lowsight를 확인했다. MRAD의 기본 슬롯은 비어 있고 MK18은 제작 동봉 B5를 유지한다. 두 생존의 개조 시험은 서버 콘솔과 내장 서버를 사용했다. 4.25배·모델 시야각 36° 및 양손 표시·깊이는 CPU 자동검사 범위다.

## 레시피가 없는 24종

- 17종은 장비 데이터의 가상 옵션·기본 내장·전용 표시 설정에 참조된다. AUG 내장 조준경, P90 내장 조준경, SVD 기본 PSO-1, HM50B 기본 PSG, 각 장비의 OEM 옵션이 여기에 포함된다.
- `sight_acro_rifle`, `sight_deltapoint_rifle`, `sight_fastfire_rifle`, `sight_pk06_rifle`은 별도 색인·표시·호환 태그가 있는 소총형 변형이다. 단독 레시피나 생존에서 그 ID를 얻는 경로는 확인하지 않았다. `deltapoint_rifle_data` 어댑터 변형 정의와 `sight_deltapoint_rifle` 부착물 색인도 별개다.
- `grip_cqr`과 `laser_peq15`는 숨김 색인 및 허용 태그에서 참조된다. `oem_stock_removed`도 허용 태그에 있으며 장비의 내장·제작 동봉에서 확인되지 않았다. 세 항목의 일반 생존 획득이나 사용 여부는 미검증으로 남겼다.

## 표시·효과와 실측 범위

이전 기준의 Paper 26.4 비운영자와 Fabric 26.4 싱글 생존 시험에서는 각각 17종을 하나씩 제작했다. 재료·공간 부족, 비호환, 같은 토큰 재전송은 기존 재고를 보존했다. 대표 17개 조합은 장착·교환·회수 후 이름·설명·태그와 장비 ID가 유지됐다. EXP3는 기존 규칙대로 해제 후 교체했다. 재접속 뒤 별도 부품 17개와 장착 장비 17개의 내용을 확인했다. 같은 Java 21 Paper JAR은 1.21.4에서 부품 17개 PDC 왕복을 통과했다.

이전 Fabric 표시 자동검사는 17개 아이콘과 대표 조준경·개머리판 모델, 탄창 단계·빈 장전 클립, 무팩 아이콘 폴백을 확인했다. Contender·AUG·P90의 광학 자원도 대표로 검사했다. 이전 검증 문서에는 실제 아이콘·조준과 일부 장전 캡처가 있다. 이번에는 콘솔과 내장 서버를 사용했으며 게임 실화면, 물리 입력, 원작 Forge 개조 화면은 미검증이다.

네 확장 탄창 계열의 용량·장전 프로필은 지원된 장비에 한해 적용된다. 같은 공식 슬롯 이름을 쓰는 탄약 효과 6종은 별도 경로가 필요하다. 조준경의 확대와 조준 표시, 개머리판·일부 OEM 외형은 기존 표시 경로로 처리한다. 공식 부착물별 반동·조준시간·피해·소음 등의 수치 합성, 레이저 발광, 양각대 운용과 조준 어댑터 선택은 완료 범위에 포함하지 않았다.

### Contender 단독 제작

공개 main `8b443d5` 기준으로 공식 부착물 레시피를 연결했다. 두 생존 환경에서 단독 제작품을 직접 장착 허용 장비 9종에 각각 장착·교체·회수했다. 동봉 전용 5종과 EXP3·98k 대상 대조군은 Contender 직접 장착을 거절했다. M107은 최초 회수 시 표준 부품 한 개를 돌려주고 재장착됐다. 재료·공간 부족, 이전·중복 요청에서 재고가 유지됐다. 종료·판정 및 표시 팩 누락·복구 뒤 조준경, 부품 이름·설명·태그, 장비 ID·모드·탄약을 대조했다. 이전 Fabric은 새 Paper에 접속해 기존 요청 형식의 서버 제작 승인을 확인했다. 같은 Java 21 Paper JAR로 1.21.4에서 단독품과 장착품 PDC를 확인했다.

기존 Fabric 경로로 미리보기 표시 ID와 로컬 아이콘, 9종의 조준경 모델 기준점 및 4.25배 정의를 자동검사했다. 누락 팩 폴백과 모델 자원이 없거나 형식이 맞지 않을 때의 표시 차단을 확인했다. 원작 렌즈 합성, 실화면, 물리 입력은 이번 확인 범위에 포함되지 않는다.

Contender의 1인칭 조준선은 공식 접안부 네 면에 맞춰 자르고 같은 텍스처의 불투명 영역으로 렌즈 뒤 총기만 깊이에서 가린다. 앞쪽 테두리와 총기 깊이 검사는 유지한다. 24종·양손·두 깊이 범위·조준 진행도 0.85/1.0·정지·보행·반동·경계의 CPU 투영 3,840표본에서 렌즈 밖 조준선과 렌즈 뒤에 남는 표본은 수정 후 0이었다. 렌즈 안 조준선 누락은 0이고 경계에서 1개가 더 샘플링됐다. 4.25배와 모델 FOV 36°, 공식 자원, 장착·저장 규칙은 동일하다. Forge의 별도 렌즈 합성과 실제 GPU 화면은 미검증이다.

### 552 단독 제작과 교체

`tacz:sight_552`는 공식 레시피대로 철괴 12개, 금괴 5개, 레드스톤 6개, 유리 4개로 1개를 만든다. EXP3·552·T2는 각각 고정 팩에서 공식 scope 슬롯과 해당 부품의 직접 허용 태그를 확인한 49종에 장착할 수 있다. Paper 비운영자 생존과 Fabric 싱글 생존에서 신규 69조합씩 제작품 장착·교체·회수와 재접속·팩 복구 후 원본 부품 및 장비 상태를 확인했다. 세 조준기의 Fabric 1인칭 조준점은 고정 Forge의 스텐실과 같이 접안면의 알파 경계 안으로 자른다. 기존 양손·두 깊이 범위 4,704개 표본에서 렌즈 밖 픽셀은 23,120개에서 0개가 됐다. 추가 경계·반동 22,344개 표본에서도 렌즈 밖 잔여, 안쪽 누락·추가와 색 차이 및 정상 테두리·총기 가림 변화는 모두 0이다. 폴더와 공식 JAR 내부 ZIP 루트는 동일한 결과를 냈고 로드당 이미지 1회 디코딩과 자원 누락 폴백을 확인했다. 이 결과는 CPU 투영이며 GPU 실화면은 미검증이다. M4A1은 기존 EXP3 저장 슬롯을 유지하고, 552는 전체 ID와 부품 원본을 별도로 저장한다. 다른 조준기를 장착하기 전에 기존 장착품을 해제해야 한다. 제작 동봉과 어댑터 규칙은 유지했다.

Paper 26.4 비운영자 생존과 Fabric 26.4 싱글 생존에서 재료·공간 부족, 이전·중복 요청, 비호환 조합 거절과 회수한 부품의 이름·설명·태그를 대조했다. 팩 누락과 복구 전후에도 장비 ID·모드·장탄과 부품을 보존했다. Contender 동봉 6종 및 기존 EXP3·98k 저장과 교환, 이전 Fabric의 접속과 기존 형식의 서버 제작 승인, 동일 Java 21 Paper JAR의 1.21.4 PDC를 확인했다.

공개 main `2433fe1`을 기준으로 두 생존 환경에서 M4A1의 기존 EXP3, 빈 조준 슬롯, 552 장착 상태를 확인했다. 해제 우선 교환, 가득 찬 재고, 이전·중복 토큰, 슬롯 변경, 동일 ID 및 비호환 부품을 확인했다. 팩 누락·복구와 재접속 후에도 장착한 552와 메타데이터를 복원했다. 이전 Fabric은 새 Paper에 접속했고, 서버에서 기존 형식의 개조 요청을 처리했다.

기존 Fabric 조준 경로로 26종의 로컬 아이콘과 모델 기준점, 1.5배·모델 FOV 35를 자동검사했다. Contender·EXP3·98k·AUG/P90 기본 광학 파일과 무팩 폴백도 대조했다. 원작의 무게·조준 시간·집탄 효과 합성, 실제 게임 화면과 물리 입력은 이번 검증에서 다루지 않았다.

### T2 단독 제작과 교체

공식 `tacz:sight_t2` 레시피는 철괴 6개, 레드스톤 1개, 유리 1개로 1개를 만든다. T2의 전체 ID와 직접 허용 태그를 확인하고, 552와 같은 공식 직접 허용 49종을 지원한다.

두 생존 환경에서 T2를 제작하고 건팩 장비 25종에 장착해 552와 교체한 뒤 원래 부품을 회수했다. M4A1은 EXP3 저장과 먼저 해제한 뒤 장착하는 규칙을 유지한다. T2와 552는 각자의 전체 ID와 실제 부품 원본을 저장한다. 재료나 빈칸이 부족하거나 비호환 부품·이전 또는 중복 요청이 들어오면 장비 ID·모드·탄약·개머리판 및 부품 메타데이터를 보존한다. 재시작과 팩 누락·복구에서도 장착 상태를 복원했다. 이전 Fabric이 접속했을 때 기존 형식의 제작·개조 요청을 서버에서 처리했다. 동일 Java 21 Paper JAR의 1.21.4 PDC도 확인했다.

Fabric 자동검사로 26종의 로컬 T2 아이콘과 모델 기준점, 1.5배 확대와 모델 FOV 35, 리소스 누락 및 이전 조준기를 대조했다. 게임 실화면과 물리 입력은 미검증이다.

### 1P87과 Coyote의 제작과 교체

각각 철괴 8개, 레드스톤 4개, 유리 2개로 조준기 1개를 만든다. 각 전체 ID와 레시피, 미리보기, 요청 토큰, 로컬 표시를 따로 대조한다. 각각 공식 직접 허용 49종을 지원하며, 해당 부품의 슬롯과 직접 태그를 판정한다.

Paper 26.4 비운영자 생존과 Fabric 26.4 싱글 생존에서 52개 장비·조준기 조합의 제작 결과·교환·회수·복원을 확인했다. 재료 구성이 같아도 직전 품목의 토큰으로 현재 품목을 제작할 수 없다. M4A1은 먼저 장착품을 해제하며, 기존 EXP3·552·T2의 식별과 저장을 보존한다. 판정 팩에서 1P87 정의만 빠졌을 때 장착품을 보존하고 Coyote의 제작·회수·재장착을 확인했다. 자동검사는 두 조준기의 직접 태그를 각각 제외한 경우와 잘못된 Coyote 레시피를 대조했다.

Fabric 표시 자동검사에서 개별 아이콘과 모델, 1.5배 확대·모델 FOV 40, 리소스 누락 처리를 확인했다. 동일 Java 21 Paper JAR의 1.21.4 PDC와 이전 Fabric 접속 상태의 기존 형식 제작·개조 요청도 확인했다. 게임 실화면과 물리 입력은 미검증이다.

### OKP-7과 SRS-02의 제작과 교체

OKP-7은 철괴 4개·레드스톤 4개·유리 2개, SRS-02는 철괴 6개·레드스톤 2개·유리 2개로 각각 한 개를 제작한다. 전체 ID·제작법·미리보기·토큰·직접 허용 태그를 두 품목별로 판정한다. 각각 공식 직접 허용 49종을 지원하며, 해당 부품의 슬롯과 직접 태그를 판정한다.

양쪽 생존에서 52개 장비·조준기 조합의 교환·회수·재시작 복원을 확인했다. 이전 선택의 토큰과 상대 품목의 재료로 제작을 시도하면 거절했다. 552·T2·1P87·Coyote는 교환 과정에서 각자의 ID를 유지했다. M4A1은 기존 EXP3 저장과 장착품을 먼저 해제하는 규칙을 유지한다. OKP-7 색인만 제거해도 기존 장착품을 보존했고 SRS-02는 제작·회수·재장착을 확인했다.

Fabric 자동검사에서 개별 아이콘과 리소스 누락 처리, 1.5배 확대, OKP-7의 모델 FOV 45°와 SRS-02의 모델 FOV 40°를 대조했다. 동일 Java 21 Paper JAR의 1.21.4 PDC와 이전 Fabric 접속 상태의 기존 제작·개조 요청 형식을 확인했다. 게임 실화면과 물리 입력은 미검증이다.

1P87·Coyote·OKP-7·SRS-02는 각각 같은 공식 직접 허용 49종을 지원한다. 양쪽 생존 환경에서 신규 92조합씩 기존 장착품 교체·원본 회수와 재접속·팩 복원 후 보존을 확인했다. EXP3 색인을 제거한 상태에서도 M4A1·P90·HK416D의 각 부품 장착·회수를 확인했다. 네 부품의 1.5배와 각각 40°·40°·45°·40° 모델 FOV, 양손 정지·보행·반동·경계는 CPU로 검증했다. 네 조준기의 Fabric 1인칭 조준점은 원작 접안면의 알파 경계에 맞춰 자른다. 동일 CPU 표본 6,272개에서 렌즈 밖 픽셀은 31,224개에서 0개가 됐고, 추가 경계·반동 29,792표본에서도 외부 잔여는 0이었다. 두 집합 모두 안쪽 누락·추가와 색 차이, 기존 테두리·총기 가림 변화는 0이다. 폴더와 공식 JAR 내부 ZIP의 결과가 일치했고 로드당 이미지 디코딩 1회와 누락·손상·과대 자원의 대체 표시를 확인했다. GPU 실화면은 미검증이다.

### APM4s의 제작과 확대 조준 표시

APM4s는 SRS-02와 같은 철괴 6개·레드스톤 2개·유리 2개로 한 개를 제작한다. 공식 직접 허용 49종에 연결했다. 신규 장비 23종을 포함해 양쪽 생존에서 미리보기·토큰·결과 ID와 교환·회수·복원을 확인했다. M4A1의 해제 우선 규칙과 이전 EXP3 저장도 확인했다. 판정 팩에서 APM4s 색인만 빠졌을 때 장착품이 보존됐고 SRS-02의 제작과 개조는 계속 동작했다.

고정 팩은 APM4s를 2배·모델 FOV 38° 확대 조준경으로 지정한다. 원작 1인칭 높이 보정 0.5 모델 단위는 조준 높이 진행도에 따라 0으로 줄어든다. 49종 Fabric CPU 자동검사에서 비조준·절반·0.85·완전 조준의 높이와 원본 전면 렌즈·접안 링·발광 중심 가늠점을 확인했다. 조준 진행도 0.85부터 원본 접안부 형상으로 손 모델을 가린다. APM4s의 발광 중심 가늠점은 같은 시선을 따라 눈 쪽에서 그려 화면 위치와 크기를 유지한다. 26.4의 손 투영과 렌더 제출 정점으로 양손을 자동검사했다. 원작 스텐실과 별도 렌즈 합성, 개조 화면의 카메라 전환은 이번 표시 범위 밖이다. 게임 실화면과 물리 입력은 미검증이다.

### UH-1 제작과 조준기 안의 숫자 표시

UH-1 한 개에는 철괴 15개·금괴 6개·레드스톤 8개·유리 4개·관측기 2개·엔더의 눈 1개가 든다. 관측기와 엔더의 눈은 결과 칸 툴팁에서 읽을 수 있다. 공식 직접 허용 49종을 지원한다. 내장 데저트 이글과 HK416D를 포함해 각 조준기의 신규 23조합을 양쪽 생존에서 교체·회수·복원했다. EXP3 색인이 없어도 두 조준기는 독립적으로 장착할 수 있다. M4A1은 기존 해제 우선과 EXP3 저장 규칙을 유지한다.

Fabric은 로컬 아이콘과 접안부를 읽고 1.75배·모델 FOV 35°로 표시한다. 발광 조준점과 text_show의 두 관절을 사용한다. 탄수는 서버가 보낸 탄창과 약실의 합계다. 조준 진행도 0.9부터 2클라이언트 틱마다 최대 256블록을 측정한다. 로드된 구간의 블록과 추적 중인 엔티티까지의 거리를 세 자리로 표시한다. 명중 대상이 없으면 --- m을 표시한다. 예측 가늠점은 사용하지 않는다. 양손의 조준점·문자 투영과 깊이, 로드된 블록과 청크 경계를 자동검사했다. Forge 스텐실·별도 렌즈 합성, 원작의 엔티티 보정 히트박스와 실제 화면·물리 입력은 미검증이다.

UH-1 후속 자동검사에서 가까운 엔티티, 블록 엄폐, 같은 탈것과 관전자 제외, 조준 진행도 0.9의 진입과 2틱 갱신, 해제·장비 교체 초기화를 확인했다. 엔티티의 확장 상자가 미로드 경계에 걸쳐도 엔티티가 위치한 청크가 로드된 경우에만 측정한다. 시험에 월드와 엔티티 대역을 사용했다. 최종 설치본의 클라이언트 틱 경로에서 탄창 200·약실 0은 200, 탄창 100·약실 1은 101로 표시됐으며 예비탄은 합산하지 않았다.

Fabric은 APM4s·UH-1의 조준선과 계기 아이콘 형상을 원작 접안면의 알파 경계에서 자른다. APM4s는 겹치는 접안면 일곱 개의 미세한 깊이 차이와 기존 발광점 깊이·높이 보정을 유지한다. UH-1의 원형 조준선과 아이콘은 같은 `division` 가지에 속한다. 탄수·거리 숫자는 조준기 몸체의 별도 `text` 가지이며 기존 제출과 깊이 검사를 유지한다. 양손·두 깊이의 동일 CPU 3,136표본에서 렌즈 밖 픽셀이 0이 됐다. 추가 경계·반동 14,896표본에서는 각 깊이 범위의 UH-1 한 표본에서 접안면 알파 경계와 0.00020픽셀 이내의 CPU 픽셀이 하나씩 검출됐다. 렌즈 안 누락·추가, 색과 정상 가림 변화는 모두 0이었다. 실제 GPU 화면과 원작 렌즈 합성은 미검증이다.

### ACOG TA31 제작과 확대 조준 표시

공식 레시피는 철괴 10개·자수정 조각 3개·레드스톤 8개로 한 개를 만든다. 공식 직접 허용 44종에 적용한다. 양쪽 생존에서 제작·교체·회수·복원과 M4A1의 해제 우선 및 EXP3 호환을 확인했다. 골든 데저트 이글·M1014·Rhino 357·SPAS-12에서는 TA31 장착 요청을 거절했다.

로컬 모델과 아이콘, 2.5배·모델 FOV 30°, 비조준 높이 보정 0.5를 적용했다. 원본 접안부의 깊이 가림을 사용하고 중앙 조준점과 양옆 표시를 눈 쪽에서 그린다. 양옆 표시에는 접안부 폭에 맞춘 텍스처 좌표를 사용한다. 양손의 투영과 깊이, 높이 감쇠는 자동검사했다. 원작 렌즈의 왜곡·색수차·가장자리·비네팅·색조 합성은 미지원이다. 실제 1인칭 화면과 물리 입력은 미검증이다.

### C79 제작과 확대 조준 표시

C79와 TA31은 철괴 10개·자수정 조각 3개·레드스톤 8개를 사용한다. 제작대는 둘의 전체 ID로 미리보기·제작 토큰·결과 아이템을 각각 결정한다. C79와 TA31은 같은 공식 직접 허용 44종을 지원한다. 두 생존 환경에서 교체·회수·저장 복원과 골든 데저트 이글·M1014·Rhino 357·SPAS-12의 장착 거절을 확인했다. M4A1은 기존 해제 우선과 EXP3 저장 규칙을 유지한다. 둘 중 어느 한쪽의 정의를 빼도 장착품은 보존됐고 남은 한쪽의 제작과 개조는 계속 동작했다.

Fabric은 C79의 로컬 아이콘, 3.75배·모델 FOV 36°와 비조준 높이 보정 1.25를 사용한다. 조준 시 높이 보정은 0으로 줄어든다. 원본 접안부와 발광 조준선의 양손 투영·깊이를 자동검사했다. 원작의 별도 렌즈 왜곡·색수차·비네팅·색조 합성은 미지원이다. 실제 1인칭 화면과 물리 입력은 미검증이다.

세 조준경은 고정 팩의 scope 슬롯과 직접 허용 태그를 품목별로 확인한 44종에 각각 연결했다. 어댑터 경유 조건은 직접 장착에 포함하지 않았다. Paper 비운영자와 Fabric 싱글 생존의 서버 경로에서 신규 66조합씩 장착·교체·회수했고, 환경별로 신규 22장비의 장착 표본과 세 실물 부품을 재접속 및 팩 복구에서 확인했다. 이 세 조준경의 1인칭 조준선은 원작 접안부의 투영 경계에서 자른다. TA31과 QMK152는 기존 포팅의 접안부 깊이 면이 조준선 자체를 가리는 경우에만 같은 화면 위치에서 깊이를 보정한다. 링과 총기의 기존 깊이 검사는 유지한다. 44종·양손·두 깊이 범위의 정지·보행·반동과 경계 비교 5,088표본에서 렌즈 밖 픽셀은 수정 후 0개였다. 렌즈 깊이 면에 가려졌던 TA31 4,364픽셀과 QMK152 10,940픽셀을 복원했다. TA31의 기존 안쪽 픽셀 중 경계 8개가 누락됐고 6개는 색 샘플이 달랐다. C79와 QMK152의 기존 안쪽 누락·추가는 0개였다. 폴더와 ZIP에서 같은 투영을 확인했다. 실제 GPU 화면과 원작 렌즈 합성은 미검증이다.

### QMK152 제작과 확대 조준 표시

QMK152는 철괴 12개·자수정 조각 8개·레드스톤 10개로 1개를 제작한다. 두 생존 환경에서 QMK152·C79·TA31의 미리보기, 제작 토큰, 재료 수량, 지급 ID를 각각 대조했다. 공식 직접 허용 44종에서 개조·원본 부품 회수를 확인했다. 기존 표본과 신규 장비별 재접속 표본으로 저장을 검증했고 골든 데저트 이글·M1014·Rhino 357·SPAS-12의 장착 거절을 확인했다. M4A1은 기존 EXP3 저장과 해제 우선 규칙을 유지한다. QMK152 또는 C79 중 한 정의가 빠져도 기존 장착품을 보존하며 나머지 조준기를 사용할 수 있다.

Fabric은 로컬 모델과 아이콘을 읽어 3.25배 확대, 모델 FOV 50°, 비조준 높이 0.5에서 완전 조준 시 0을 적용한다. 원작은 views에서 2번을 고르며 모델에 둘째 관절이 없어 유일한 scope_view를 사용한다. 원본 접안부와 발광 조준선의 양손 투영 및 깊이 검사를 자동으로 확인했다. 로컬 색인·모델·텍스처·아이콘 누락은 각각 시험했다. 이동 중 접안부 경계는 CPU로 검증했다. 원작의 별도 렌즈 합성은 미지원이다. 실제 1인칭 화면과 물리 입력은 미검증이다.

### MK4ERT 제작과 8배 조준 표시

MK4ERT는 철괴 16개·자수정 조각 8개·발광석 가루 8개·레드스톤 8개로 한 개를 제작한다. 공식 직접 허용 18종 전체에서 제작·교체·회수·저장 복원을 양쪽 생존에서 확인했다. 기존 9종에 AI AWP·FN EVOLYS·HM50B·LoneTrail·M16A4·M700·M95·MRAD·SPR-15 HB를 추가했다. P90과 M4A1은 MK4ERT 장착을 거절했다. M107의 제작 동봉 Contender와 M4A1의 EXP3는 기존 회수·저장 규칙을 유지한다.

Fabric은 로컬 아이콘과 모델의 첫 조준 관절을 읽어 8배 확대, 모델 FOV 25°, 비조준 높이 0.5에서 완전 조준 시 0을 적용한다. 원본 접안부와 발광 조준선의 양손 투영·깊이·근평면을 자동검사했다. 색인·모델·텍스처·아이콘의 개별 누락도 확인했다. 원작의 렌즈 합성과 스텐실 가림은 미지원이다. 실제 1인칭 화면과 물리 입력은 미검증이다.

MK4ERT 호환 18종의 양손과 두 깊이 범위, 조준 진행도 0.85와 완전 조준, 정지·보행·합성 움직임·반동·경계 일부 겹침을 CPU 투영 2,736표본으로 대조했다. 텍스처 알파, 면 방향, 총기·테두리 깊이와 고정 Forge의 접안부 스텐실을 반영했다. 1인칭 조준선은 투명 모서리와 손 렌더의 근평면을 포함한 두 접안면에 맞춰 잘린다. 표본에서 밖에 보이던 픽셀은 2,971,672개에서 0개가 됐다. 기존 렌즈 안에 보이던 6,578,600개 중 표본 경계에서 128개가 빠지고 42개가 더 보였다. 전후 모두 보이는 픽셀의 색은 일치했고 기존 깊이 검사에 가려졌던 픽셀이 다시 드러난 경우는 없었다. 앞선 중심점 집계만으로는 가시성을 판단할 수 없다. 실제 GPU 화면과 원작의 별도 렌즈 합성은 미검증이다. MK4ERT는 기존 PNG 헤더와 1024px 상한을 확인한 뒤 디코딩한 한 이미지로 접안부 마스크와 텍스처 업로드를 처리한다. 원본과 1024px 표본의 폴더형·ZIP형 픽셀이 각각 일치했으며, 상한 초과·손상·누락은 두 형식에서 기존 폴백을 따랐다.

### M16A1 Retro와 SVD 내장 PSO-1

Retro 2X는 철괴 8개와 자수정 조각 1개로 한 개를 제작해 M16A1에만 직접 장착한다. Paper 26.4 비운영자 생존과 Fabric 싱글 생존에서 QMK152와 교체·회수하고 실물 원본과 저장 상태를 복원했다. 조준에는 고정 팩의 3.25배, 모델 FOV 45°, 비조준 높이 0.5를 쓴다.

PSO-1은 SVD의 가상 기본 선택이다. Forge는 제작 시 가상 선택을 기록하고 실물로 교체할 때 그 가상 부품을 인벤토리에 돌려주지 않는다. 이 포팅에서는 SVD의 실물 슬롯이 비면 설치된 로컬 팩의 기본 PSO-1을 다시 표시한다. 제작·지급·실물 저장 대상에서 제외하며, 두 생존 환경에서 MK4ERT·QMK152·Contender가 원본 그대로 회수되는지 확인했다. 호환표의 port_builtin_optic은 실물 직접 장착 및 제작 동봉과 별개의 표시 항목이다.

PSO-1의 8.25배, 모델 FOV 13°, 비조준 높이 1을 적용한다. 팩이 지정한 두 번째 시점은 원작과 같이 유일한 scope_view로 돌아간다. 두 조준기를 표시할 때 총기의 기본 마운트 가지를 숨긴다. 두 조준경의 1인칭 조준선은 원작 접안면의 알파·깊이와 손 렌더의 근평면에 맞춰 자른다. 기존 조준선 가지 선택과 마운트 표시 상태를 유지한다. SVD는 실물 조준경을 해제하면 내장 PSO-1로 복귀하는 경로를 자동검사했다.

### M1866과 Springfield 1873 전용 조준경

두 조준경은 각각 구리괴 16개·철괴 4개·유리 4개로 한 개를 제작한다. 미리보기·제작 토큰·지급 및 저장은 각 부품의 전체 ID를 사용한다. M1866에는 `tacz:scope_1866_4x`, Springfield 1873에는 `tacz:scope_1873_6x`를 직접 장착한다. 두 조합을 Paper 26.4 비운영자 생존과 Fabric 싱글 생존에서 제작·장착·원본 회수·복원했다.

두 환경에서 장착한 채 M1866의 개별 삽입과 순환, Springfield 1873의 한 발 장전을 서버 시험 요청으로 대조했다. M1866의 3단계 경량 탄창과 양쪽 조준경의 장착 상태가 유지됐다.

공식 로컬 팩의 아이콘과 모델을 사용한다. 조준 배율은 각각 3.25배와 6배, 모델 FOV는 둘 다 33°다. 두 전용 조준경은 원본 선 길이를 유지하고 움직이는 접안면에서 자른다. 고정 길이 보정으로 빠졌던 렌즈 안 조준선 구간이 돌아왔다.

네 조준경의 양손·두 깊이 범위와 조준 0.85·완전 조준, 정지·보행·반동·부분 겹침을 CPU 896표본으로 대조했다. 고정 Forge의 확대 경로는 접안면 스텐실 안에서 조준선 가지를 그리고 배경과 렌즈 합성을 별도로 처리한다. 포팅판에서는 선택된 조준선을 보정했다. PSO-1 바깥 픽셀 4개는 접안면 경계 0.00012픽셀 이내였고, 안쪽 누락 106개는 접안면 또는 조준선 경계 0.00204픽셀 이내였다. 안쪽 추가·색 변화·깊이 가림이 풀린 픽셀은 0이었다. 실제 GPU 화면과 원작의 렌즈 합성·배경층은 미검증이다.

후속 검사에서는 접안면 스텐실을 쓰기 전 불투명 테두리의 깊이를 반영했다. 이전 외부 픽셀 수는 접안면 알파 경계만 셌다. Forge는 테두리부터 그리므로 알파를 통과한 픽셀도 앞 테두리에 막히면 스텐실에 기록되지 않는다. Fabric의 네 조준선은 필요한 구간에서만 접안면 깊이까지 뒤로 옮기며, 화면 좌표·UV·기존 근평면 경계를 유지한다. 직전 네 비교 장면에서 테두리에 막혔어야 할 픽셀은 각각 627·918·334·3에서 0이 됐다. 동일 896표본의 전체 값은 217,388→0이고, 전후 공통으로 보이는 조준선의 색 변화는 0이었다. 폴더와 ZIP 결과도 같았다. Forge의 즉시 division 폴백은 조준선의 원래 위치에서 한 번 더 깊이를 검사한다. 기본 렌즈 합성은 스텐실을 재사용하고 이후 조준선을 그릴 때 깊이 검사를 끈다. 이 차이는 두 경로에 공통된 앞 테두리 가림과 구분해 집계했다. GPU 실화면과 원작 합성·배경층은 CPU 검증 범위 밖이다.

원형 반전은 Forge 자체 장착 자세에서 대조해야 한다. Fabric의 선형 위치 보간·보행 자세에 Forge 원형만 적용하면 896표본 중 224개의 121,104픽셀이 원형 밖으로 다시 집계된다. 이는 서로 다른 렌더 경로를 섞은 검사 값이다. 고정 팩은 조준도 0.85에서 X·Y·Z·회전 완화 곡선과 별도의 손 FOV, 소총의 walk_aiming 클립을 사용한다. 조준과 FOV가 안정됐다고 둔 Forge 자체 자세의 지정 보행 네 장면에서는 앞 스텐실을 통과한 조준선이 모두 원형 안에 들었다. SVD는 그중 5,972픽셀이 유지됐다. 독립 광선·평면 교차 계산은 896개 Fabric 기준 표본의 기존 원형 투영과 일치했다. 제품의 조준선 처리는 유지했고 실제 애니메이션 시각 대응·GPU·렌즈 배경 합성은 미검증이다.

후속 CPU 시간축은 같은 입력 시점과 보행 거리, 초당 20틱과 Fabric 가상 응답 지연 0·50ms를 사용한다. 고정 Forge는 실물 부품 슬롯에서 조준 시간 보정값을 읽는다. Retro·M1866·Springfield 1873은 각각 220+20, 190+130, 220+150ms다. 실물 슬롯이 빈 SVD의 내장 PSO-1은 장비 기본 250ms를 쓴다. 이전 비교에 사용한 PSO-1 데이터의 120ms 가산은 해당 내장 경로에서 읽히지 않는다. Forge는 손 위치와 손 FOV를 따로 평활화하고 조준 원형 마스크에는 원시 진행도를 사용한다.

Fabric은 확인된 세 실물 조합의 1인칭 손 자세·손 FOV·조준선 표시에만 같은 가산을 적용한다. 조준 반전, 부품 교체·회수와 조준 도중 팩 표시가 복원될 때 현재 자세에서 이어지며, 슬롯이나 장비를 바꾸면 새 장비 상태를 사용한다. Springfield의 높이 보간과 접안면 깊이 순서를 유지한다. 동일 입력의 60fps 6,688표본과 추가 30/120fps 표본에서 조준선 제출과 실제 중심 가림을 따로 확인했다. Fabric의 제출 기준 0.85와 원작 표시 시간의 차이는 남아 있다. 실제 서버 왕복이나 렌더 스케줄링, GPU 화면과 Forge 렌즈 합성은 미검증이다.

획 단위 후속 검증에서는 M1866의 가로·세로 면과 투영 교점을 따로 검사했다. 내장 PSO-1은 `division0` 텍스처의 불투명한 첫 꺾쇠를 확인했다. 앞선 중심 주변 집계는 근처의 획 일부가 남아도 중심이 보인다고 기록할 수 있었다. 고정 팩의 `renew`에 따라 Fabric 1인칭 M1866은 0~0.85의 세로 smoothstep을, 내장 PSO-1은 가로 ease-out cubic을 적용했다. 재현한 해제 프레임에서 교점과 첫 꺾쇠가 복원됐으며 접안면과 앞 테두리 깊이 판정은 그대로 적용된다. CPU 투영 결과이며 Fabric 조준선 제출이 먼저 끝나는 시간 차이는 별도로 기록했다.

### AUG·P90 내장 조준기와 Kar98 98k 전용 조준경

고정 모델의 AUG는 가는 십자 교점, P90은 두 겹 발광점의 안쪽 점, 98k는 회전된 작은 중앙 면을 사용한다. CPU 검사는 이 표식과 주변 획을 따로 확인했다. Fabric 1인칭에서 AUG와 98k는 손의 최종 자세에서 공식 접안면의 알파 경계에 맞춰 조준선을 자른다. AUG의 정지 자세 기준 길이 자르기는 제거했다. 98k의 기존 접안부 주변 표현과 손 모델 깊이 패스는 유지했고, 원본 접안면은 눈금의 경계에 적용했다. P90은 기존 표시 경로를 유지했다.

깊이 범위별 5,928개 시간 표본 가운데 1,326개에서 획의 전체 투영 범위를 검사했다. 렌즈 밖 픽셀은 AUG 81,459개와 98k 784,632개에서 각각 0개로 줄었다. AUG 앞 테두리 위 픽셀도 19,002개에서 0개가 됐다. 98k에서 앞쪽 깊이 때문에 가려진 16,579픽셀은 동일했고, 접안면 안에서 잘린 획 표본은 1픽셀이 남았다. 접안면과 앞 테두리 검사를 통과한 중앙 표식이 완전히 사라진 표본은 없었다. P90의 외부 픽셀과 허용된 중앙 표시의 누락도 없었다. 다섯 표본에서는 엔진별 자세가 달라 원작 재구성에서 보이는 P90 점이 Fabric 자세의 접안면·앞쪽 경계에 막혔다. 이 결과는 CPU 투영에 한정되며, 실제 반동의 화면 출력·제출 종료 시각과 원작 렌즈 합성은 별도 검증 범위다.

후속 검증에서 두 깊이 범위마다 98k 21개와 P90 5개를 같은 입력으로 다시 확인했다. 98k 21개 모두 반동 중이었고 13개는 완전 조준 상태였다. 16개에서는 기존 접안면 차단을 적용하기 전에 중앙 면이 렌즈 밖에 보였다. 대표 완전 조준 장면은 `shoot_scope` 클립만 빼면 중앙이 보였지만, Fabric 손 반동이나 보행만 각각 빼면 가림이 남았다. Forge 재구성에는 애니메이션 제약 관절, 손 카메라 쿼터니언과 표식 뒤에 그리는 P90 불투명 본체를 추가했다. P90 기존 5개에서 그 본체가 중앙점을 덮은 픽셀은 없었다. Forge의 실시간 카메라 반동 스플라인과 애니메이션 혼합·자세 시점은 근사 범위에 있다. 98k 21개와 P90 완전 조준 반동 4개는 CPU 차이로 남아 제품 반동 자세를 유지했다.

고정 Forge의 ADS 수정자는 실물 98k 조준경의 30ms를 더한다. Fabric 1인칭도 이제 해당 부품을 장착하면 기본 200ms에 30ms를 더한다. 100ms의 완화 진행값은 0.500000에서 0.402729로 바뀌었다. 해제·반전·회수와 재장착·슬롯 초기화·리소스 대체를 확인했고 월드 조준 시간과 완전 조준 자세는 유지됐다. P90은 내장 조준기 기본 180ms를 유지하며 고정 팩 `renew`의 세로 이동 곡선을 사용해 진행도 0.85까지 높이 이동을 마친다. 지정 반전 216.667ms에서는 진행도 0.90에서 기존 테두리 깊이를 통과한 안쪽 점이 0픽셀에서 2픽셀로 돌아왔다.

양손과 두 깊이 범위에서 30·60·120fps의 일치 입력 34,656프레임을 CPU로 대조했다. 98k와 P90에서 렌즈 밖 픽셀이 추가되지 않았다. 98k의 획 1픽셀은 제출 삼각형 경계에서 0.000006픽셀 이내이고 접안면 경계에서 23픽셀 넘게 떨어져 CPU 래스터 허용 오차로 분류했다. 120fps 대조용 AUG의 렌즈 밖 2픽셀은 각 깊이에서 수정 전후 동일하게 재현됐다. 폴더와 ZIP은 같은 자세와 단일 디코딩을 확인했다. 실제 GPU·원작 렌즈 합성·물리 입력은 미검증이다.

### RMR·SRO 권총형 조준기

두 품목은 각각 철괴 4개와 레드스톤 가루 1개로 한 개를 제작한다. 미리보기·선택 토큰·결과와 실물 부품 저장을 각각 전체 ID로 구분한다. 공식 직접 장착 8종을 포팅판에서 지원한다. CZ75·HK Mk23·M9A4·P320·TEC-9·Timeless 50은 건팩 경로를 사용한다. 내장 Glock 17과 B93R은 기존 장비 ID와 조작을 유지하며 실물 조준기의 공용 교환·저장을 사용한다. Paper 26.4 비운영자와 Fabric 26.4 싱글 생존에서 기존 12조합과 새 내장 4조합을 각각 확인했다.

Fabric은 로컬 팩의 별도 아이콘과 모델, scope_pos/scope_view, 1.25배와 모델 FOV 45°를 사용한다. 이전 가림 수치 38/48은 합성 이동 입력에서 조준점 면의 **중심**을 비교한 결과다. 같은 입력의 픽셀을 UV·텍스처 알파와 깊이로 다시 검사하니, 각 깊이 범위에서 완전 조준 합성 표본 24개 중 12개는 전부 가려지고 12개는 일부가 남았다. 차단한 면은 총기 본체가 아니라 불투명한 조준기 테두리였다. 해당 표본에서 투명 픽셀과 뒷면이 가림을 만든 사례는 없었다.

제품의 26.4 보행 변환을 보행 위상 8개로 재생한 결과, 완전 조준에서 192개 모두 조준점이 가려지지 않았다. 조준 진행도 0.85에서는 192개 중 16개에서 테두리가 일부를 가렸으며 전부 가려진 경우는 없었다. Forge 원본의 접안부 스텐실과 그 뒤 몸체를 그리는 순서를 같은 투영에 적용한 CPU 비교에서는 렌즈 안 가림 차이가 없었다. Fabric 1인칭에서 RMR·SRO의 조준점만 최종 손 자세와 로컬 접안부 형상에 맞춰 자른다. 렌즈 경계에 걸치면 위치와 텍스처 좌표를 함께 보간하고 기존 깊이 검사를 사용한다. SRO의 겹치는 접안부 면은 모델을 불러올 때 한 번 합친다.

조준기·장비 12조합, 양손, 두 깊이 범위에서 같은 보행·반동 표본을 재생한 결과, 수정 후 렌즈 밖에 표시된 픽셀은 없었다. 깊이 범위별로 수정 전 완전 조준은 192개 중 160개에 6,984픽셀, 조준 진행도 0.85에서는 192개 중 180개에 6,435픽셀이 렌즈 밖에 있었다. CPU 비교에서 테두리 가림은 같았다. 경계를 천천히 지나는 시험에서도 12조합과 양손 모두 조준점의 안쪽 조각을 남겼다. 깊이 범위마다 원래 조준점 외곽에서 0.00006픽셀 이내인 표본 중심 8개는 CPU 래스터 경계 반올림에 따라 포함 여부가 갈렸다. 내장 장비 4조합도 양손과 두 깊이 범위에서 1.25배·모델 FOV 45°, 정지·보행·반동·부분 겹침을 자동검사했다. 깊이 범위별로 반동의 렌즈 밖 2,356픽셀(완전 조준)과 2,258픽셀(조준 진행도 0.85)이 각각 0으로 줄었고 렌즈 안 누락과 테두리 깊이 변화는 없었다. 실제 게임 프레임·GPU 출력·물리 입력은 미검증이다. 다른 조준기의 렌더 경로는 기존과 같다.

### 권총형 ACRO·DeltaPoint

두 품목은 철괴 4개와 레드스톤 가루 1개로 각각 한 개를 만든다. ACRO·DeltaPoint·RMR·SRO는 선택 토큰과 미리보기, 지급·저장에 서로 다른 전체 ID를 사용한다. 신규 두 조준기 모두 공식 직접 장착 8종을 지원한다. 양쪽 생존에서 각각 새 16조합의 장착·교환·회수·복원과 원본 부품 정보를 확인했다. 기존 RMR·SRO와 M4A1 EXP3도 회귀 검사했다.

Fabric은 로컬 아이콘과 `scope_view`, 1.25배·모델 FOV 45°를 사용한다. ACRO는 앞뒤로 떨어진 접안면 중 앞면을, DeltaPoint는 기울어진 접안면을 기준으로 자른다. 원래 조준점 투영과 테두리 깊이 검사를 사용한다. 양손·부분 겹침·보행·반동은 CPU 투영으로 확인했다. 실제 GPU 화면과 물리 입력은 미검증이다.

원작 변형 선택은 장착 부품 ID에 사용할 수 있는 변형인지 확인한 뒤 부품에 `Variant`를 기록하여 다시 장착한다. 고정 팩의 소총형 ACRO 2배와 DeltaPoint 1.5배는 별도 ID와 표시 정의가 있으며 단독 제작법은 없다. DeltaPoint의 소총형 변형용 표시·데이터도 있으나 대응하는 변형 색인은 이 고정 팩에서 확인되지 않았다. 소총형 부품과 변형 선택은 현재 지원 범위 밖이다.

### 권총형 FastFire·PK-06

공식 직접 호환 8종에서 부착물 제작대의 철괴 4개와 레드스톤 가루 1개로 각각 한 개를 제작했다. RMR·SRO·ACRO·DeltaPoint를 포함한 여섯 품목은 전체 ID별 선택·미리보기·제작 토큰·지급·저장을 구분한다. Paper와 Fabric 싱글 생존에서 각각 16개 신규 조합의 장착·교체·회수·복원과 부품 정보 보존을 확인했다. 소총형은 이번 제작·개조 범위 밖이다.

Fabric은 공식 로컬 아이콘과 조준 위치를 사용한다. FastFire는 1.25배, PK-06은 1.5배이며 모델 FOV는 두 품목 모두 45°다. 양손과 두 깊이 범위에서 정지·보행·반동·경계 부분 겹침을 CPU 투영으로 확인했다. 기존 권총형 접안부 클리핑으로 렌즈 안 조준점과 정상 테두리를 보존했다. 실제 GPU 화면은 미검증이다.

### InfiTac FMP13

공식 레시피는 철괴 6개·자수정 조각 2개·레드스톤 가루 8개·발광석 가루 6개·버섯불 4개로 한 개를 지급한다. 공식 권총형 조준기 직접 호환 8종에서 Paper와 Fabric 싱글 생존 각각 제작·장착·기존 조준기와 교체·회수·저장 복원을 확인했다.

Fabric은 로컬 아이콘과 외형, 1.25배·모델 FOV 45° 및 접안부와 발광 조준점을 사용한다. 양손과 두 깊이 범위의 CPU 투영 19,904표본에서 렌즈 밖 표식은 없었다. TEC-9의 경계에서 약 0.0011픽셀 이내인 표본 네 건은 각각 한 픽셀이 잘렸다. 고정 팩은 scope=true, sight=false, THERMAL_IRONBOW를 지정한다. 포팅판의 기본 표시에서는 조준경 안의 월드 색상을 그대로 쓰며, 원작의 장면 깊이 기반 열화상 및 렌즈 후처리와 실제 GPU 화면은 이 검증의 범위 밖이다.

### T1

공식 레시피는 철괴 4개·레드스톤 가루 1개·유리 1개로 한 개를 지급한다. 공식 직접 허용 태그가 있는 일반 데저트 이글, 골든 데저트 이글, Taurus 500에 연결했다. 양쪽 생존 시험에서 3종의 장착·회수·복원을 검사했다. 골든은 기존 T2와 교환하고 경량 탄창과 부품 메타데이터를 보존했다. 일반과 골든의 탄약 ID는 각각 `tacz:50ae`와 `tacz:357mag`다.

Fabric은 공식 로컬 모델과 접안부, 1.5배·모델 FOV 35°를 사용한다. 양손의 조준점과 접안부를 CPU 투영으로 비교했다. 실제 GPU 화면은 미검증이다. PK-06 데이터 파일과 FMP13 색인의 개별 누락은 공용 회귀 검사에서 따로 대조했다.

### Scout

공식 색인 `tacz:scope_standard_8x`가 참조하는 `scope_scout_data`와 `scope_scout_display`를 사용한다. 철괴 18개와 자수정 조각·발광석 가루·레드스톤 가루 각 8개를 사용해 한 개를 제작한다. 공식 직접 허용 19종 전체에서 제작·교체·회수·복원을 양쪽 생존으로 확인했다. P90은 Scout을 회수하면 빈 실물 슬롯에서 공식 내장 조준 표시로 돌아간다. MRAD는 처음부터 실물 슬롯이 비어 있다.

로컬 팩의 두 배율 4.5배·10배와 모델 FOV 40°·25°를 적용한다. 두 선택의 view 2에는 별도 위치가 없어 단일 `scope_view`를 쓰고 비조준 높이 보정 1을 적용한다. 조준 중 `V`로 배율을 전환한다. 원작 Forge는 장착 부품의 `ZoomNumber`에 선택을 저장한다. 포팅판도 실물 Scout에 배율을 저장하며 이전 저장품의 기본값은 4.5배다. 지원 클라이언트와 서버의 선택 요청은 현재 접속·장비·핫바 슬롯·장착 부품의 갱신 표식에 묶인다. 이전 서버에 접속하면 종전처럼 클라이언트 표시에서만 전환한다.

Paper 26.4와 Fabric 26.4 생존 시험에서 4.5배·10배로 설정한 Scout 두 개를 AI AWP와 M700 사이에 옮기고 재시작 및 팩 복구 뒤에도 배율을 확인했다. 중복 및 이전 요청은 거절됐고 부품 이름·설명·태그, 장비 상태·확장 탄창·예비탄이 보존됐다. Java 21 Paper 1.21.4에서는 19종 모두에서 10배로 저장한 실물 부품의 PDC 왕복을 확인했다.

공식 로컬 조준선과 접안부를 양손·두 배율의 CPU 투영으로 확인했다. 원작 렌즈 후처리와 실제 GPU 화면은 검증 범위 밖이다.

## 다음 구현 순서

1. **기존 거래를 재사용할 조준경과 탄창 조합**. Contender를 단독 제작 대상으로 검증했다. 552는 건팩 장비와 M4A1의 개조·표시 경로에서 검증했다. 다음 공식 조준경에도 같은 거래·저장 검사를 적용한다. 탄창은 이미 제작 가능한 네 계열 내에서 호스트별 용량·장전시간·저장 복원이 확인되는 조합부터 추가한다.
2. **개머리판과 가상 부품 동작**. 실제 아이템 교환과 가상 표시 토글을 분리한다. 기존 기본 동봉·내장 덮개·접힘 상태를 보존하며 허용 목록과 모델 전환을 대조한다. 변형·숨김 ID는 획득 경로 확인 이후에 판단한다.
3. **새 슬롯과 기능적 효과**. 총구·그립·레이저·양각대, 탄약 효과와 어댑터는 슬롯 상태·서버 효과 합성·로컬 표시를 각각 검증한다. 기존 수량 정산과 월드 검증이 필요한 효과는 별도 단계로 진행한다.

## 전체 부착물 ID

태그 허용은 공식 직접 조건의 호스트 수다. 포팅판 직접 수는 현재 개조 판정의 호스트 수다. 효과 열의 기재는 포팅판 전용 경로 범위를 나타낸다.

| 전체 ID | 슬롯 | 공식 획득 근거 | 공식 직접 / 포팅 직접 | 포팅판 제작 검증 | 표시·효과 범위 |
| --- | --- | --- | ---: | --- | --- |
| `tacz:ammo_mod_fmj` | `extended_mag` | `tacz:attachments/ammo_mod_fmj` | 65 / 0 | — | 전용 경로 미확인 |
| `tacz:ammo_mod_he` | `extended_mag` | `tacz:attachments/ammo_mod_he` | 18 / 0 | — | 전용 경로 미확인 |
| `tacz:ammo_mod_hp` | `extended_mag` | `tacz:attachments/ammo_mod_hp` | 65 / 0 | — | 전용 경로 미확인 |
| `tacz:ammo_mod_i` | `extended_mag` | `tacz:attachments/ammo_mod_i` | 65 / 0 | — | 전용 경로 미확인 |
| `tacz:ammo_mod_overpressure_recoil` | `extended_mag` | `tacz:attachments/ammo_mod_overpressure_recoil` | 1 / 0 | — | 전용 경로 미확인 |
| `tacz:ammo_mod_slug` | `extended_mag` | `tacz:attachments/ammo_mod_slug` | 7 / 0 | — | 전용 경로 미확인 |
| `tacz:bayonet_6h3` | `muzzle` | `tacz:attachments/bayonet_6h3` | 1 / 0 | — | 전용 경로 미확인 |
| `tacz:bayonet_m9` | `muzzle` | `tacz:attachments/bayonet_m9` | 6 / 0 | — | 전용 경로 미확인 |
| `tacz:deagle_golden_long_barrel` | `muzzle` | `tacz:attachments/deagle_golden_long_barrel` | 1 / 0 | — | 전용 경로 미확인 |
| `tacz:extended_mag_1` | `extended_mag` | `tacz:attachments/extended_mag_1` | 29 / 22 | 양쪽에서 1개 제작·복원 | 호스트별 탄창 단계·장전 |
| `tacz:extended_mag_2` | `extended_mag` | `tacz:attachments/extended_mag_2` | 29 / 22 | 양쪽에서 1개 제작·복원 | 호스트별 탄창 단계·장전 |
| `tacz:extended_mag_3` | `extended_mag` | `tacz:attachments/extended_mag_3` | 29 / 22 | 양쪽에서 1개 제작·복원 | 호스트별 탄창 단계·장전 |
| `tacz:grip_cobra` | `grip` | `tacz:attachments/grip_cobra` | 25 / 0 | — | 전용 경로 미확인 |
| `tacz:grip_cqr` | `grip` | 숨김·태그 | 25 / 0 | — | 전용 경로 미확인 |
| `tacz:grip_magpul_afg` | `grip` | `tacz:attachments/grip_magpul_afg` | 25 / 0 | — | 전용 경로 미확인 |
| `tacz:grip_magpul_afg_2` | `grip` | `tacz:attachments/grip_magpul_afg_2` | 25 / 0 | — | 전용 경로 미확인 |
| `tacz:grip_osovets_black` | `grip` | `tacz:attachments/grip_osovets_black` | 26 / 0 | — | 전용 경로 미확인 |
| `tacz:grip_rk0` | `grip` | `tacz:attachments/grip_rk0` | 26 / 0 | — | 전용 경로 미확인 |
| `tacz:grip_rk1_b25u` | `grip` | `tacz:attachments/grip_rk1_b25u` | 26 / 0 | — | 전용 경로 미확인 |
| `tacz:grip_rk6` | `grip` | `tacz:attachments/grip_rk6` | 26 / 0 | — | 전용 경로 미확인 |
| `tacz:grip_se_5` | `grip` | `tacz:attachments/grip_se_5` | 25 / 0 | — | 전용 경로 미확인 |
| `tacz:grip_td` | `grip` | `tacz:attachments/grip_td` | 26 / 0 | — | 전용 경로 미확인 |
| `tacz:grip_troy` | `grip` | `tacz:attachments/grip_troy` | 25 / 0 | — | 전용 경로 미확인 |
| `tacz:grip_vertical_military` | `grip` | `tacz:attachments/grip_vertical_military` | 26 / 0 | — | 전용 경로 미확인 |
| `tacz:grip_vertical_ranger` | `grip` | `tacz:attachments/grip_vertical_ranger` | 26 / 0 | — | 전용 경로 미확인 |
| `tacz:grip_vertical_talon` | `grip` | `tacz:attachments/grip_vertical_talon` | 26 / 0 | — | 전용 경로 미확인 |
| `tacz:laser_compact` | `laser` | `tacz:attachments/laser_compact` | 32 / 0 | — | 전용 경로 미확인 |
| `tacz:laser_lopro` | `laser` | `tacz:attachments/laser_lopro` | 22 / 0 | — | 전용 경로 미확인 |
| `tacz:laser_ngal` | `laser` | `tacz:attachments/laser_ngal` | 22 / 0 | — | 전용 경로 미확인 |
| `tacz:laser_nightstick` | `laser` | `tacz:attachments/laser_nightstick` | 32 / 0 | — | 전용 경로 미확인 |
| `tacz:laser_peq15` | `laser` | 숨김·태그 | 22 / 0 | — | 전용 경로 미확인 |
| `tacz:laser_peq6` | `laser` | `tacz:attachments/laser_peq6` | 1 / 0 | — | 전용 경로 미확인 |
| `tacz:light_extended_mag_1` | `extended_mag` | `tacz:attachments/light_extended_mag_1` | 17 / 11 | 양쪽에서 1개 제작·복원 | 호스트별 탄창 단계·장전 |
| `tacz:light_extended_mag_2` | `extended_mag` | `tacz:attachments/light_extended_mag_2` | 17 / 11 | 양쪽에서 1개 제작·복원 | 호스트별 탄창 단계·장전 |
| `tacz:light_extended_mag_3` | `extended_mag` | `tacz:attachments/light_extended_mag_3` | 17 / 11 | 양쪽에서 1개 제작·복원 | 호스트별 탄창 단계·장전 |
| `tacz:muzzle_brake_cthulhu` | `muzzle` | `tacz:attachments/muzzle_brake_cthulhu` | 37 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_brake_cyclone_d2` | `muzzle` | `tacz:attachments/muzzle_brake_cyclone_d2` | 37 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_brake_mastiff_sg` | `muzzle` | `tacz:attachments/muzzle_brake_mastiff_sg` | 5 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_brake_pioneer` | `muzzle` | `tacz:attachments/muzzle_brake_pioneer` | 37 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_brake_timeless50` | `muzzle` | `tacz:attachments/muzzle_brake_timeless50` | 1 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_brake_trex` | `muzzle` | `tacz:attachments/muzzle_brake_trex` | 37 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_choke_sg` | `muzzle` | `tacz:attachments/muzzle_choke_sg` | 5 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_compensator_trident` | `muzzle` | `tacz:attachments/muzzle_compensator_trident` | 37 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_silencer_knight_qd` | `muzzle` | `tacz:attachments/muzzle_silencer_knight_qd` | 39 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_silencer_mirage` | `muzzle` | `tacz:attachments/muzzle_silencer_mirage` | 14 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_silencer_phantom_s1` | `muzzle` | `tacz:attachments/muzzle_silencer_phantom_s1` | 40 / 0 | — | 일부 내장 외형 |
| `tacz:muzzle_silencer_ptilopsis` | `muzzle` | `tacz:attachments/muzzle_silencer_ptilopsis` | 14 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_silencer_sg` | `muzzle` | `tacz:attachments/muzzle_silencer_sg` | 5 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_silencer_socom_rc1` | `muzzle` | `tacz:attachments/muzzle_silencer_socom_rc1` | 39 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_silencer_ursus` | `muzzle` | `tacz:attachments/muzzle_silencer_ursus` | 39 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_silencer_vulture` | `muzzle` | `tacz:attachments/muzzle_silencer_vulture` | 3 / 0 | — | 전용 경로 미확인 |
| `tacz:muzzle_silencer_wraith` | `muzzle` | `tacz:attachments/muzzle_silencer_wraith` | 14 / 0 | — | 전용 경로 미확인 |
| `tacz:oem_barrel_cannon` | `muzzle` | 가상·내장 | 1 / 0 | — | 전용 경로 미확인 |
| `tacz:oem_grip_cover` | `grip` | 가상·내장 | 4 / 0 | — | 일부 내장 외형 |
| `tacz:oem_m16a1_handguard_a2` | `grip` | 가상·내장 | 1 / 0 | — | 전용 경로 미확인 |
| `tacz:oem_m1897_bayonet` | `muzzle` | 가상·내장 | 1 / 0 | — | 전용 경로 미확인 |
| `tacz:oem_side_cover` | `laser` | 가상·내장 | 4 / 0 | — | 일부 내장 외형 |
| `tacz:oem_sight_1` | `scope` | 가상·내장 | 1 / 0 | — | 전용 경로 미확인 |
| `tacz:oem_sight_2` | `scope` | 가상·내장 | 1 / 0 | — | 전용 경로 미확인 |
| `tacz:oem_sight_aug` | `scope` | 가상·내장 | 1 / 0 | — | 전용 경로 미확인 |
| `tacz:oem_sight_hk` | `scope` | 가상·내장 | 1 / 0 | — | 전용 경로 미확인 |
| `tacz:oem_stock_heavy` | `stock` | 가상·내장 | 8 / 0 | — | 일부 내장 외형 |
| `tacz:oem_stock_light` | `stock` | 가상·내장 | 8 / 0 | — | 일부 내장 외형 |
| `tacz:oem_stock_removed` | `stock` | 태그·획득 미검증 | 7 / 0 | — | 전용 경로 미확인 |
| `tacz:oem_stock_tactical` | `stock` | 가상·내장 | 12 / 0 | — | 일부 내장 외형 |
| `tacz:oem_stock_unfolded` | `stock` | 가상·내장 | 3 / 0 | — | 일부 내장 외형 |
| `tacz:scope_1866_4x` | `scope` | `tacz:attachments/scope_1866_4x` | 1 / 1 | M1866 전용 제작·회수·복원 | 3.25배·모델 FOV 33°, 양손 투영·깊이 자동검사 |
| `tacz:scope_1873_6x` | `scope` | `tacz:attachments/scope_1873_6x` | 1 / 1 | Springfield 1873 전용 제작·회수·복원 | 6배·모델 FOV 33°, 양손 투영·깊이 자동검사 |
| `tacz:scope_98k` | `scope` | `tacz:attachments/scope_98k` | 1 / 1 | 양쪽에서 1개 제작·복원 | 조준 표시·확대 |
| `tacz:scope_acog_ta31` | `scope` | `tacz:attachments/scope_acog_ta31` | 44 / 44 | 양쪽 생존에서 1개 제작·개조·원본 회수 및 재접속 표본 확인 | 2.5배·모델 FOV 30°, 조준점·접안부 자동검사. 원작 렌즈 합성 미지원 |
| `tacz:scope_amg_10` | `scope` | `tacz:attachments/scope_amg_10` | 44 / 0 | — | 전용 경로 미확인 |
| `tacz:scope_aug_default` | `scope` | 가상·내장 | 1 / 0 | — | 내장 조준 표시·확대 |
| `tacz:scope_c79` | `scope` | `tacz:attachments/scope_c79` | 44 / 44 | 양쪽 생존에서 1개 제작·개조·원본 회수 및 재접속 표본 확인 | 3.75배·모델 FOV 36°, 높이 1.25→0. 조준선·접안부 자동검사 |
| `tacz:scope_contender` | `scope` | `tacz:attachments/scope_contender` · 6종 동봉 | 24 / 24 | 양쪽에서 1개 제작 및 24종 장착·교체·회수·복원 | 4.25배·모델 FOV 36°, 양손 투영 및 폴백 자동검사 |
| `tacz:scope_elcan_4x` | `scope` | `tacz:attachments/scope_elcan_4x` | 44 / 0 | — | 전용 경로 미확인 |
| `tacz:scope_hamr` | `scope` | `tacz:attachments/scope_hamr` | 44 / 0 | — | 전용 경로 미확인 |
| `tacz:scope_lpvo_1_6` | `scope` | `tacz:attachments/scope_lpvo_1_6` | 44 / 0 | — | 전용 경로 미확인 |
| `tacz:scope_mk4ert` | `scope` | `tacz:attachments/scope_mk4ert` | 18 / 18 | 양쪽에서 1개 제작·복원 | 8배·모델 FOV 25°, 높이 0.5→0. 양손 투영·접안부·근평면 자동검사 |
| `tacz:scope_mk5hd` | `scope` | `tacz:attachments/scope_mk5hd` | 18 / 0 | — | 전용 경로 미확인 |
| `tacz:scope_pso_1` | `scope` | 가상·내장 | 1 / 0 | SVD의 기본 표시 · 실물 없음 | 8.25배·모델 FOV 13°, 양손 투영·깊이 자동검사 |
| `tacz:scope_qmk152` | `scope` | `tacz:attachments/scope_qmk152` | 44 / 44 | 양쪽 생존에서 1개 제작·개조·원본 회수 및 재접속 표본 확인 | 3.25배·모델 FOV 50°, 높이 0.5→0. 움직임 투영·접안부 깊이 자동검사 |
| `tacz:scope_reap_ir` | `scope` | `tacz:attachments/scope_reap_ir` | 44 / 0 | — | 전용 경로 미확인 |
| `tacz:scope_retro_2x` | `scope` | `tacz:attachments/scope_retro_2x` | 1 / 1 | M16A1에서 양쪽 교체·회수·복원 | 3.25배·모델 FOV 45°, 양손 투영·깊이 자동검사 |
| `tacz:scope_standard_8x` | `scope` | `tacz:attachments/scope_standard_8x` | 19 / 19 | 양쪽 생존에서 19종 교체·회수·복원 | 4.5배·10배 / 모델 FOV 40°·25°, 부품별 배율 저장과 접안부 자동검사 |
| `tacz:scope_vudu` | `scope` | `tacz:attachments/scope_vudu` | 44 / 0 | — | 전용 경로 미확인 |
| `tacz:scope_xl50` | `scope` | `tacz:attachments/scope_xl50` | 18 / 0 | — | 전용 경로 미확인 |
| `tacz:scope_xm157` | `scope` | `tacz:attachments/scope_xm157` | 44 / 0 | — | 전용 경로 미확인 |
| `tacz:shotgun_extended_mag_1` | `extended_mag` | `tacz:attachments/shotgun_extended_mag_1` | 4 / 2 | 양쪽에서 1개 제작·복원 | 호스트별 탄창 단계·장전 |
| `tacz:shotgun_extended_mag_2` | `extended_mag` | `tacz:attachments/shotgun_extended_mag_2` | 4 / 2 | 양쪽에서 1개 제작·복원 | 호스트별 탄창 단계·장전 |
| `tacz:shotgun_extended_mag_3` | `extended_mag` | `tacz:attachments/shotgun_extended_mag_3` | 4 / 2 | 양쪽에서 1개 제작·복원 | 호스트별 탄창 단계·장전 |
| `tacz:sight_1p87` | `scope` | `tacz:attachments/sight_1p87` | 49 / 49 | 양쪽 생존 제작·교체·원본 회수 및 신규 조합 재접속 복원 | 조준 표시·확대 |
| `tacz:sight_552` | `scope` | `tacz:attachments/sight_552` | 49 / 49 | 양쪽 생존에서 제작·교체·원본 회수와 신규 전 조합 재접속 복원 | 조준 표시·확대 |
| `tacz:sight_acro_pistol` | `scope` | `tacz:attachments/sight_acro_pistol` | 8 / 8 | 양쪽에서 1개 제작·8종 교체·회수·복원 | 1.25배·모델 FOV 45°, 양손 투영·가림 자동검사 |
| `tacz:sight_acro_rifle` | `scope` | 소총형 변형 | 49 / 0 | — | 전용 경로 미확인 |
| `tacz:sight_apm4s` | `scope` | `tacz:attachments/sight_apm4s` | 49 / 49 | 양쪽에서 1개 제작·복원 | 2배 조준·모델 FOV 38°. 접안부 경계 CPU 확인 |
| `tacz:sight_coyote` | `scope` | `tacz:attachments/sight_coyote` | 49 / 49 | 양쪽 생존 제작·교체·원본 회수 및 신규 조합 재접속 복원 | 조준 표시·확대 |
| `tacz:sight_deltapoint_pistol` | `scope` | `tacz:attachments/sight_deltapoint_pistol` | 8 / 8 | 양쪽에서 1개 제작·8종 교체·회수·복원 | 1.25배·모델 FOV 45°, 양손 투영·가림 자동검사 |
| `tacz:sight_deltapoint_rifle` | `scope` | 소총형 변형 | 49 / 0 | — | 전용 경로 미확인 |
| `tacz:sight_exp3` | `scope` | `tacz:attachments/sight_exp3` | 49 / 49 | 양쪽 생존에서 제작·교체·원본 회수와 신규 전 조합 재접속 복원 | 조준 표시·확대 |
| `tacz:sight_fastfire_pistol` | `scope` | `tacz:attachments/sight_fastfire_pistol` | 8 / 8 | 양쪽에서 1개 제작·8종 교체·회수·복원 | 1.25배·모델 FOV 45°, 양손 투영·가림 자동검사 |
| `tacz:sight_fastfire_rifle` | `scope` | 소총형 변형 | 49 / 0 | — | 전용 경로 미확인 |
| `tacz:sight_infitac_fmp13` | `scope` | `tacz:attachments/sight_infitac_fmp13` | 8 / 8 | 한 개 제작, 양쪽 생존에서 직접 호환 8종 교환·회수·복원 | 1.25배·모델 FOV 45°, 접안부·발광점 자동검사, 열화상·렌즈 후처리 미지원 |
| `tacz:sight_okp7` | `scope` | `tacz:attachments/sight_okp7` | 49 / 49 | 양쪽 생존 제작·교체·원본 회수 및 신규 조합 재접속 복원 | 조준 표시·확대 |
| `tacz:sight_p90` | `scope` | 가상·내장 | 1 / 0 | — | 내장 조준 표시·확대 |
| `tacz:sight_pk06_pistol` | `scope` | `tacz:attachments/sight_pk06_pistol` | 8 / 8 | 양쪽에서 1개 제작·8종 교체·회수·복원 | 1.5배·모델 FOV 45°, 양손 투영·가림 자동검사 |
| `tacz:sight_pk06_rifle` | `scope` | 소총형 변형 | 49 / 0 | — | 전용 경로 미확인 |
| `tacz:sight_rmr_dot` | `scope` | `tacz:attachments/sight_rmr_dot` | 8 / 8 | 양쪽에서 1개 제작·8종 교체·회수·복원 | 1.25배·모델 FOV 45°, 양손 투영·가림 자동검사 |
| `tacz:sight_sro_dot` | `scope` | `tacz:attachments/sight_sro_dot` | 8 / 8 | 양쪽에서 1개 제작·8종 교체·회수·복원 | 1.25배·모델 FOV 45°, 양손 투영·가림 자동검사 |
| `tacz:sight_srs_02` | `scope` | `tacz:attachments/sight_srs_02` | 49 / 49 | 양쪽 생존 제작·교체·원본 회수 및 신규 조합 재접속 복원 | 조준 표시·확대 |
| `tacz:sight_t1` | `scope` | `tacz:attachments/sight_t1` | 3 / 3 | 한 개 제작, 양쪽 생존에서 3종 장착·회수·복원 | 1.5배·모델 FOV 35°, 로컬 접안부와 조준점 자동검사 |
| `tacz:sight_t2` | `scope` | `tacz:attachments/sight_t2` | 49 / 49 | 양쪽 생존에서 제작·교체·원본 회수와 신규 전 조합 재접속 복원 | 조준 표시·확대 |
| `tacz:sight_uh1` | `scope` | `tacz:attachments/sight_uh1` | 49 / 49 | 양쪽에서 1개 제작·복원 | 1.75배·모델 FOV 35°, 조준선·아이콘 경계와 별도 탄수·거리. CPU 확인 |
| `tacz:sniper_extended_mag_1` | `extended_mag` | `tacz:attachments/sniper_extended_mag_1` | 5 / 4 | 양쪽에서 1개 제작·복원 | 호스트별 탄창 단계·장전 |
| `tacz:sniper_extended_mag_2` | `extended_mag` | `tacz:attachments/sniper_extended_mag_2` | 5 / 4 | 양쪽에서 1개 제작·복원 | 호스트별 탄창 단계·장전 |
| `tacz:sniper_extended_mag_3` | `extended_mag` | `tacz:attachments/sniper_extended_mag_3` | 5 / 4 | 양쪽에서 1개 제작·복원 | 호스트별 탄창 단계·장전 |
| `tacz:stock_ak12` | `stock` | `tacz:attachments/stock_ak12` | 27 / 0 | — | 전용 경로 미확인 |
| `tacz:stock_carbon_bone_c5` | `stock` | `tacz:attachments/stock_carbon_bone_c5` | 27 / 0 | — | 전용 경로 미확인 |
| `tacz:stock_heavy_ctr` | `stock` | `tacz:attachments/stock_heavy_ctr` | 27 / 0 | — | 전용 경로 미확인 |
| `tacz:stock_heavy_spas_12` | `stock` | `tacz:attachments/stock_heavy_spas_12` | 1 / 0 | — | 전용 경로 미확인 |
| `tacz:stock_hk_slim_line` | `stock` | `tacz:attachments/stock_hk_slim_line` · 1종 동봉 | 27 / 1 | 양쪽에서 1개 제작·복원 | 부착 모델 · 수치 효과 별도 |
| `tacz:stock_m4ss` | `stock` | `tacz:attachments/stock_m4ss` · 1종 동봉 | 27 / 1 | 양쪽에서 1개 제작·복원 | 부착 모델 · 수치 효과 별도 |
| `tacz:stock_militech_b5` | `stock` | `tacz:attachments/stock_militech_b5` · 1종 동봉 | 27 / 1 | 양쪽에서 1개 제작·복원 | 부착 모델 · 수치 효과 별도 |
| `tacz:stock_moe` | `stock` | `tacz:attachments/stock_moe` | 27 / 0 | — | 전용 경로 미확인 |
| `tacz:stock_psg` | `stock` | 가상·내장 | 5 / 0 | — | 전용 경로 미확인 |
| `tacz:stock_ripstock` | `stock` | `tacz:attachments/stock_ripstock` | 27 / 0 | — | 전용 경로 미확인 |
| `tacz:stock_sba3` | `stock` | `tacz:attachments/stock_sba3` | 27 / 0 | — | 전용 경로 미확인 |
| `tacz:stock_tactical_ar` | `stock` | `tacz:attachments/stock_tactical_ar` | 27 / 0 | — | 전용 경로 미확인 |
| `tacz:stock_tactical_spas_12` | `stock` | `tacz:attachments/stock_tactical_spas_12` | 1 / 0 | — | 전용 경로 미확인 |
