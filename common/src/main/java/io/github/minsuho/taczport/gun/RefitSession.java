package io.github.minsuho.taczport.gun;

import java.util.Objects;
import java.util.UUID;

public final class RefitSession {
    public static final int OPTIC_SLOT = 2;
    public static final int STOCK_SLOT = 3;
    public static final String COMMAND = "taczrefit";
    public static final String NO_OPTIC = "지원하는 조준경 없음";
    public static final String HK_STOCK_HINT = "인벤토리에서 HK416D 기본 개머리판을 클릭하세요";
    public static final String EMPTY_SLOT = "인벤토리에서 EXP3를 클릭하세요";
    public static final String NO_SPACE = "EXP3를 돌려받을 빈 인벤토리 칸이 필요합니다.";
    public static final String PACK_SCOPE_HINT = "인벤토리에서 호환 조준경을 클릭하세요";
    public static final String PACK_SCOPE_UNAVAILABLE = "저장된 조준경을 확인할 수 없어 장착 상태를 유지했습니다.";
    public static final String PACK_SCOPE_NO_SPACE = "조준경을 돌려받을 빈 인벤토리 칸이 필요합니다.";

    private final int slot;
    private final UUID token = UUID.randomUUID();
    private final UUID gunId;
    private final GunType gunType;
    private final boolean installed;
    private final RifleStock stock;
    private final String scope;
    private boolean used;
    private boolean invalidated;

    public RefitSession(int slot, GlockState gun, RifleStock stock) {
        this(slot, gun, stock, null);
    }

    public RefitSession(int slot, GlockState gun, RifleStock stock, String scope) {
        this.slot = slot;
        gunId = gun.id();
        gunType = gun.gunType();
        installed = gun.optic();
        this.stock = stock;
        this.scope = scope;
    }

    public boolean sameGun(int selected, GlockState gun) {
        return !invalidated && selected == slot && gun != null && gun.gunType() == gunType && gunId.equals(gun.id());
    }

    public boolean accepts(int selected, GlockState gun, RifleStock stock) {
        return accepts(selected, gun, stock, null);
    }

    public boolean accepts(int selected, GlockState gun, RifleStock stock, String scope) {
        return !used && sameGun(selected, gun) && gun.optic() == installed && this.stock == stock
                && Objects.equals(this.scope, scope);
    }

    public static boolean supports(GlockState gun, GunPackCatalog catalog) {
        return gun != null && (RifleStock.supportedPart(gun.gunType()) != null || catalog.hasScopeSlot(gun.gunType()));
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
