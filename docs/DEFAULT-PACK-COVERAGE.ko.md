# 고정 기본팩 제작대 대조표

[EN](DEFAULT-PACK-COVERAGE.md) / **한국어**

공개 main `770c91d` 이후의 AK-12·AK-74M과 545x39까지 공식 TaCZ `1.2.0-hotfix-forge-mc1.20.1`과 대조했다. 기준 원본 SHA-256은 `6b26506e73cfbc8ad56c39d4da09b9463dfa7e23b8b13389b80354e526548f5d`다. 이전 세 장비 대조표는 당시 기록이다. [이전 대조표](FEATURE-COVERAGE.ko.md) · [실게임 근거](VERIFICATION.ko.md)

공식 JAR의 전체 ID를 제품의 `GunPackCatalog` 및 최신 클라이언트용 `WorkbenchSelection`과 대조했다. 색인은 총기 70종·탄종 25종이고 해석된 정의는 69종·25종이다. 제작대 목록은 `tacz:ak12`와 `tacz:ak74m`을 포함해 총기 25종·탄종 25종이다.

양 환경에서 제작·장착·장전·저장 복원까지 확인한 공식 총기는 누적 18종이며, 그중 16종은 단발도 확인했다. 누적 15종의 공식 탄종은 제작·저장을 확인했고 그중 14종을 표본 장전에 사용했다. Kar98은 제작한 `tacz:792x57`을 사용했다. M1014와 M870에는 제작한 12g 낱탄과 호환되는 철 함의 12g를 사용했다. P90은 제작대에서 만든 `tacz:57x28`로 장전했다.

기본 제작 Kar98에는 조준경이 없다. Paper와 Fabric에서 기본 가늠쇠 상태의 빈 클립 장전, 잔탄 개별 삽입, 격발 뒤 별도 순환, 로컬 1인칭 클립을 확인했다. 포팅판은 빈 클립 급탄 전 취소를 허용한다. 고정 원작 스크립트에서는 빈 클립 분기가 중단 검사 앞에 있다.

양 환경에서 철괴 10개와 자수정 조각 1개로 `tacz:scope_98k` 하나를 만들고, Kar98에 장착한 뒤 저장하고 다시 열어 이름·설명·태그를 포함한 부품을 회수했다. Kar98 전용 허용 목록을 적용했다. 전용 조준경을 달고 비었을 때는 개별 삽입으로 장전하며 Fabric은 `shoot_scope`와 `bolt_scope`를 표시한다. 공식 팩의 모델, 외곽 링, 가늠점 모델, 4.25배와 모델 FOV 30°를 사용한다. 원작 스텐실·별도 렌즈 합성, 물리 입력 및 원작 조준경 장착 실게임 비교는 후속 범위다.

D-069 이후 98k 조준 화면의 원형 안에서는 전방 모델의 가림이 제거돼 표적과 가늠점이 보인다. 조준경 UV 텍스처만 빠뜨린 경우 양 환경에서 아이콘과 장착 저장을 보존하고 기본 가늠쇠로 돌아왔다.

Paper 26.4 비운영자와 Fabric 26.4 싱글 생존에서 청금석 8개, 금괴 4개, 철괴 32개, 원목 5개로 Rhino 357 하나를 만들고, 구리 주괴 25개와 화약 6개로 게임 탄약 48개를 만들었다. 빈 장전, 단발, 잔탄 장전 이후 장탄은 6→5→6개, 예비탄은 42→42→41개였다. 새 클라이언트는 3틱 유지 뒤 단발 요청을 보내며 서버는 기존 승인과 정산을 사용한다. 실게임은 승인 요청을 시험 도구로 보냈다. 물리 입력, 원작의 충전 애니메이션·Lua 상태 머신, 조작 전체의 원작 대조는 후속 범위다.

Paper 26.4 비운영자와 Fabric 26.4 싱글 생존에서 철괴 25개와 원목 12개로 M870을 하나씩 만들었다. 레시피로 제작한 12g 18개를 낱탄과 철 함에서 한 개씩 삽입했다. 장탄 5개, 빈 약실, 철 함 11개인 상태로 같은 아이템이 복원됐다. 별도 순환은 예비탄을 그대로 두고 장비 안에서 한 개를 옮겼다. Fabric은 로컬 팩의 빈 장전과 잔탄 장전 시작, 반복, 종료 및 순환 클립을 표시했다. 검증에는 게임 내부 메뉴 클릭과 정상 조작 요청을 사용했다. 물리 입력과 고정 Forge 실게임은 미검증이다. 공식 기본 정의에서 선택적 탄약 꺼내기는 꺼져 있다. 산탄 처리, 전용 탄피 효과, 장비 검사 및 부착 효과는 후속 범위다.

Paper 26.4 비운영자와 Fabric 26.4 싱글 생존에서 철괴 39개, 청금석 8개, 원목 6개, 자수정 조각 1개로 AUG를 하나씩 만들었다. 공식 정의는 AUTO가 첫 모드이고 SEMI로 전환되며 `tacz:556x45`를 쓴다. 포팅판은 기본 장착·탄창 장전 시간을 팩에서 읽는다. 제작 검증에서 양 환경의 SEMI 입력 한 번은 한 발, AUTO 유지 표본은 11발, 슬롯 전환 전까지는 세 발을 승인했다. AUTO와 탄창 30개, 약실 1개, 예비탄 14개를 같은 아이템 ID로 복원했다.

고정 팩의 AUG 정의는 `builtin_attachments.scope.display_attachment`에서 `tacz:scope_aug_default`를 선택한다. 제작 레시피의 결과는 총기 한 개다. Fabric은 로컬 조준경 모델과 텍스처를 읽고, 기본 모델이 준비되면 레일을 숨긴 뒤 조준경의 `scope_view`를 총기의 `scope_pos`에 맞춘다. 팩의 4.25배 배율과 모델 FOV 35°를 사용해 기본 FOV 70°에서 조준할 때 Paper 26.4와 Fabric 26.4 싱글의 월드 FOV가 모두 18.71°였다. 가늠선은 접안부 안에 표시되며 주변 풍경도 보인다. 조준경 모델이나 텍스처가 없으면 기본 총기 모델과 가늠쇠 시야를 사용한다. 두 환경에서 격리 입력으로 조준 진입·해제, 이동, 슬롯 전환, 조준경·총구 표시와 AUG 모드·탄약 저장을 확인했다. 고정 Forge의 비조준·조준 프레임은 별도 격리 조준 훅으로 확보했다. Forge의 렌즈 가장자리 음영, 물리 입력과 기타 AUG 부착물은 이 비교 범위 밖이다.

제작대 목록은 기본 게임 판정에 들어오는 품목을 말한다. 목록에 있더라도 공식 스크립트·부착 효과·탄도·조작 전체는 별도 검증 대상이다. `gun/…`과 `ammo/…` 경로는 팩의 `data/tacz/recipes/` 아래에 있다.

공개 main `4a451b7` 이후 SCAR Mk20의 부착물 검증을 공식 일반 탄창 1~3단계로 확장했다. 기본·1·2·3단계의 탄창 한도는 각각 10·12·15·20개이고 약실은 별도다.

Paper 26.4 비운영자와 Fabric 26.4 싱글 생존에서 금괴 8개, 철괴 72개, 석영 3개, 다이아몬드 2개로 P90을 하나씩 만들었다. 인벤토리가 가득 찬 경우 철괴 소비로 비운 칸에 결과가 들어갔다. 고정 정의는 AUTO에서 시작해 BURST로 전환된다. 승인된 BURST는 게임 발사를 최대 5회 처리한다. 입력 유지 중에는 서버 12틱 뒤 다음 묶음을 시작할 수 있다. 입력을 놓으면 승인된 묶음까지 끝나고, 슬롯을 바꾸거나 연결을 닫으면 예약된 발이 정리된다. 양 환경에서 짧은 입력 5회, 유지 입력 세 묶음, 같은 아이템 ID와 선택 모드·정산된 탄약의 복원을 확인했다.

고정 P90 정의는 `builtin_attachments.scope`에서 `tacz:sight_p90`을 기본 표시로 선택한다. 레시피의 결과는 총기 한 개다. Fabric은 로컬 조준경의 `scope_view`를 총기의 `scope_pos`에 맞추고, 팩의 붉은 가늠점과 1.35배 배율·모델 FOV 45°를 사용한다. 기본 FOV 70°에서 조준하면 양 환경의 월드 FOV는 54.83°였다. 조준경 모델이나 텍스처를 빼면 기존 총기 모델과 가늠쇠 시야로 돌아온다. 고정 Forge 화면은 격리 조준 훅으로 확보했다. 원작의 렌즈 스텐실, 다른 부착 효과와 물리 입력은 이번 비교 범위 밖이다.

양 환경의 탄약 제작대에서 구리 주괴 15개, 청금석 5개, 화약 2개로 게임 탄약 `tacz:57x28`을 각각 48개씩 만들었다. P90은 탄창 16개·약실 1개에서 탄창 50개·약실 1개로 장전됐고 예비탄은 14개 남았다. 격리 입력으로 조준 진입·해제, 이동, 슬롯 전환과 두 발사 모드를 확인했다. 재접속과 월드 재개에서 두 모드와 탄약을 대조했다.

Paper 26.4 비운영자와 Fabric 26.4 싱글 생존에서 철괴 40개, 금괴 3개, 청금석 8개, 원목 6개로 QBZ-95 하나씩을 만들었다. 탄약 제작대에서 구리 주괴 15개와 화약 3개로 게임 탄약 `tacz:58x42`를 40개씩 만들었다. 빈 장전 뒤 탄창 29개·약실 1개·예비탄 10개를 확인했다. 재료 부족, 총기 결과 칸 부족, 제작 요청 재전송에서 재고는 그대로였다.

고정 정의의 `tacz:qbz_95` 모드 순서는 AUTO → SEMI → BURST → AUTO다. 격리 훅으로 Fabric 공격 콜백과 키 유지 상태를 제공했을 때 Paper와 싱글의 AUTO 승인 수는 각각 9발과 8발, SEMI는 각각 1발, BURST 유지 중에는 각각 3발 한 묶음이었다. 같은 발사 요청을 다시 보내도 탄이 추가 차감되지 않았다. 점사 중 슬롯을 바꾼 표본은 양쪽 모두 2발을 승인한 뒤 남은 1발을 처리하지 않았다. 각 모드로 재접속하거나 월드를 다시 열어 ID·선택 모드·탄약을 대조했다. 이전에 저장한 AUG·P90·B93R·M4A1도 확인했다. 구형 Fabric에는 새 모드 이름이 표시되지 않았고 서버가 저장한 BURST는 한 묶음을 승인했다. 로컬 팩이 없으면 기본 표시를 사용했다. Paper 서버 팩을 뺀 동안에는 사용이 막히고 ID·모드·탄약은 보존됐으며, 팩을 되돌리자 다시 사용할 수 있었다. 물리 입력, QBZ-95의 고정 Forge 실게임, 전용 부착물과 시각 효과는 미검증이다.

Paper 26.4 비운영자와 Fabric 26.4 싱글 생존에서 두 장비를 각각 제작했다. M16A1은 철괴 32개·청금석 6개·원목 6개를, Mk14는 철괴 84개·금괴 20개·다이아몬드 4개·블레이즈 막대 2개를 쓴다. 두 제작 결과에 부품 아이템은 없었다. M16A1의 내장 손잡이 규칙에는 `tacz:oem_m16a1_handguard_a2`가 있고 Mk14에는 내장 부품 정의가 없다. M16A1 OEM 부품, 개조 화면과 다른 부착 효과는 이번 실동작 검증 범위 밖이다.

M16A1은 AUTO에서 SEMI로, Mk14는 SEMI에서 AUTO로 바뀐다. Mk14의 고정 팩은 AUTO에서 기본 게임 발사율 300에 380을 더하며 포팅판은 이를 입력 간격에 적용한다. 모드별 피해·탄도 보정은 이번 범위 밖이다. 각각 제작한 `tacz:556x45` 45개와 `tacz:308` 60개(48+12)를 사용했다. 빈 장전 뒤 M16A1은 탄창 19개·약실 1개·예비탄 25개, Mk14는 9개·1개·50개였다.

양쪽에서 격리 Fabric 공격 콜백의 짧은 입력은 각 장비의 각 모드에서 한 발씩 승인됐다. 같은 요청을 다시 보내도 탄약이 더 차감되지 않았다. M16A1은 슬롯 변경에서, Mk14 AUTO는 버튼 해제에서 새 반복 요청이 멎었다. 두 장비 모두 기본 모드와 전환 모드로 각각 다시 접속하거나 월드를 열었을 때 같은 ID·모드·탄약을 확인했다. 이전에 저장한 AUG·P90·QBZ-95도 확인했다. 구형 Fabric은 두 장비의 모드 이름을 표시하지 않았고 서버는 각각 한 발을 승인했다. 클라이언트 로컬 표시 팩이 없으면 기본 표시를 사용하며 승인 요청은 처리됐다. Paper에서 서버 팩을 뺐을 때 두 장비의 사용은 막히고 저장값은 보존됐으며, 팩을 되돌리자 다시 사용할 수 있었다. 물리 입력, 별도 관전자 화면, 두 장비의 고정 Forge 실게임, 전용 시각 효과는 미검증이다.

Paper 26.4 비운영자와 Fabric 26.4 싱글 생존에서 AK-12는 철괴 56개·금괴 12개·석영 8개, AK-74M은 철괴 28개·청금석 4개·원목 4개로 각각 제작했다. 두 제작 결과에는 부품 아이템이 없다. AK-74M 정의는 `tacz:oem_stock_tactical`을 기본 개머리판 후보로 참조한다. 두 장비 모두 AUTO에서 시작해 SEMI로 바뀌며 `tacz:545x39`를 쓴다. 제작대에서 구리 주괴 13개와 화약 3개로 게임 탄약 45개를 만들며 스택 한도는 60이다.

고정 `tacz:xmag_reload_logic`는 탄창 레벨 0에서 첫 매개변수 세트를 고른다. 포팅판의 20틱 기준으로 기본 빈 장전의 급탄·완료는 AK-12 38·47틱, AK-74M 52·62틱이며 잔탄 장전은 각각 24·41틱, 24·46틱이다. AK-12에서 일반 장전 정의와 값이 다른 지점은 스크립트의 값을 적용했다. 두 카탈로그 품목은 이 시점에 기존 탄창 정산을 사용한다. AK의 확장 탄창과 다른 스크립트 동작은 후속 범위다.

두 환경에서 45개씩 두 번 제작했다. 빈 AK-12는 탄창 29개·약실 1개까지 장전됐다. AK-74M은 남은 15개로 탄창 14개·약실 1개까지 장전했고, 예비탄 0개에서 다시 장전을 시작하지 않았다. AK-12의 급탄 전 취소·슬롯 변경·접속 종료에서는 재고가 보존됐다. AK-74M은 잔탄 급탄 뒤 취소해도 이미 반영한 탄을 보존했다. 격리 입력에서 각 장비의 각 모드는 짧은 공격 한 번에 한 발을 승인했다. 재료 부족과 제작·발사 요청 재전송에서 재고는 그대로였으며, AUTO와 SEMI에서 각각 같은 ID·수량이 복원됐다. 이전 저장품 M16A1·Mk14와 SCAR Mk20의 기본 및 1단계 개조·장전을 대조했다. 구형 Fabric에서는 새 모드 이름이 표시되지 않았고 두 장비의 짧은 입력은 승인됐다. 클라이언트의 로컬 팩을 빼도 기본 표시와 승인이 이어졌다. Paper 서버 팩을 제거하면 사용이 막히고 두 아이템은 보존됐으며, 팩을 되돌리자 기존 저장 상태로 새 입력이 승인됐다. 물리 입력, 원작 Forge 실게임, 별도 관전자, AK-74M OEM 개머리판 및 전용 효과는 미검증이다.

## 다음 차단 항목

- 개조 및 기본 부착물. 범용 `stock`과 추가 조준경 정의, 어댑터를 확인한다. 건팩 조준경 개조는 EXP3, Contender, Kar98 전용 조준경을 검증했다. 확장 탄창에 따라 달라지는 장전은 `tacz:xmag_reload_logic`의 기본 장전과 확장 상태를 구분해 검증한다.
- 조작. 나머지 총기의 수동 작동, 다른 오픈 볼트 품목, M1014와 M870의 산탄 처리, Minigun의 열·별도 공급을 각각 재현해야 한다. AUTO가 첫 모드인 AK-12·AK-74M, SEMI가 첫 모드인 Mk14 등의 전환 순서를 확인했다. 다른 총기의 자동·점사 프로필은 각각 별도로 확인해야 한다.
- 제작대. 색인에 있으나 제작대에 없는 총기 45종은 아래 표에 표시했다. 지원되는 발사 모드·작동 방식·기본 부품·재료에 따라 목록이 제한된다. Minigun 정의는 별도 탄약 용량 처리도 필요하다. 원작의 `tacz:misc/blood_strike_1` 부품 레시피는 별도 결과 형식을 쓴다.

## 총기

| 전체 ID | 상태 | 공식 레시피 ID | 남은 조건 또는 참고 |
| --- | --- | --- | --- |
| `tacz:aa12` | 정의만 인식 | `tacz:gun/aa12` | 오픈 볼트 · 신규 품목의 모드 지원 semi / auto |
| `tacz:ai_awp` | 정의만 인식 | `tacz:gun/ai_awp` | 수동 작동 · 기본 부착물 `tacz:scope_contender` |
| `tacz:ak12` | 양 환경 제작·장착·장전·두 모드·복원 | `tacz:gun/ak12` | AUTO → SEMI · 제작한 `tacz:545x39` · `tacz:xmag_reload_logic` 레벨 0 · 확장 탄창과 다른 스크립트 동작은 후속 |
| `tacz:ak47` | 정의만 인식 | `tacz:gun/ak47` | 신규 품목의 모드 지원 auto / semi · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:ak74m` | 양 환경 제작·장착·장전·두 모드·복원 | `tacz:gun/ak74m` | AUTO → SEMI · 제작한 `tacz:545x39` · `tacz:xmag_reload_logic` 레벨 0 · 확장 탄창과 OEM 개머리판 미검증 |
| `tacz:aug` | 양 환경에서 제작·장착·AUTO/SEMI 전환·발사·장전·저장 복원 | `tacz:gun/aug` | `tacz:556x45` · AUTO로 시작 · 제작 결과에 부착물 없음 · 내장 조준경 표시 확인 · 확장 탄창과 다른 부착 효과는 후속 |
| `tacz:b93r` | 기존 제작 품목 | `tacz:gun/b93r` | 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:cz75` | 정의만 인식 | `tacz:gun/cz75` | 신규 품목의 모드 지원 auto |
| `tacz:db_long` | 정의만 인식 | `tacz:gun/db_long` | 오픈 볼트 |
| `tacz:db_short` | 정의만 인식 | `tacz:gun/db_short` | 오픈 볼트 · 신규 품목의 모드 지원 burst / semi · 원작 스크립트 `tacz:db_short_gun_logic` |
| `tacz:deagle` | 기존 제작 품목 | `tacz:gun/deagle` | 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:deagle_golden` | 제작대 목록 | `tacz:gun/deagle_golden` | 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:fn_evolys` | 정의만 인식 | `tacz:gun/fn_evolys` | 오픈 볼트 · 신규 품목의 모드 지원 auto |
| `tacz:fn_fal` | 정의만 인식 | `tacz:gun/fn_fal` | 신규 품목의 모드 지원 semi / auto · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:g36k` | 정의만 인식 | `tacz:gun/g36k` | 신규 품목의 모드 지원 auto / semi · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:glock_17` | 기존 제작 품목 | `tacz:gun/glock_17` | 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:hcar` | 정의만 인식 | `tacz:gun/hcar` | 신규 품목의 모드 지원 auto / burst · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:hk416d` | 기존 제작 품목 | `tacz:gun/hk416d` | 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:hk_g3` | 정의만 인식 | `tacz:gun/hk_g3` | 신규 품목의 모드 지원 semi / auto · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:hk_mk23` | 정의만 인식 | `tacz:gun/hk_mk23` | 신규 품목의 모드 지원 semi / burst · 원작 스크립트 `tacz:hk_mk23_logic` |
| `tacz:hk_mp5a5` | 정의만 인식 | `tacz:gun/hk_mp5a5` | 신규 품목의 모드 지원 auto / burst / semi · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:hk_mp7a1` | 정의만 인식 | `tacz:gun/hk_mp7a1` | 신규 품목의 모드 지원 auto / semi · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:hm50b` | 정의만 인식 | `tacz:gun/hm50b` | 수동 작동 · 기본 부착물 `tacz:scope_contender` |
| `tacz:kar98` | 양 환경 제작·장전·단발·순환·개조·복원 | `tacz:gun/kar98` | 장탄 4개와 약실 별도 · 기본 가늠쇠에서 빈 클립 장전 · `tacz:scope_98k`에서 개별 삽입 및 전용 1인칭 클립 · 탄약 빼기·검사·탄피·나머지 Lua는 후속 |
| `tacz:lonetrail` | 정의만 인식 | `tacz:gun/lonetrail` | 오픈 볼트 · 기본 부착물 `tacz:scope_contender` |
| `tacz:m1014` | 양 환경 제작·장착·단발·단일 삽입 장전·복원 | `tacz:gun/m1014` | 제작한 `tacz:12g` 낱탄과 철 함 · 1인칭 단일 삽입 클립 · 산탄 처리와 전용 탄피·탄착 효과는 후속 |
| `tacz:m107` | 양 환경 제작·장착·장전·저장 | `tacz:gun/m107` | 제작 기본 Contender 회수·재장착 및 EXP3 교체 · 원작 렌즈 합성·확장 탄창 미검증 |
| `tacz:m16a1` | 양 환경 제작·장착·장전·두 모드·복원 | `tacz:gun/m16a1` | AUTO → SEMI · 제작한 `tacz:556x45` 사용 · OEM 손잡이와 다른 부착물은 미검증 |
| `tacz:m16a4` | 정의만 인식 | `tacz:gun/m16a4` | 신규 품목의 모드 지원 burst / semi |
| `tacz:m1866` | 정의만 인식 | `tacz:gun/m1866` | 수동 작동 · 신규 품목의 모드 지원 auto · 원작 스크립트 `tacz:m1866_gun_logic` |
| `tacz:m1897` | 정의만 인식 | `tacz:gun/m1897` | 수동 작동 · 신규 품목의 모드 지원 auto · 원작 스크립트 `tacz:m870_unload_gun_logic` |
| `tacz:m1911` | 양 환경 실게임 | `tacz:gun/m1911` | — |
| `tacz:m249` | 정의만 인식 | `tacz:gun/m249` | 오픈 볼트 · 신규 품목의 모드 지원 auto |
| `tacz:m320` | 정의만 인식 | `tacz:gun/m320` | 오픈 볼트 |
| `tacz:m4a1` | 기존 제작 품목 | `tacz:gun/m4a1` | 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:m700` | 정의만 인식 | `tacz:gun/m700` | 수동 작동 · 기본 부착물 `tacz:scope_contender` |
| `tacz:m870` | 양 환경 제작·장착·단발·순환·장전·복원 | `tacz:gun/m870` | 장탄 5개와 별도 약실 · 12g 한 개씩 삽입 · 기본 스크립트 분기 · 산탄 및 부착 효과 후속 |
| `tacz:m95` | 정의만 인식 | `tacz:gun/m95` | 수동 작동 · 기본 부착물 `tacz:scope_contender` |
| `tacz:m9a4` | 양 환경 실게임 | `tacz:gun/m9a4` | — |
| `tacz:mcx_spear_lt` | 정의만 인식 | `tacz:gun/mcx_spear_lt` | 신규 품목의 모드 지원 auto / semi · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:minigun` | 색인만 | `tacz:gun/minigun` | 장탄수 필드 없음, 원작 열·공급 규칙 필요 · 오픈 볼트 · 신규 품목의 모드 지원 auto / burst |
| `tacz:mk14` | 양 환경 제작·장착·장전·두 모드·복원 | `tacz:gun/mk14` | SEMI → AUTO · 제작한 `tacz:308` 사용 · AUTO 간격 확인 · 모드별 기타 효과 미검증 |
| `tacz:mk18` | 정의만 인식 | `tacz:gun/mk18` | 신규 품목의 모드 지원 auto / semi · 원작 스크립트 `tacz:xmag_reload_logic` · 기본 부착물 `tacz:stock_militech_b5` |
| `tacz:mrad` | 정의만 인식 | `tacz:gun/mrad` | 수동 작동 |
| `tacz:p320` | 제작대 목록 | `tacz:gun/p320` | — |
| `tacz:p90` | 양 환경에서 제작·장착·장전·AUTO/BURST 전환·발사·저장 복원 | `tacz:gun/p90` | `tacz:57x28` · AUTO로 시작 · BURST 5회 묶음 · 로컬 내장 조준경 확인 · 제작 결과에 부착 아이템 없음 |
| `tacz:pkm` | 정의만 인식 | `tacz:gun/pkm` | 오픈 볼트 · 신규 품목의 모드 지원 auto |
| `tacz:qbz_191` | 정의만 인식 | `tacz:gun/qbz_191` | 신규 품목의 모드 지원 auto / semi · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:qbz_95` | 양 환경 제작·장착·장전·세 모드·복원 | `tacz:gun/qbz_95` | AUTO → SEMI → BURST · 입력당 점사 한 묶음 · 제작한 `tacz:58x42` 사용 |
| `tacz:qr_24` | 정의만 인식 | `tacz:gun/qr_24` | 신규 품목의 모드 지원 auto / burst / semi |
| `tacz:rhino357` | 양 환경 제작·장착·단발·장전·복원 | `tacz:gun/rhino357` | 오픈 볼트 게임 상태 · 장탄 최대 6개 · 별도 약실 탄수 없음 · 충전 애니메이션과 물리 입력은 미검증 |
| `tacz:rpg7` | 정의만 인식 | `tacz:gun/rpg7` | 오픈 볼트 |
| `tacz:rpk` | 정의만 인식 | `tacz:gun/rpk` | 신규 품목의 모드 지원 auto / semi · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:scar_h` | 정의만 인식 | `tacz:gun/scar_h` | 신규 품목의 모드 지원 semi / auto · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:scar_l` | 정의만 인식 | `tacz:gun/scar_l` | 신규 품목의 모드 지원 auto / burst / semi · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:scar_mk20` | 양 환경 제작·장전·단발·복원 | `tacz:gun/scar_mk20` | 공식 제작 `tacz:308` 사용 · 원작 스크립트 `tacz:xmag_reload_logic` · EXP3 호환·회수 확인 · SCAR Mk20 1~3단계 확장 탄창의 제작·교환·장전·복원 확인 · 1인칭의 개별 탄창 모델과 빈/잔탄 장전 8종 확인 · 관전자 단계별 장전은 후속 |
| `tacz:sks_tactical` | 양 환경 실게임 | `tacz:gun/sks_tactical` | 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:spas_12` | 정의만 인식 | `tacz:gun/spas_12` | 수동 작동 · 신규 품목의 모드 지원 semi / burst · 원작 스크립트 `tacz:spas_12_gun_logic` |
| `tacz:spr15hb` | 정의만 인식 | `tacz:gun/spr15hb` | 신규 품목의 모드 지원 semi / burst · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:springfield1873` | 정의만 인식 | `tacz:gun/springfield1873` | 오픈 볼트 |
| `tacz:svd` | 양 환경 제작·장착·장전·단발·복원 · 1개 | `tacz:gun/svd` | 다섯 재료 중 청금석은 결과 툴팁에 표시 · `tacz:762x54` 사용 |
| `tacz:taurus500` | 정의만 인식 | `tacz:gun/taurus500` | 오픈 볼트 |
| `tacz:taurus943` | 정의만 인식 | `tacz:gun/taurus943` | 오픈 볼트 · 원작 스크립트 `tacz:taurus943_gun_logic` |
| `tacz:tec_9` | 정의만 인식 | `tacz:gun/tec_9` | 오픈 볼트 · 신규 품목의 모드 지원 auto · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:timeless50` | 양 환경 실게임 | `tacz:gun/timeless50` | 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:type_81` | 정의만 인식 | `tacz:gun/type_81` | 신규 품목의 모드 지원 auto / semi |
| `tacz:ump45` | 정의만 인식 | `tacz:gun/ump45` | 신규 품목의 모드 지원 auto / burst |
| `tacz:urgi` | 정의만 인식 | `tacz:gun/urgi` | 신규 품목의 모드 지원 auto / semi · 원작 스크립트 `tacz:xmag_reload_logic` |
| `tacz:uzi` | 정의만 인식 | `tacz:gun/uzi` | 오픈 볼트 · 신규 품목의 모드 지원 auto |
| `tacz:vector45` | 정의만 인식 | `tacz:gun/vector45` | 신규 품목의 모드 지원 auto / burst / semi · 원작 스크립트 `tacz:xmag_reload_logic` |

## 탄종

| 전체 ID | 상태 | 공식 레시피 ID | 남은 조건 또는 참고 |
| --- | --- | --- | --- |
| `tacz:12g` | 양 환경 제작·철 함 보관·장전·저장 · 18개 | `tacz:ammo/12g` | 스택 한도 36개 · 철 함 108개 · 서버 팩의 일치하는 정의 필요 · `forge:nuggets/iron`은 일반 철 조각에 대응 |
| `tacz:22wmr` | 양 환경 제작·저장 · 100개 | `tacz:ammo/22wmr` | 빈 결과 칸에 64+36 |
| `tacz:300blk` | 제작대 목록 · 45개 | `tacz:ammo/300blk` | 현재 제작 목록의 장착 가능 총기에 연결되지 않음 |
| `tacz:308` | 양 환경 제작·장전·저장 · 60개 | `tacz:ammo/308` | 빈 결과 칸에 48+12 · SCAR Mk20과 Mk14 사용 |
| `tacz:30_06` | 제작대 목록 · 32개 | `tacz:ammo/30_06` | 현재 제작 목록의 장착 가능 총기에 연결되지 않음 |
| `tacz:338` | 제작대 목록 · 18개 | `tacz:ammo/338` | 현재 제작 목록의 장착 가능 총기에 연결되지 않음 |
| `tacz:357mag` | 양 환경 제작·장전·복원 · 48개 | `tacz:ammo/357mag` | Rhino 357 낱탄 · 스택 48개 |
| `tacz:40mm` | 제작대 목록 · 6개 | `tacz:ammo/40mm` | 현재 제작 목록의 장착 가능 총기에 연결되지 않음 |
| `tacz:45_70` | 제작대 목록 · 36개 | `tacz:ammo/45_70` | 현재 제작 목록의 장착 가능 총기에 연결되지 않음 |
| `tacz:45acp` | 양 환경 실게임 · 30개 | `tacz:ammo/45acp` | — |
| `tacz:46x30` | 제작대 목록 · 48개 | `tacz:ammo/46x30` | 현재 제작 목록의 장착 가능 총기에 연결되지 않음 |
| `tacz:500mag` | 제작대 목록 · 32개 | `tacz:ammo/500mag` | 현재 제작 목록의 장착 가능 총기에 연결되지 않음 |
| `tacz:50ae` | 양 환경 실게임 · 36개 | `tacz:ammo/50ae` | — |
| `tacz:50bmg` | 양 환경 제작·저장 · 24개 | `tacz:ammo/50bmg` | 양 환경에서 제작한 탄약으로 M107 장전 |
| `tacz:545x39` | 양 환경 제작·장전·저장 · 45개 | `tacz:ammo/545x39` | AK-12·AK-74M 공용 · 스택 한도 60 |
| `tacz:556x45` | 양 환경 제작·장전·저장 · 45개 | `tacz:ammo/556x45` | M16A1 사용 · 스택 한도 60 |
| `tacz:57x28` | 양 환경에서 제작 및 P90 장전 확인 · 한 번에 48개 | `tacz:ammo/57x28` | 스택 한도 60개 |
| `tacz:58x42` | 양 환경 제작·장전·저장 · 40개 | `tacz:ammo/58x42` | QBZ-95에 사용 · 스택 한도 60 |
| `tacz:68x51fury` | 제작대 목록 · 40개 | `tacz:ammo/68x51fury` | 현재 제작 목록의 장착 가능 총기에 연결되지 않음 |
| `tacz:762x25` | 제작대 목록 · 45개 | `tacz:ammo/762x25` | 현재 제작 목록의 장착 가능 총기에 연결되지 않음 |
| `tacz:762x39` | 양 환경 실게임 · 35개 | `tacz:ammo/762x39` | — |
| `tacz:762x54` | 양 환경 제작·장전·저장 · 60개 | `tacz:ammo/762x54` | 제작한 탄약을 SVD에 장전 |
| `tacz:792x57` | 양 환경 제작·장전·저장 · 48개 | `tacz:ammo/792x57` | 빈 결과 칸에 36+12 · Kar98에 사용 |
| `tacz:9mm` | 양 환경 실게임 · 50개 | `tacz:ammo/9mm` | — |
| `tacz:rpg_rocket` | 제작대 목록 · 3개 | `tacz:ammo/rpg_rocket` | 현재 제작 목록의 장착 가능 총기에 연결되지 않음 |
