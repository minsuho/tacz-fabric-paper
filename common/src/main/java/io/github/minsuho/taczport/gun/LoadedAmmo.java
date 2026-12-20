package io.github.minsuho.taczport.gun;

import java.util.BitSet;

/** Tracks virtual rounds in firing order, including the chamber when occupied. */
public final class LoadedAmmo {
    public static final byte[] PHYSICAL = {};
    private static final byte[] VIRTUAL_CHAMBER = {1};

    private LoadedAmmo() {
    }

    public static byte[] feed(byte[] rounds, int loaded, ReloadAmmo.Feed supply, boolean intoChamber) {
        if (supply.virtualRounds() == 0 && (!intoChamber || rounds.length == 0)) {
            return rounds;
        }
        var virtual = BitSet.valueOf(rounds);
        if (intoChamber) {
            // A shell fed directly into the chamber goes ahead of the existing tube.
            for (int index = virtual.previousSetBit(loaded - 1); index >= 0; index = virtual.previousSetBit(index - 1)) {
                virtual.set(index + 1);
                virtual.clear(index);
            }
            virtual.set(0, supply.virtualRounds() != 0);
        } else {
            int nextTotal = loaded + supply.rounds();
            virtual.set(nextTotal - supply.virtualRounds(), nextTotal);
        }
        return virtual.toByteArray();
    }

    public static byte[] fire(byte[] rounds, int previousTotal, int nextTotal) {
        return rounds.length == 0 || previousTotal == nextTotal ? rounds
                : BitSet.valueOf(rounds).get(previousTotal - nextTotal, previousTotal).toByteArray();
    }

    public static int refundable(byte[] rounds, GlockState gun) {
        int skipChamber = gun.chambered() ? 1 : 0;
        return rounds.length == 0 ? gun.magazine()
                : gun.magazine() - BitSet.valueOf(rounds).get(skipChamber, gun.total()).cardinality();
    }

    public static byte[] keepChamber(byte[] rounds, GlockState gun) {
        return gun.chambered() && rounds.length > 0 && (rounds[0] & 1) != 0 ? VIRTUAL_CHAMBER.clone() : PHYSICAL;
    }

    public static byte[] legacy(int virtualCount, int total) {
        if (virtualCount <= 0) {
            return PHYSICAL;
        }
        // Older test items only recorded a count. Their previous refund rule treated it as a suffix.
        var virtual = new BitSet();
        virtual.set(Math.max(0, total - virtualCount), total);
        return virtual.toByteArray();
    }
}
