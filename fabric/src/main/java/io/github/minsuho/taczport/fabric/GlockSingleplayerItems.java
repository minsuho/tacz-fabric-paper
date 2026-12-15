package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.gun.GunType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class GlockSingleplayerItems {
    private static final String STATE = "taczport_glock";
    private static final String AMMO = "taczport_glock_ammo";
    private static final String FIRE_MODE = "taczport_m4a1_fire_mode";
    private static final String OPTIC = "taczport_m4a1_optic";

    private GlockSingleplayerItems() {
    }

    static ItemStack create(GunType gunType) {
        ItemStack item = new ItemStack(Items.PAPER);
        item.set(DataComponents.ITEM_MODEL, GunModels.id(gunType));
        item.set(DataComponents.MAX_STACK_SIZE, 1);
        item.set(DataComponents.CUSTOM_NAME, Component.literal(gunType.displayName));
        write(item, gunType.newItem());
        return item;
    }

    static ItemStack ammo(GunType gunType) {
        ItemStack item = new ItemStack(Items.IRON_NUGGET, gunType.capacity * 2);
        item.set(DataComponents.CUSTOM_NAME, gunType == GunType.GLOCK_17 ? Component.translatable("item.taczport.glock_reserve")
                : Component.literal(gunType.displayName + " (" + gunType.ammoId + ")"));
        CustomData.update(DataComponents.CUSTOM_DATA, item, tag -> tag.putInt(AMMO, gunType.storageTag));
        return item;
    }

    static boolean marked(ItemStack item) {
        CustomData data = item.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().contains(STATE);
    }

    static GlockState read(ItemStack item) {
        if (!item.is(Items.PAPER) || item.getCount() != 1) {
            return null;
        }
        CustomData data = item.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return null;
        }
        CompoundTag root = data.copyTag();
        CompoundTag tag = root.getCompoundOrEmpty(STATE);
        GunType gunType = GunType.fromStorageTag(tag.getIntOr("version", 0));
        if (gunType == null || !GunModels.matches(item, gunType)) {
            return null;
        }
        int magazine = tag.getIntOr("magazine", -1);
        int chamber = tag.getByte("chamber").orElse((byte) -1);
        var most = tag.getLong("id_most");
        var least = tag.getLong("id_least");
        if (most.isEmpty() || least.isEmpty() || magazine < 0 || magazine > gunType.capacity
                || (chamber != 0 && chamber != 1)) {
            return null;
        }
        FireMode mode = gunType == GunType.M4A1 && root.contains(FIRE_MODE)
                ? FireMode.fromCode(root.getByte(FIRE_MODE).orElse((byte) -1)) : FireMode.SEMI;
        boolean optic = gunType == GunType.M4A1 && root.contains(OPTIC);
        if (mode == null || (optic && !GunType.M4A1_OPTIC_ID.equals(root.getStringOr(OPTIC, "")))) {
            return null;
        }
        return new GlockState(new UUID(most.get(), least.get()), magazine, chamber == 1, gunType, mode, optic);
    }

    static void write(ItemStack item, GlockState state) {
        var tag = new CompoundTag();
        tag.putInt("version", state.gunType().storageTag);
        tag.putLong("id_most", state.id().getMostSignificantBits());
        tag.putLong("id_least", state.id().getLeastSignificantBits());
        tag.putInt("magazine", state.magazine());
        tag.putBoolean("chamber", state.chambered());
        CustomData.update(DataComponents.CUSTOM_DATA, item, data -> {
            data.put(STATE, tag);
            if (state.gunType() == GunType.M4A1) {
                data.putByte(FIRE_MODE, (byte) state.fireMode().ordinal());
                if (state.optic()) {
                    data.putString(OPTIC, GunType.M4A1_OPTIC_ID);
                } else {
                    data.remove(OPTIC);
                }
            }
        });
        if (state.gunType() == GunType.M4A1 && GunModels.hasM4A1Optic(item) != state.optic()) {
            var model = item.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY);
            var strings = new ArrayList<>(model.strings());
            if (state.optic()) {
                strings.add(GunType.M4A1_OPTIC_ID);
            } else {
                strings.removeIf(GunType.M4A1_OPTIC_ID::equals);
            }
            item.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(model.floats(), model.flags(),
                    List.copyOf(strings), model.colors()));
        }
    }

    static int reserve(Inventory inventory, GunType gunType) {
        int total = 0;
        for (ItemStack item : inventory.getNonEquipmentItems()) {
            if (isAmmo(item, gunType)) {
                total += item.getCount();
            }
        }
        return total;
    }

    static int consume(Inventory inventory, GunType gunType, int limit) {
        int used = 0;
        var items = inventory.getNonEquipmentItems();
        for (int slot = 0; slot < items.size() && used < limit; slot++) {
            ItemStack item = items.get(slot);
            if (isAmmo(item, gunType)) {
                int taken = Math.min(item.getCount(), limit - used);
                inventory.removeItem(slot, taken);
                used += taken;
            }
        }
        return used;
    }

    private static boolean isAmmo(ItemStack item, GunType gunType) {
        return item.is(Items.IRON_NUGGET) && item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getIntOr(AMMO, 0) == gunType.storageTag;
    }
}
