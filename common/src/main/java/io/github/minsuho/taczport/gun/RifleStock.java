package io.github.minsuho.taczport.gun;

import java.util.List;

public enum RifleStock {
    OEM("tacz:oem_stock_tactical", null),
    EMPTY("taczport:m4a1_stock_empty", null),
    M4SS(GunType.M4A1_STOCK_ID, "M4A1 기본 개머리판"),
    HK_SLIM_LINE(GunType.HK416D_STOCK_ID, "HK416D 기본 개머리판"),
    MILITECH_B5(GunType.MK18_STOCK_ID, "Militech B5 개머리판");
    private static final RifleStock[] STATES = values();
    static final List<String> DIRECT_HOSTS = List.of(GunType.M4A1_ID, GunType.HK416D_ID, GunType.MK18_ID,
            GunType.AK12_ID, GunType.FN_EVOLYS_ID, GunType.G36K_ID, GunType.M16A4_ID, GunType.MCX_SPEAR_LT_ID,
            GunType.MK14_ID, GunType.QBZ_191_ID, GunType.QR_24_ID, GunType.SCAR_H_ID, GunType.SCAR_L_ID,
            "tacz:scar_mk20", GunType.SPR15HB_ID, GunType.TEC_9_ID);
    public static final String NO_SPACE = "개머리판을 돌려받을 빈 인벤토리 칸이 필요합니다.";
    public static final String INVALID = "저장된 개머리판을 읽을 수 없습니다.";

    public final String id;

    public final String itemName;

    RifleStock(String id, String itemName) {
        this.id = id;
        this.itemName = itemName;
    }

    public static boolean usesPlainSlot(String gunId) {
        return gunId != null && DIRECT_HOSTS.contains(gunId) && !GunType.M4A1_ID.equals(gunId)
                && !GunType.HK416D_ID.equals(gunId) && !GunType.MK18_ID.equals(gunId);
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
        return (gunType == GunType.M4A1 && current == EMPTY) || GunType.MK18_ID.equals(gunType.packId) ? OEM : EMPTY;
    }

    public static RifleStock readState(GunType gunType, String id, boolean hasStoredItem) {
        RifleStock supported = factoryPart(gunType);
        boolean plain = usesPlainSlot(gunType.packId);
        if (supported == null && !plain) {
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
        if (gunType == GunType.HK416D || plain) {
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
