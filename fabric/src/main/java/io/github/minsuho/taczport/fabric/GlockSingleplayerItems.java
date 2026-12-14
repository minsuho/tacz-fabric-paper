package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.protocol.GlockProtocol;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

import java.util.UUID;

final class GlockSingleplayerItems {
    private static final Identifier MODEL = Identifier.parse(GlockProtocol.MODEL);
    private static final String STATE = "taczport_glock";
    private static final String AMMO = "taczport_glock_ammo";
    private static final int VERSION = 1;

    private GlockSingleplayerItems() {
    }

    static ItemStack create() {
        ItemStack item = new ItemStack(Items.PAPER);
        item.set(DataComponents.ITEM_MODEL, MODEL);
        item.set(DataComponents.MAX_STACK_SIZE, 1);
        item.set(DataComponents.CUSTOM_NAME, Component.literal("Glock 17"));
        write(item, new GlockState(UUID.randomUUID(), 16, true));
        return item;
    }

    static ItemStack ammo() {
        ItemStack item = new ItemStack(Items.IRON_NUGGET, 34);
        item.set(DataComponents.CUSTOM_NAME, Component.translatable("item.taczport.glock_reserve"));
        CustomData.update(DataComponents.CUSTOM_DATA, item, tag -> tag.putInt(AMMO, VERSION));
        return item;
    }

    static boolean marked(ItemStack item) {
        CustomData data = item.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().contains(STATE);
    }

    static GlockState read(ItemStack item) {
        if (!item.is(Items.PAPER) || item.getCount() != 1 || !MODEL.equals(item.get(DataComponents.ITEM_MODEL))) {
            return null;
        }
        CustomData data = item.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return null;
        }
        CompoundTag tag = data.copyTag().getCompoundOrEmpty(STATE);
        if (tag.getIntOr("version", 0) != VERSION) {
            return null;
        }
        int magazine = tag.getIntOr("magazine", -1);
        int chamber = tag.getByte("chamber").orElse((byte) -1);
        var most = tag.getLong("id_most");
        var least = tag.getLong("id_least");
        if (most.isEmpty() || least.isEmpty() || magazine < 0 || magazine > GlockState.CAPACITY
                || (chamber != 0 && chamber != 1)) {
            return null;
        }
        return new GlockState(new UUID(most.get(), least.get()), magazine, chamber == 1);
    }

    static void write(ItemStack item, GlockState state) {
        var tag = new CompoundTag();
        tag.putInt("version", VERSION);
        tag.putLong("id_most", state.id().getMostSignificantBits());
        tag.putLong("id_least", state.id().getLeastSignificantBits());
        tag.putInt("magazine", state.magazine());
        tag.putBoolean("chamber", state.chambered());
        CustomData.update(DataComponents.CUSTOM_DATA, item, data -> data.put(STATE, tag));
    }

    static int reserve(Inventory inventory) {
        int total = 0;
        for (ItemStack item : inventory.getNonEquipmentItems()) {
            if (isAmmo(item)) {
                total += item.getCount();
            }
        }
        return total;
    }

    static int consume(Inventory inventory, int limit) {
        int used = 0;
        var items = inventory.getNonEquipmentItems();
        for (int slot = 0; slot < items.size() && used < limit; slot++) {
            ItemStack item = items.get(slot);
            if (isAmmo(item)) {
                int taken = Math.min(item.getCount(), limit - used);
                inventory.removeItem(slot, taken);
                used += taken;
            }
        }
        return used;
    }

    private static boolean isAmmo(ItemStack item) {
        return item.is(Items.IRON_NUGGET) && item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getIntOr(AMMO, 0) == VERSION;
    }
}
