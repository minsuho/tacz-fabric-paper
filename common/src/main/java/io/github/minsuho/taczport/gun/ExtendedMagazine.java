package io.github.minsuho.taczport.gun;

/** The first supported fixed-pack magazine profile and its game inventory settlement. */
public record ExtendedMagazine(int capacity, Timing timing) {
    public static final String GUN_ID = "tacz:scar_mk20";
    public static final String ITEM_ID = "tacz:extended_mag_1";
    public static final int BASE_CAPACITY = 10;
    public static final String NAME = "확장 탄창 1";
    public static final String CAPACITY_MARKER = "taczport:mag_capacity/";

    public record Timing(int tacticalFeed, int tacticalReady, int emptyFeed, int emptyReady) {
        public Timing {
            if (tacticalFeed < 1 || tacticalReady < tacticalFeed || emptyFeed < 1 || emptyReady < emptyFeed) {
                throw new IllegalArgumentException("invalid magazine timing");
            }
        }
    }

    public boolean supports(GunType gun) {
        return GUN_ID.equals(gun.packId) && gun.capacity == BASE_CAPACITY
                && capacity > gun.capacity && capacity <= GunType.MAX_PACK_CAPACITY;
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
