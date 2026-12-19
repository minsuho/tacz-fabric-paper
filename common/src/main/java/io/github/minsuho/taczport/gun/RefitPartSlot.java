package io.github.minsuho.taczport.gun;

/** Refit slots that only store a complete physical attachment. */
public enum RefitPartSlot {
    MUZZLE(RefitSession.MUZZLE_SLOT, "총구 부품을", "총구 부품"),
    GRIP(RefitSession.GRIP_SLOT, "손잡이를", "손잡이"),
    LASER(RefitSession.LASER_SLOT, "레이저를", "레이저");

    public final int menuSlot;
    public final String hint;
    public final String removeHint;
    public final String invalid;
    public final String noSpace;

    RefitPartSlot(int menuSlot, String object, String name) {
        this.menuSlot = menuSlot;
        hint = "인벤토리에서 호환 " + object + " 클릭하세요";
        removeHint = "클릭하여 " + name + " 해제";
        invalid = "저장된 " + object + " 확인할 수 없어 장착 상태를 유지했습니다.";
        noSpace = object + " 돌려받을 빈 인벤토리 칸이 필요합니다.";
    }

    public static RefitPartSlot fromId(String id) {
        return Foregrip.fromId(id) != null ? GRIP : MuzzleAttachment.fromId(id) != null ? MUZZLE
                : LaserAttachment.fromId(id) != null ? LASER : null;
    }

    public static RefitPartSlot fromMenuSlot(int slot) {
        return switch (slot) {
            case RefitSession.MUZZLE_SLOT -> MUZZLE;
            case RefitSession.GRIP_SLOT -> GRIP;
            case RefitSession.LASER_SLOT -> LASER;
            default -> null;
        };
    }

    public boolean available(GunPackCatalog catalog, GunType gun) {
        return switch (this) {
            case MUZZLE -> catalog.hasMuzzleSlot(gun);
            case GRIP -> catalog.hasGripSlot(gun);
            case LASER -> catalog.hasLaserSlot(gun);
        };
    }

    public boolean allows(GunPackCatalog catalog, GunType gun, String attachmentId) {
        return switch (this) {
            case MUZZLE -> catalog.allowsMuzzle(gun, MuzzleAttachment.fromId(attachmentId));
            case GRIP -> catalog.allowsGrip(gun, Foregrip.fromId(attachmentId));
            case LASER -> catalog.allowsLaser(gun, LaserAttachment.fromId(attachmentId));
        };
    }
}
