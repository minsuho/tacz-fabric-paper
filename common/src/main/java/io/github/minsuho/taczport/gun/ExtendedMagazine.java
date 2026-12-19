package io.github.minsuho.taczport.gun;

import java.util.List;

/** A supported fixed-pack magazine profile and its game inventory settlement. */
public record ExtendedMagazine(String gunId, Part part, int capacity, Timing timing, Timing burstTiming) {
    public ExtendedMagazine(String gunId, Part part, int capacity, Timing timing) {
        this(gunId, part, capacity, timing, null);
    }

    Timing timing(FireMode mode) {
        return mode == FireMode.BURST && burstTiming != null ? burstTiming : timing;
    }

    public static final String GUN_ID = "tacz:scar_mk20";
    public static final int BASE_CAPACITY = 10;
    public static final int LEVEL_COUNT = 3;
    public static final String CAPACITY_MARKER = "taczport:mag_capacity/";
    private static final List<Part> STANDARD_PARTS = List.of(Part.LEVEL_1, Part.LEVEL_2, Part.LEVEL_3);
    private static final List<Part> LIGHT_PARTS = List.of(Part.LIGHT_LEVEL_1, Part.LIGHT_LEVEL_2, Part.LIGHT_LEVEL_3);
    private static final List<Part> SNIPER_PARTS = List.of(Part.SNIPER_LEVEL_1, Part.SNIPER_LEVEL_2, Part.SNIPER_LEVEL_3);

    private static final List<Part> SHOTGUN_PARTS = List.of(Part.SHOTGUN_LEVEL_1, Part.SHOTGUN_LEVEL_2, Part.SHOTGUN_LEVEL_3);

    public enum Part {
        LEVEL_1(1, "tacz:extended_mag_1", "확장 탄창 "),
        LEVEL_2(2, "tacz:extended_mag_2", "확장 탄창 "),
        LEVEL_3(3, "tacz:extended_mag_3", "확장 탄창 "),
        LIGHT_LEVEL_1(1, "tacz:light_extended_mag_1", "경량 확장 탄창 "),
        LIGHT_LEVEL_2(2, "tacz:light_extended_mag_2", "경량 확장 탄창 "),
        LIGHT_LEVEL_3(3, "tacz:light_extended_mag_3", "경량 확장 탄창 "),
        SNIPER_LEVEL_1(1, "tacz:sniper_extended_mag_1", "저격총 확장 탄창 "),
        SNIPER_LEVEL_2(2, "tacz:sniper_extended_mag_2", "저격총 확장 탄창 "),
        SNIPER_LEVEL_3(3, "tacz:sniper_extended_mag_3", "저격총 확장 탄창 "),
        SHOTGUN_LEVEL_1(1, "tacz:shotgun_extended_mag_1", "산탄총 확장 탄창 "),
        SHOTGUN_LEVEL_2(2, "tacz:shotgun_extended_mag_2", "산탄총 확장 탄창 "),
        SHOTGUN_LEVEL_3(3, "tacz:shotgun_extended_mag_3", "산탄총 확장 탄창 ");

        public final int level;
        public final String id;
        public final String displayName;

        Part(int level, String id, String displayPrefix) {
            this.level = level;
            this.id = id;
            this.displayName = displayPrefix + level;
        }

        public static Part fromId(String id) {
            return switch (id) {
                case "tacz:extended_mag_1" -> LEVEL_1;
                case "tacz:extended_mag_2" -> LEVEL_2;
                case "tacz:extended_mag_3" -> LEVEL_3;
                case "tacz:light_extended_mag_1" -> LIGHT_LEVEL_1;
                case "tacz:light_extended_mag_2" -> LIGHT_LEVEL_2;
                case "tacz:light_extended_mag_3" -> LIGHT_LEVEL_3;
                case "tacz:sniper_extended_mag_1" -> SNIPER_LEVEL_1;
                case "tacz:sniper_extended_mag_2" -> SNIPER_LEVEL_2;
                case "tacz:sniper_extended_mag_3" -> SNIPER_LEVEL_3;
                case "tacz:shotgun_extended_mag_1" -> SHOTGUN_LEVEL_1;
                case "tacz:shotgun_extended_mag_2" -> SHOTGUN_LEVEL_2;
                case "tacz:shotgun_extended_mag_3" -> SHOTGUN_LEVEL_3;
                case null, default -> null;
            };
        }
    }

    public record Timing(int tacticalFeed, int tacticalReady, int emptyFeed, int emptyReady) {
        public Timing {
            if (tacticalFeed < 1 || tacticalReady < tacticalFeed || emptyFeed < 1 || emptyReady < emptyFeed) {
                throw new IllegalArgumentException("invalid magazine timing");
            }
        }
    }

    static int baseCapacity(String id) {
        return switch (id) {
            case GUN_ID -> BASE_CAPACITY;
            case GunType.AA12_ID -> GunType.AA12_CAPACITY;
            case GunType.SPAS_12_ID, GunType.M1866_ID, GunType.M870_ID -> GunType.M870_CAPACITY;
            case M1014Reload.GUN_ID -> M1014Reload.BASE_CAPACITY;
            case GunType.AI_AWP_ID, GunType.M700_ID, GunType.M95_ID -> 5;
            case GunType.HM50B_ID, GunPackCatalog.M107_ID, GunType.MK14_ID, GunType.SKS_TACTICAL_ID -> 10;
            case GunType.AK12_ID, GunType.AK74M_ID, GunType.AK47_ID, GunType.G36K_ID,
                    GunType.MCX_SPEAR_LT_ID, GunType.URGI_ID, GunType.QBZ_191_ID, GunType.SCAR_L_ID, GunType.MP5A5_ID,
                    GunType.TYPE_81_ID, GunType.M16A4_ID, GunType.MK18_ID, GunType.M4A1_ID, GunType.HK416D_ID, GunType.AUG_ID, GunType.QBZ_95_ID -> 30;
            case GunType.RPK_ID -> 40;
            case GunType.CZ75_ID -> 16;
            case GunType.UZI_ID, GunType.TEC_9_ID -> GunType.OPEN_BOLT_AUTO_CAPACITY;
            case GunType.M249_ID, GunType.PKM_ID, GunType.FN_EVOLYS_ID -> GunType.BELT_CAPACITY;
            case GunType.GOLDEN_DEAGLE_ID -> 9;
            case GunType.P320_ID -> 12;
            case GunType.M1911_ID, GunType.DEAGLE_ID -> 7;
            case GunType.GLOCK_17_ID -> 17;
            case GunType.B93R_ID -> 20;
            case GunType.M9A4_ID -> 17;
            case GunType.TIMELESS50_ID -> 8;
            case GunType.HK_MK23_ID -> GunType.HK_MK23_CAPACITY;
            case GunType.QR_24_ID -> 32;
            case GunType.UMP45_ID -> 25;
            case GunType.SPR15HB_ID -> 15;
            case GunType.FN_FAL_ID, GunType.HK_G3_ID, GunType.SCAR_H_ID, GunType.MP7A1_ID, GunType.VECTOR45_ID,
                    GunType.HCAR_ID, GunType.M16A1_ID -> 20;
            case null, default -> 0;
        };
    }

    public static boolean usesCapacityMarker(String id) {
        return baseCapacity(id) > 0;
    }

    public static boolean acceptsPartFamily(String gunId, Part part) {
        return part != null && usesCapacityMarker(gunId) && partsFor(gunId).contains(part);
    }

    static List<Part> partsFor(String gunId) {
        return switch (gunId) {
            case GunType.AI_AWP_ID, GunType.M700_ID, GunType.HM50B_ID, GunType.M95_ID,
                    GunPackCatalog.M107_ID -> SNIPER_PARTS;
            case GunType.AA12_ID, GunType.SPAS_12_ID, M1014Reload.GUN_ID, GunType.M870_ID -> SHOTGUN_PARTS;
            case GunType.MP5A5_ID, GunType.MP7A1_ID, GunType.UMP45_ID, GunType.VECTOR45_ID,
                    GunType.CZ75_ID, GunType.GOLDEN_DEAGLE_ID, GunType.P320_ID, GunType.UZI_ID, GunType.TEC_9_ID,
                    GunType.M1866_ID, GunType.HK_MK23_ID, GunType.M1911_ID, GunType.M9A4_ID, GunType.TIMELESS50_ID,
                    GunType.GLOCK_17_ID, GunType.B93R_ID, GunType.DEAGLE_ID -> LIGHT_PARTS;
            case null, default -> STANDARD_PARTS;
        };
    }

    public static int maxCapacity(String gunId) {
        return switch (gunId) {
            case GunType.AA12_ID -> GunType.AA12_CAPACITY * (LEVEL_COUNT + 1);
            case GunType.SPAS_12_ID, GunType.M870_ID -> GunType.M870_CAPACITY + LEVEL_COUNT;
            case GunType.M1866_ID -> m1866Capacity(LEVEL_COUNT);
            case GunType.HK_MK23_ID -> mk23Capacity(LEVEL_COUNT);
            case GunType.GLOCK_17_ID -> 30;
            case GunType.B93R_ID -> 32;
            case GunType.DEAGLE_ID -> 12;
            case GunType.M4A1_ID -> 60;
            case GunType.HK416D_ID, GunType.G36K_ID -> 100;
            case GunType.QBZ_191_ID, GunType.QBZ_95_ID, GunType.RPK_ID -> 75;
            case GunType.M249_ID, GunType.PKM_ID -> 200;
            case GunType.FN_EVOLYS_ID -> 150;
            case GunType.QR_24_ID -> 72;
            case GunType.SCAR_L_ID -> 70;
            case GunPackCatalog.M107_ID -> 20;
            case null, default -> GunType.MAX_PACK_CAPACITY;
        };
    }

    public static int m1866Capacity(int tier) {
        return GunType.M870_CAPACITY + 2 * tier;
    }

    public static int mk23Capacity(int tier) {
        return GunType.HK_MK23_CAPACITY + 4 * tier;
    }

    public boolean supports(GunType gun) {
        if (!gun.packId.equals(gunId) || gun.capacity != baseCapacity(gunId) || !acceptsPartFamily(gunId, part)
                || capacity <= gun.capacity || capacity > maxCapacity(gunId)) {
            return false;
        }
        return switch (gunId) {
            case GunType.M249_ID, GunType.PKM_ID -> capacity == 50 + 50 * part.level;
            case GunType.FN_EVOLYS_ID -> capacity == GunType.BELT_CAPACITY + 25 * part.level;
            case GunPackCatalog.M107_ID -> capacity == (part.level == 3 ? 20 : 10 + 2 * part.level);
            case GunType.AA12_ID -> capacity == GunType.AA12_CAPACITY * (part.level + 1);
            case GunType.SPAS_12_ID, GunType.M870_ID ->
                    timing == null && gun.m1014Reload != null && capacity == gun.capacity + part.level;
            case M1014Reload.GUN_ID ->
                    timing == null && gun.m1014Reload != null && capacity == gun.capacity + 2 * part.level;
            case GunType.M1866_ID -> timing == null && gun.m1014Reload != null && capacity == m1866Capacity(part.level);
            case GunType.HK_MK23_ID -> timing != null && burstTiming != null && capacity == mk23Capacity(part.level);
            case GunType.M1911_ID -> "tacz:45acp".equals(gun.ammoType.packId) && gun.ammoType.stackSize == 60 && capacity == switch (part) {
                case LIGHT_LEVEL_1 -> 9;
                case LIGHT_LEVEL_2 -> 12;
                case LIGHT_LEVEL_3 -> 14;
                default -> 0;
            };
            case GunType.AUG_ID -> gun.ammoType == AmmoType.NATO_556
                    && capacity == (part.level == 3 ? 50 : 30 + 5 * part.level);
            case GunType.M16A1_ID -> gun.ammoType == AmmoType.NATO_556 && capacity == 20 + 10 * part.level;
            case GunType.MK14_ID -> "tacz:308".equals(gun.ammoType.packId) && gun.ammoType.stackSize == 48
                    && capacity == (part.level == 3 ? 20 : 12 + 3 * part.level);
            case GunType.QBZ_95_ID -> "tacz:58x42".equals(gun.ammoType.packId) && gun.ammoType.stackSize == 60
                    && capacity == (part.level == 3 ? 75 : 30 + 3 * part.level);
            case GunType.SKS_TACTICAL_ID -> "tacz:762x39".equals(gun.ammoType.packId) && gun.ammoType.stackSize == 60
                    && capacity == 10 + 5 * part.level;
            case GunType.M4A1_ID -> gun.ammoType == AmmoType.NATO_556 && capacity == 30 + 10 * part.level;
            case GunType.HK416D_ID -> gun.ammoType == AmmoType.NATO_556
                    && capacity == (part.level == 3 ? 100 : 30 + 10 * part.level);
            case GunType.GLOCK_17_ID, GunType.M9A4_ID ->
                    gun.ammoType == AmmoType.NINE_MM && capacity == 15 + 5 * part.level;
            case GunType.B93R_ID -> gun.ammoType == AmmoType.NINE_MM
                    && capacity == (part.level == 3 ? 32 : 20 + 3 * part.level);
            case GunType.DEAGLE_ID -> gun.ammoType == AmmoType.FIFTY_AE && capacity == 6 + 2 * part.level;
            case GunType.TIMELESS50_ID -> gun.ammoType == AmmoType.FIFTY_AE && capacity == 7 + 2 * part.level;
            default -> true;
        };
    }

    public record ReturnPlan(int[] put, int overflow) {
    }

    /** Existing matching stacks precede empty slots. The caller reserves the old part's destination first. */
    public static ReturnPlan returnRounds(int rounds, int stackLimit, int[] storage) {
        var put = new int[storage.length];
        for (int i = 0; i < storage.length && rounds > 0; i++) {
            if (storage[i] > 0) {
                put[i] = Math.min(rounds, Math.max(0, stackLimit - storage[i]));
                rounds -= put[i];
            }
        }
        for (int i = 0; i < storage.length && rounds > 0; i++) {
            if (storage[i] == 0) {
                put[i] = Math.min(rounds, stackLimit);
                rounds -= put[i];
            }
        }
        return new ReturnPlan(put, rounds);
    }
}
