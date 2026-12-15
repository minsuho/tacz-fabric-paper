package io.github.minsuho.taczport.gun;

public enum RifleStock {
    OEM("tacz:oem_stock_tactical", null),
    EMPTY("taczport:m4a1_stock_empty", null),
    M4SS(GunType.M4A1_STOCK_ID, "M4A1 기본 개머리판"),
    HK_SLIM_LINE(GunType.HK416D_STOCK_ID, "HK416D 기본 개머리판");
    public static final String NO_SPACE = "개머리판을 돌려받을 빈 인벤토리 칸이 필요합니다.";
    public static final String INVALID = "저장된 개머리판을 읽을 수 없습니다.";

    public final String id;

    public final String itemName;

    RifleStock(String id, String itemName) {
        this.id = id;
        this.itemName = itemName;
    }

    public static RifleStock supportedPart(GunType gunType) {
        return switch (gunType) {
            case M4A1 -> M4SS;
            case HK416D -> HK_SLIM_LINE;
            default -> null;
        };
    }

    public static RifleStock readState(GunType gunType, String id, boolean hasStoredItem) {
        RifleStock supported = supportedPart(gunType);
        if (supported == null) {
            return null;
        }
        if (supported.id.equals(id)) {
            return supported;
        }
        if (hasStoredItem) {
            return null;
        }
        if (gunType == GunType.HK416D) {
            return id == null ? EMPTY : null;
        }
        if (id == null || OEM.id.equals(id)) {
            return OEM;
        }
        return EMPTY.id.equals(id) ? EMPTY : null;
    }

    public static RifleStock fromId(String id) {
        for (var stock : values()) {
            if (stock.id.equals(id)) {
                return stock;
            }
        }
        return null;
    }
}
