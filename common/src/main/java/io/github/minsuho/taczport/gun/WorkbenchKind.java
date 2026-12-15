package io.github.minsuho.taczport.gun;

/** Visual families of the existing barrel-backed workbenches. */
public enum WorkbenchKind {
    NONE(0, null),
    GUN(1, WorkbenchCrafting.M4A1),
    AMMO(2, WorkbenchCrafting.AMMO_556),
    ATTACHMENT(3, WorkbenchCrafting.EXP3);

    private final int wireId;
    private final WorkbenchCrafting bench;

    WorkbenchKind(int wireId, WorkbenchCrafting bench) {
        this.wireId = wireId;
        this.bench = bench;
    }

    public int wireId() {
        return wireId;
    }

    public String assetName() {
        return bench.recipeId;
    }

    public static WorkbenchKind forBench(WorkbenchCrafting bench) {
        if (bench == WorkbenchCrafting.M4A1) {
            return GUN;
        }
        if (bench == WorkbenchCrafting.AMMO_556) {
            return AMMO;
        }
        return bench == WorkbenchCrafting.EXP3 ? ATTACHMENT : NONE;
    }

    public static WorkbenchKind fromWire(int id) {
        return switch (id) {
            case 0 -> NONE;
            case 1 -> GUN;
            case 2 -> AMMO;
            case 3 -> ATTACHMENT;
            default -> null;
        };
    }
}
