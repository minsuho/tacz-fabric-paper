package io.github.minsuho.taczport.gun;

/** Fixed-pack Minigun heat, in thousandths of one game heat unit. */
public record MinigunHeat(int amount, boolean locked) {
    public static final String ITEM_KEY = "minigun_heat";
    public static final int MAX = 500_000;
    public static final MinigunHeat COLD = new MinigunHeat(0, false);
    static final int OVERHEAT_DELAY = 50;

    public MinigunHeat {
        if (amount < 0 || amount > MAX || (amount == 0 && locked) || (amount == MAX && !locked)) {
            throw new IllegalArgumentException("Invalid Minigun heat");
        }
    }

    public int encode() {
        return locked ? -amount : amount;
    }

    public static MinigunHeat decode(int value) {
        if (value < -MAX || value >= MAX) {
            return null;
        }
        return value == 0 ? COLD : new MinigunHeat(Math.abs(value), value < 0);
    }

    public MinigunHeat afterShot() {
        int next = Math.min(MAX, amount + 2000);
        return new MinigunHeat(next, locked || next == MAX);
    }

    public MinigunHeat coolHeld(long ticksSinceRequest) {
        // The original subtracts elapsed time since approval times the cooling factor on every tick.
        if (ticksSinceRequest < (locked ? OVERHEAT_DELAY : 1)) {
            return this;
        }
        return cool((int) Math.min(MAX, 75 * Math.min(ticksSinceRequest, MAX)));
    }

    public MinigunHeat coolStowed() {
        return cool(3250);
    }

    private MinigunHeat cool(int delta) {
        return amount <= delta ? COLD : new MinigunHeat(amount - delta, locked);
    }
}
