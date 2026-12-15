package io.github.minsuho.taczport.gun;

public record IronAmmoBox(GunType type, int count) {
    public static final IronAmmoBox EMPTY = new IronAmmoBox(null, 0);
    public static final String NAME = "item.taczport.iron_ammo_box";
    public static final String FALLBACK = "Iron Ammo Box";
    public static final String DEPOSIT_HINT = "함을 커서에 든 채 예비탄 칸을 우클릭해 넣기";
    public static final String WITHDRAW_HINT = "빈 칸을 우클릭해 한 스택 꺼내기";
    private static final String VERSION = "1";

    public static int stackSize(GunType type) {
        return switch (type) {
            case GLOCK_17 -> 60;
            case DEAGLE -> 48;
            case M4A1 -> WorkbenchCrafting.AMMO_556_STACK_LIMIT;
        };
    }

    public static int capacity(GunType type) {
        return stackSize(type) * 3;
    }

    public int depositSize(GunType offered, int amount) {
        return offered != null && (type == null || type == offered) ? Math.min(amount, capacity(offered) - count) : 0;
    }

    public int withdrawalSize() {
        return count == 0 ? 0 : Math.min(count, stackSize(type));
    }

    public int reserveFor(GunType gun) {
        return type == gun ? count : 0;
    }

    public IronAmmoBox withdraw(int amount) {
        return count == amount ? EMPTY : new IronAmmoBox(type, count - amount);
    }

    public String summary() {
        return type == null ? "비어 있음" : type.ammoId + " ×" + count + " / " + capacity(type);
    }

    public String encode() {
        return VERSION + "/" + type.ammoId + "/" + count;
    }

    public static IronAmmoBox decode(String value) {
        if (value == null) {
            return null;
        }
        String[] fields = value.split("/", -1);
        if (fields.length != 3 || !VERSION.equals(fields[0])) {
            return null;
        }
        GunType type = GunType.fromAmmoId(fields[1]);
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
