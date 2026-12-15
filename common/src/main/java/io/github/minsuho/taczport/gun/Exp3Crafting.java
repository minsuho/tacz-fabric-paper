package io.github.minsuho.taczport.gun;

import java.util.List;

public final class Exp3Crafting {
    public static final String BENCH_NAME = "block.taczport.attachment_workbench";
    public static final String BENCH_FALLBACK = "Attachment Workbench";
    public static final String TITLE = "부착물 제작대";
    public static final int RESULT_SLOT = 4;
    public static final double MAX_DISTANCE_SQUARED = 64;

    public enum Material {
        IRON("minecraft:iron_ingot", 14),
        GOLD("minecraft:gold_ingot", 5),
        REDSTONE("minecraft:redstone", 8),
        GLASS("minecraft:glass", 4);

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
                case "minecraft:glass", "minecraft:tinted_glass" -> GLASS;
                default -> item.startsWith("minecraft:") && item.endsWith("_stained_glass") ? GLASS : null;
            };
        }
    }

    public record Stack(Material material, int count) {
    }

    public enum Status { READY, MISSING_MATERIALS, NO_SPACE }

    public record Plan(Status status, int destination, int[] take, int[] available) {
        public int available(Material material) {
            return available[material.ordinal()];
        }
    }

    private Exp3Crafting() {
    }

    public static Plan plan(List<Stack> storage) {
        Material[] materials = Material.values();
        int[] remaining = new int[materials.length];
        int[] available = new int[materials.length];
        for (Material material : materials) {
            remaining[material.ordinal()] = material.required();
        }
        int[] take = new int[storage.size()];
        int destination = -1;
        for (int slot = 0; slot < storage.size(); slot++) {
            Stack stack = storage.get(slot);
            if (stack.material() != null) {
                int kind = stack.material().ordinal();
                available[kind] += stack.count();
                take[slot] = Math.min(remaining[kind], stack.count());
                remaining[kind] -= take[slot];
            }
            if (destination < 0 && stack.count() == take[slot]) {
                destination = slot;
            }
        }
        for (int count : remaining) {
            if (count > 0) {
                return new Plan(Status.MISSING_MATERIALS, -1, new int[storage.size()], available);
            }
        }
        return destination < 0 ? new Plan(Status.NO_SPACE, -1, new int[storage.size()], available)
                : new Plan(Status.READY, destination, take, available);
    }
}
