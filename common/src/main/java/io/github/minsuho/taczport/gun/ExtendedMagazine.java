package io.github.minsuho.taczport.gun;

/** A supported fixed-pack magazine profile and its game inventory settlement. */
public record ExtendedMagazine(String gunId, Part part, int capacity, Timing timing) {
    public static final String GUN_ID = "tacz:scar_mk20";
    public static final int BASE_CAPACITY = 10;
    public static final String CAPACITY_MARKER = "taczport:mag_capacity/";

    public enum Part {
        LEVEL_1(1, "tacz:extended_mag_1"),
        LEVEL_2(2, "tacz:extended_mag_2"),
        LEVEL_3(3, "tacz:extended_mag_3");

        public final int level;
        public final String id;
        public final String displayName;

        Part(int level, String id) {
            this.level = level;
            this.id = id;
            this.displayName = "확장 탄창 " + level;
        }

        public static Part fromId(String id) {
            return switch (id) {
                case "tacz:extended_mag_1" -> LEVEL_1;
                case "tacz:extended_mag_2" -> LEVEL_2;
                case "tacz:extended_mag_3" -> LEVEL_3;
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
            case GunType.AK12_ID, GunType.AK74M_ID, GunType.AK47_ID, GunType.G36K_ID,
                    GunType.MCX_SPEAR_LT_ID, GunType.URGI_ID, GunType.QBZ_191_ID, GunType.SCAR_L_ID -> 30;
            case GunType.RPK_ID -> 40;
            case GunType.FN_FAL_ID, GunType.HK_G3_ID, GunType.SCAR_H_ID -> 20;
            case null, default -> 0;
        };
    }

    public static boolean usesCapacityMarker(String id) {
        return baseCapacity(id) > 0;
    }

    public static int maxCapacity(String gunId) {
        return switch (gunId) {
            case GunType.G36K_ID -> 100;
            case GunType.QBZ_191_ID, GunType.RPK_ID -> 75;
            case GunType.SCAR_L_ID -> 70;
            case null, default -> GunType.MAX_PACK_CAPACITY;
        };
    }

    public boolean supports(GunType gun) {
        return gun.packId.equals(gunId) && gun.capacity == baseCapacity(gunId)
                && capacity > gun.capacity && capacity <= maxCapacity(gunId);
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
