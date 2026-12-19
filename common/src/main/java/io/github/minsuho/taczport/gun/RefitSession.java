package io.github.minsuho.taczport.gun;

import java.util.Objects;
import java.util.UUID;

public final class RefitSession {
    public static final int MUZZLE_SLOT = 0;
    public static final int GRIP_SLOT = 1;
    public static final int OPTIC_SLOT = 2;
    public static final int STOCK_SLOT = 3;
    public static final int MAGAZINE_SLOT = 4;
    public static final int LASER_SLOT = 5;
    public static final int LEGACY_SLOTS = 5;
    public static final int LASER_LAYOUT_SLOTS = 9;
    public static final String COMMAND = "taczrefit";
    public static final String NO_OPTIC = "지원하는 조준경 없음";
    public static final String EMPTY_SLOT = "인벤토리에서 EXP3를 클릭하세요";
    public static final String NO_SPACE = "EXP3를 돌려받을 빈 인벤토리 칸이 필요합니다.";
    public static final String PACK_SCOPE_HINT = "인벤토리에서 호환 조준경을 클릭하세요";
    public static final String PACK_SCOPE_UNAVAILABLE = "저장된 조준경을 확인할 수 없어 장착 상태를 유지했습니다.";
    public static final String PACK_SCOPE_NO_SPACE = "조준경을 돌려받을 빈 인벤토리 칸이 필요합니다.";
    public static final String MAGAZINE_INVALID = "저장된 탄창 슬롯 부품을 확인할 수 없어 아이템을 보존했습니다.";
    public static final String MAGAZINE_NO_SPACE = "탄창 슬롯 부품을 돌려받을 빈 인벤토리 칸이 필요합니다.";
    public static final String MAGAZINE_OVERFLOW_FAILED = "반환할 탄약을 떨어뜨릴 수 없어 교환을 취소했습니다.";
    public static final String MAGAZINE_RELOADING = "장전이 끝난 뒤 탄창 슬롯의 부품을 교환하세요.";

    private final int slot;
    private final UUID token = UUID.randomUUID();
    private final UUID gunId;
    private final GunType gunType;
    private final boolean installed;
    private final RifleStock stock;
    private final String scope;
    private final String grip;
    private final String muzzle;
    private final String laser;
    private final String ammoModifier;
    private final ExtendedMagazine magazine;
    private boolean used;
    private boolean invalidated;

    public RefitSession(int slot, GlockState gun, RifleStock stock) {
        this(slot, gun, stock, null);
    }

    public RefitSession(int slot, GlockState gun, RifleStock stock, String scope) {
        this(slot, gun, stock, scope, null);
    }

    public RefitSession(int slot, GlockState gun, RifleStock stock, String scope, String grip) {
        this(slot, gun, stock, scope, grip, null);
    }

    public RefitSession(int slot, GlockState gun, RifleStock stock, String scope, String grip, String muzzle) {
        this(slot, gun, stock, scope, grip, muzzle, null);
    }

    public RefitSession(int slot, GlockState gun, RifleStock stock, String scope, String grip, String muzzle, String laser) {
        this(slot, gun, stock, scope, grip, muzzle, laser, null);
    }

    public RefitSession(int slot, GlockState gun, RifleStock stock, String scope, String grip,
                        String muzzle, String laser, String ammoModifier) {
        this.slot = slot;
        gunId = gun.id();
        gunType = gun.gunType();
        installed = gun.optic();
        this.stock = stock;
        this.scope = scope;
        this.grip = grip;
        this.muzzle = muzzle;
        this.laser = laser;
        this.ammoModifier = ammoModifier;
        magazine = gun.extendedMagazine();
    }

    public boolean sameGun(int selected, GlockState gun) {
        return !invalidated && selected == slot && gun != null && gun.gunType() == gunType && gunId.equals(gun.id());
    }

    public boolean accepts(int selected, GlockState gun, RifleStock stock) {
        return accepts(selected, gun, stock, null);
    }

    public boolean accepts(int selected, GlockState gun, RifleStock stock, String scope) {
        return accepts(selected, gun, stock, scope, null);
    }

    public boolean accepts(int selected, GlockState gun, RifleStock stock, String scope, String grip) {
        return accepts(selected, gun, stock, scope, grip, null);
    }

    public boolean accepts(int selected, GlockState gun, RifleStock stock, String scope, String grip, String muzzle) {
        return accepts(selected, gun, stock, scope, grip, muzzle, null);
    }

    public boolean accepts(int selected, GlockState gun, RifleStock stock, String scope, String grip, String muzzle, String laser) {
        return accepts(selected, gun, stock, scope, grip, muzzle, laser, null);
    }

    public boolean accepts(int selected, GlockState gun, RifleStock stock, String scope, String grip,
                           String muzzle, String laser, String ammoModifier) {
        return !used && sameGun(selected, gun) && gun.optic() == installed && this.stock == stock
                && Objects.equals(this.scope, scope) && Objects.equals(this.grip, grip)
                && Objects.equals(this.muzzle, muzzle) && Objects.equals(this.laser, laser)
                && Objects.equals(this.ammoModifier, ammoModifier) && Objects.equals(magazine, gun.extendedMagazine());
    }

    public static boolean supports(GlockState gun, GunPackCatalog catalog) {
        return gun != null && (catalog.hasStockSlot(gun.gunType()) || catalog.hasScopeSlot(gun.gunType())
                || catalog.hasMagazineRefitSlot(gun.gunType()) || catalog.hasGripSlot(gun.gunType())
                || catalog.hasMuzzleSlot(gun.gunType()) || catalog.hasLaserSlot(gun.gunType()));
    }

    public static String stockHint() {
        return "인벤토리에서 호환 개머리판을 클릭하세요";
    }

    public UUID token() {
        return token;
    }

    public void used() {
        used = true;
    }

    public void invalidate() {
        invalidated = true;
    }
}
