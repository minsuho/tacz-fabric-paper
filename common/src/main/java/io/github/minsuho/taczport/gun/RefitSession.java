package io.github.minsuho.taczport.gun;

import java.util.UUID;

public final class RefitSession {
    public static final int OPTIC_SLOT = 2;
    public static final int STOCK_SLOT = 3;
    public static final String COMMAND = "taczrefit";
    public static final String TITLE = "M4A1 · 개조";
    public static final String EMPTY_SLOT = "인벤토리에서 EXP3를 클릭하세요";
    public static final String NO_SPACE = "EXP3를 돌려받을 빈 인벤토리 칸이 필요합니다.";

    private final int slot;
    private final UUID token = UUID.randomUUID();
    private final UUID gunId;
    private final boolean installed;
    private final M4A1Stock stock;
    private boolean used;
    private boolean invalidated;

    public RefitSession(int slot, GlockState gun, M4A1Stock stock) {
        this.slot = slot;
        gunId = gun.id();
        installed = gun.optic();
        this.stock = stock;
    }

    public boolean sameGun(int selected, GlockState gun) {
        return !invalidated && selected == slot && gun != null && gun.gunType() == GunType.M4A1 && gunId.equals(gun.id());
    }

    public boolean accepts(int selected, GlockState gun, M4A1Stock stock) {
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
