package io.github.minsuho.taczport.gun;

public enum RifleStock {
    OEM("tacz:oem_stock_tactical", null),
    EMPTY("taczport:m4a1_stock_empty", null),
    M4SS(GunType.M4A1_STOCK_ID, "M4A1 기본 개머리판"),
    HK_SLIM_LINE(GunType.HK416D_STOCK_ID, "HK416D 기본 개머리판"),
    MILITECH_B5(GunType.MK18_STOCK_ID, "Militech B5 개머리판");
    private static final RifleStock[] STATES = values();
    public static final String NO_SPACE = "개머리판을 돌려받을 빈 인벤토리 칸이 필요합니다.";
    public static final String INVALID = "저장된 개머리판을 읽을 수 없습니다.";

    public final String id;

    public final String itemName;

    RifleStock(String id, String itemName) {
        this.id = id;
        this.itemName = itemName;
    }

    public static RifleStock factoryPart(GunType gunType) {
        if (gunType == GunType.M4A1) {
            return M4SS;
        }
        if (gunType == GunType.HK416D) {
            return HK_SLIM_LINE;
        }
        return GunType.MK18_ID.equals(gunType.packId) ? MILITECH_B5 : null;
    }

    public boolean physical() {
        return itemName != null;
    }

    public static boolean isPhysicalId(String id) {
        var stock = fromId(id);
        return stock != null && stock.physical();
    }

    public static RifleStock afterRemoval(GunType gunType, RifleStock current) {
        return current == EMPTY || GunType.MK18_ID.equals(gunType.packId) ? OEM : EMPTY;
    }

    public static RifleStock readState(GunType gunType, String id, boolean hasStoredItem) {
        RifleStock supported = factoryPart(gunType);
        if (supported == null) {
            return null;
        }
        RifleStock part = fromId(id);
        if (part != null && part.physical() && (part == supported || hasStoredItem)) {
            return part;
        }
        if (hasStoredItem) {
            return null;
        }
        if (supported == MILITECH_B5) {
            return id == null ? OEM : null;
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
        for (var stock : STATES) {
            if (stock.id.equals(id)) {
                return stock;
            }
        }
        return null;
    }
}
