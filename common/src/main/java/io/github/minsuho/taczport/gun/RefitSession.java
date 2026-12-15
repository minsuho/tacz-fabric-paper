package io.github.minsuho.taczport.gun;

import java.util.UUID;

public final class RefitSession {
    public static final int OPTIC_SLOT = 2;
    public static final int STOCK_SLOT = 3;
    public static final String COMMAND = "taczrefit";
    public static final String NO_OPTIC = "지원하는 조준경 없음";
    public static final String HK_STOCK_HINT = "인벤토리에서 HK416D 기본 개머리판을 클릭하세요";
    public static final String EMPTY_SLOT = "인벤토리에서 EXP3를 클릭하세요";
    public static final String NO_SPACE = "EXP3를 돌려받을 빈 인벤토리 칸이 필요합니다.";

    private final int slot;
    private final UUID token = UUID.randomUUID();
    private final UUID gunId;
    private final GunType gunType;
    private final boolean installed;
    private final RifleStock stock;
    private boolean used;
    private boolean invalidated;

    public RefitSession(int slot, GlockState gun, RifleStock stock) {
        this.slot = slot;
        gunId = gun.id();
        gunType = gun.gunType();
        installed = gun.optic();
        this.stock = stock;
    }

    public boolean sameGun(int selected, GlockState gun) {
        return !invalidated && selected == slot && gun != null && gun.gunType() == gunType && gunId.equals(gun.id());
    }

    public boolean accepts(int selected, GlockState gun, RifleStock stock) {
        return !used && sameGun(selected, gun) && gun.optic() == installed && this.stock == stock;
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
