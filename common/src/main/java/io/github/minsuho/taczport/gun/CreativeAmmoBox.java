package io.github.minsuho.taczport.gun;

public final class CreativeAmmoBox {
    public static final String KEY = "creative_ammo_box";
    public static final String EMPTY = "1/";
    public static final String UNIVERSAL = "1/*";
    public static final String BOUND_NAME = "item.taczport.creative_ammo_box";
    public static final String UNIVERSAL_NAME = "item.taczport.universal_creative_ammo_box";

    private CreativeAmmoBox() {
    }

    public static boolean valid(String value) {
        return value != null && value.startsWith(EMPTY)
                && (EMPTY.equals(value) || UNIVERSAL.equals(value)
                || GunPackCatalog.validId(value.substring(EMPTY.length())));
    }

    public static AmmoType caliber(String id, GunPackCatalog catalog) {
        AmmoType builtIn = AmmoType.fromPackId(id);
        return builtIn != null || catalog == null ? builtIn : catalog.externalAmmo(id);
    }

    public static String bind(AmmoType type) {
        return EMPTY + type.packId;
    }

    public static String selection(String input, GunPackCatalog catalog) {
        return switch (input) {
            case "empty" -> EMPTY;
            case "all" -> UNIVERSAL;
            default -> {
                AmmoType type = caliber(input, catalog);
                yield type == null ? null : bind(type);
            }
        };
    }

    public static boolean supplies(String value, AmmoType type) {
        return UNIVERSAL.equals(value) || value != null && value.startsWith(EMPTY)
                && value.length() == EMPTY.length() + type.packId.length()
                && value.regionMatches(EMPTY.length(), type.packId, 0, type.packId.length());
    }

}
