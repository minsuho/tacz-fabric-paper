package io.github.minsuho.taczport.gun;

public record IronAmmoBox(AmmoType type, int count) {
    public static final IronAmmoBox EMPTY = new IronAmmoBox(null, 0);
    public static final String NAME = "item.taczport.iron_ammo_box";
    public static final String FALLBACK = "Iron Ammo Box";
    public static final String DEPOSIT_HINT = "함을 커서에 든 채 예비탄 칸을 우클릭해 넣기";
    public static final String WITHDRAW_HINT = "빈 칸을 우클릭해 한 스택 꺼내기";
    private static final String VERSION = "1";
    private static final String PACK_AMMO_ID = "tacz:12g";
    private static final int PACK_AMMO_STACK = 36;

    public static AmmoType packAmmo(GunPackCatalog catalog) {
        AmmoType type = catalog == null ? null : catalog.externalAmmo(PACK_AMMO_ID);
        return supportedPackAmmo(type) ? type : null;
    }

    private static boolean supportedPackAmmo(AmmoType type) {
        return type != null && type.external() && PACK_AMMO_ID.equals(type.packId) && type.stackSize == PACK_AMMO_STACK;
    }

    public static int capacity(AmmoType type) {
        return type.stackSize * 3;
    }

    public int depositSize(AmmoType offered, int amount) {
        return offered != null && (type == null || type == offered) ? Math.min(amount, capacity(offered) - count) : 0;
    }

    public int withdrawalSize() {
        return count == 0 ? 0 : Math.min(count, type.stackSize);
    }

    public int reserveFor(AmmoType ammoType) {
        return type == ammoType ? count : 0;
    }

    public IronAmmoBox withdraw(int amount) {
        return count == amount ? EMPTY : new IronAmmoBox(type, count - amount);
    }

    public String summary() {
        return type == null ? "비어 있음" : type.packId + " ×" + count + " / " + capacity(type);
    }

    public String encode() {
        return VERSION + "/" + type.packId + "/" + count;
    }

    public static IronAmmoBox decode(String value) {
        return decode(value, null);
    }

    public static IronAmmoBox decode(String value, AmmoType packAmmo) {
        if (value == null) {
            return null;
        }
        String[] fields = value.split("/", -1);
        if (fields.length != 3 || !VERSION.equals(fields[0])) {
            return null;
        }
        AmmoType type = PACK_AMMO_ID.equals(fields[1]) && supportedPackAmmo(packAmmo)
                ? packAmmo : AmmoType.fromPackId(fields[1]);
        if (type == null) {
            return null;
        }
        try {
            int count = Integer.parseInt(fields[2]);
            return count > 0 && count <= capacity(type) ? new IronAmmoBox(type, count) : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
