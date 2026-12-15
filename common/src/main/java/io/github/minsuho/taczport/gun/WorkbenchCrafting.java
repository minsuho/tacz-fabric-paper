package io.github.minsuho.taczport.gun;

import java.util.List;

public enum WorkbenchCrafting {
    EXP3("attachment_workbench", "Attachment Workbench", "부착물 제작대", "EXP3 HCOG", 1,
            List.of(Material.IRON, Material.GOLD, Material.REDSTONE, Material.GLASS)),
    AMMO_556("ammo_workbench", "Ammo Workbench", "탄약 제작대", "5.56×45 예비탄", 45,
            List.of(Material.COPPER, Material.GUNPOWDER));

    public static final int AMMO_556_STACK_LIMIT = 60;
    public static final String BOX_NAME = "item.taczport.iron_ammo_box";
    public static final String BOX_FALLBACK = "Iron Ammo Box";
    public static final int RESULT_SLOT = 4;
    public static final double MAX_DISTANCE_SQUARED = 64;

    public final String recipeId;
    public final String benchName;
    public final String benchFallback;
    public final String title;
    public final String resultName;
    public final int resultCount;
    public final List<Material> materials;

    WorkbenchCrafting(String recipeId, String benchFallback, String title, String resultName, int resultCount,
                      List<Material> materials) {
        this.recipeId = recipeId;
        this.benchName = "block.taczport." + recipeId;
        this.benchFallback = benchFallback;
        this.title = title;
        this.resultName = resultName;
        this.resultCount = resultCount;
        this.materials = materials;
    }

    public static WorkbenchCrafting forBench(String key) {
        return switch (key) {
            case "block.taczport.attachment_workbench" -> EXP3;
            case "block.taczport.ammo_workbench" -> AMMO_556;
            default -> null;
        };
    }

    public String feedback(Status status) {
        return switch (status) {
            case READY -> resultName + " ×" + resultCount + " 제작 완료";
            case MISSING_MATERIALS -> "제작에 필요한 재료가 부족합니다.";
            case NO_SPACE -> "제작 결과를 받을 인벤토리 공간이 부족합니다.";
        };
    }

    public enum Material {
        IRON("minecraft:iron_ingot", 14),
        GOLD("minecraft:gold_ingot", 5),
        REDSTONE("minecraft:redstone", 8),
        GLASS("minecraft:glass", 4),
        COPPER("minecraft:copper_ingot", 15),
        GUNPOWDER("minecraft:gunpowder", 3);

        private final String item;
        private final int required;

        Material(String item, int required) {
            this.item = item;
            this.required = required;
        }

        public String item() {
            return item;
        }

        public int required() {
            return required;
        }

        public static Material of(String item) {
            return switch (item) {
                case "minecraft:iron_ingot" -> IRON;
                case "minecraft:gold_ingot" -> GOLD;
                case "minecraft:redstone" -> REDSTONE;
                case "minecraft:copper_ingot" -> COPPER;
                case "minecraft:gunpowder" -> GUNPOWDER;
                case "minecraft:glass", "minecraft:tinted_glass" -> GLASS;
                default -> item.startsWith("minecraft:") && item.endsWith("_stained_glass") ? GLASS : null;
            };
        }
    }

    public record Stack(Material material, int count, int outputRoom) {
    }

    public enum Status { READY, MISSING_MATERIALS, NO_SPACE }

    public record Plan(Status status, int[] take, int[] put, int[] available) {
        public int available(Material material) {
            return available[material.ordinal()];
        }
    }

    public Plan plan(List<Stack> storage) {
        int[] remaining = new int[Material.values().length];
        int[] available = new int[remaining.length];
        for (Material material : materials) {
            remaining[material.ordinal()] = material.required();
        }
        int[] take = new int[storage.size()];
        for (int slot = 0; slot < storage.size(); slot++) {
            Stack stack = storage.get(slot);
            if (stack.material() != null) {
                int kind = stack.material().ordinal();
                available[kind] += stack.count();
                take[slot] = Math.min(remaining[kind], stack.count());
                remaining[kind] -= take[slot];
            }
        }
        for (int count : remaining) {
            if (count > 0) {
                return failed(Status.MISSING_MATERIALS, storage.size(), available);
            }
        }
        int[] put = new int[storage.size()];
        int unplaced = resultCount;
        for (int slot = 0; slot < storage.size() && unplaced > 0; slot++) {
            put[slot] = Math.min(storage.get(slot).outputRoom(), unplaced);
            unplaced -= put[slot];
        }
        if (unplaced == 0) {
            return new Plan(Status.READY, take, put, available);
        }
        for (int slot = 0; slot < storage.size(); slot++) {
            if (storage.get(slot).count() == take[slot]) {
                put[slot] = unplaced;
                return new Plan(Status.READY, take, put, available);
            }
        }
        return failed(Status.NO_SPACE, storage.size(), available);
    }

    private static Plan failed(Status status, int size, int[] available) {
        return new Plan(status, new int[size], new int[size], available);
    }
}
