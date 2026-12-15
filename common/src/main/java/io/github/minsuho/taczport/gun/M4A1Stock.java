package io.github.minsuho.taczport.gun;

public enum M4A1Stock {
    OEM("tacz:oem_stock_tactical"),
    EMPTY("taczport:m4a1_stock_empty"),
    M4SS(GunType.M4A1_STOCK_ID);

    public static final String ITEM_NAME = "M4A1 기본 개머리판";
    public static final String NO_SPACE = "개머리판을 돌려받을 빈 인벤토리 칸이 필요합니다.";
    public static final String INVALID = "저장된 개머리판을 읽을 수 없습니다.";

    public final String id;

    M4A1Stock(String id) {
        this.id = id;
    }

    public static M4A1Stock fromId(String id) {
        for (var stock : values()) {
            if (stock.id.equals(id)) {
                return stock;
            }
        }
        return null;
    }
}
