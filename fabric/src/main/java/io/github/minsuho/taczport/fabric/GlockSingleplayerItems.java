package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.AmmoType;
import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.M4A1Stock;
import io.github.minsuho.taczport.gun.ReloadAmmo;
import io.github.minsuho.taczport.gun.RefitSession;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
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
    private static final String OPTIC = "taczport_m4a1_optic";
    private static final String STOCK = "taczport_m4a1_stock";
    private static final String STOCK_ITEM = "taczport_m4a1_stock_item";
    private static final String HK416D_STOCK = "taczport_hk416d_stock";
    private static final String OPTIC_ITEM = "taczport_m4a1_optic_item";
    private static final String ATTACHMENT = "taczport_attachment";

    private GlockSingleplayerItems() {
    }

    static ItemStack create(GunType gunType) {
        return create(gunType.newItem());
    }

    static ItemStack create(GlockState state) {
        GunType gunType = state.gunType();
        ItemStack item = new ItemStack(Items.PAPER);
        item.set(DataComponents.ITEM_MODEL, GunModels.id(gunType));
        if (gunType.usesModelMarker()) {
            item.set(DataComponents.CUSTOM_MODEL_DATA,
                    new CustomModelData(List.of(), List.of(), List.of(gunType.modelId), List.of()));
        }
        item.set(DataComponents.MAX_STACK_SIZE, 1);
        item.set(DataComponents.CUSTOM_NAME, Component.literal(gunType.displayName));
        write(item, state);
        return item;
    }

    static ItemStack createCrafted(GlockState state) {
        ItemStack item = create(state);
        if (state.gunType() == GunType.M4A1) {
            writeStock(item, M4A1Stock.M4SS, null);
        } else if (state.gunType() == GunType.HK416D) {
            CustomData.update(DataComponents.CUSTOM_DATA, item,
                    data -> data.putString(HK416D_STOCK, GunType.HK416D_STOCK_ID));
            writeStockMarker(item, GunType.HK416D_STOCK_ID);
        }
        return item;
    }

    static ItemStack ammo(AmmoType type, int amount) {
        ItemStack item = new ItemStack(Items.IRON_NUGGET, amount);
        item.set(DataComponents.MAX_STACK_SIZE, type.stackSize);
        item.set(DataComponents.CUSTOM_NAME, switch (type) {
            case NINE_MM -> Component.translatable("item.taczport.glock_reserve");
            case FIFTY_AE -> Component.literal("Desert Eagle (" + type.packId + ")");
            case NATO_556 -> Component.literal("M4A1 (" + type.packId + ")");
        });
        CustomData.update(DataComponents.CUSTOM_DATA, item, tag -> tag.putInt(AMMO, type.storageTag));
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
        String modeKey = modeKey(gunType);
        FireMode mode = gunType.hasFireSelector() && root.contains(modeKey)
                ? FireMode.fromCode(root.getByte(modeKey).orElse((byte) -1)) : FireMode.SEMI;
        boolean optic = gunType == GunType.M4A1 && root.contains(OPTIC);
        if (!gunType.supportsMode(mode) || (optic && !GunType.M4A1_OPTIC_ID.equals(root.getStringOr(OPTIC, "")))) {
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
            if (state.gunType().hasFireSelector()) {
                data.putByte(modeKey(state.gunType()), (byte) state.fireMode().ordinal());
            }
            if (state.gunType() == GunType.M4A1) {
                if (state.optic()) {
                    data.putString(OPTIC, GunType.M4A1_OPTIC_ID);
                } else {
                    data.remove(OPTIC);
                    data.remove(OPTIC_ITEM);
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

    static ItemStack optic() {
        var item = new ItemStack(Items.AMETHYST_SHARD);
        item.set(DataComponents.CUSTOM_NAME, Component.literal("EXP3 HCOG"));
        item.set(DataComponents.MAX_STACK_SIZE, 1);
        CustomData.update(DataComponents.CUSTOM_DATA, item, tag -> tag.putString(ATTACHMENT, GunType.M4A1_OPTIC_ID));
        return item;
    }

    private static boolean isOptic(ItemStack item) {
        return isAttachment(item, Items.AMETHYST_SHARD, GunType.M4A1_OPTIC_ID);
    }

    private static boolean isAttachment(ItemStack item, Item material, String id) {
        var data = item.get(DataComponents.CUSTOM_DATA);
        return item.is(material) && item.getCount() == 1 && data != null
                && id.equals(data.copyTag().getStringOr(ATTACHMENT, ""));
    }

    static boolean hasSavedOptic(ItemStack rifle) {
        var data = rifle.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().contains(OPTIC_ITEM);
    }

    static ItemStack installedOptic(ServerPlayer player, ItemStack rifle) {
        var data = rifle.get(DataComponents.CUSTOM_DATA);
        var saved = data == null ? null : data.copyTag().get(OPTIC_ITEM);
        if (saved == null) {
            return optic();
        }
        return ItemStack.CODEC.parse(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), saved)
                .result().filter(GlockSingleplayerItems::isOptic).orElse(ItemStack.EMPTY);
    }

    static boolean installOptic(ServerPlayer player, GlockState gun, int sourceSlot) {
        var inventory = player.getInventory();
        var source = inventory.getItem(sourceSlot);
        var held = player.getMainHandItem();
        if (gun.optic() || !isOptic(source) || hasSavedOptic(held)) {
            return false;
        }
        var saved = ItemStack.CODEC.encodeStart(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), source)
                .result();
        if (saved.isEmpty()) {
            return false;
        }
        var updated = held.copy();
        write(updated, gun.withOptic(true));
        CustomData.update(DataComponents.CUSTOM_DATA, updated, data -> data.put(OPTIC_ITEM, saved.get()));
        inventory.setItem(inventory.getSelectedSlot(), updated);
        inventory.setItem(sourceSlot, ItemStack.EMPTY);
        inventory.setChanged();
        return true;
    }

    static String removeOptic(ServerPlayer player, GlockState gun) {
        var inventory = player.getInventory();
        int destination = inventory.getFreeSlot();
        if (destination < 0) {
            return RefitSession.NO_SPACE;
        }
        var held = player.getMainHandItem();
        var optic = installedOptic(player, held);
        if (optic.isEmpty()) {
            return "저장된 EXP3를 읽을 수 없어 장착 상태를 유지했습니다.";
        }
        var updated = held.copy();
        write(updated, gun.withOptic(false));
        inventory.setItem(inventory.getSelectedSlot(), updated);
        inventory.setItem(destination, optic);
        inventory.setChanged();
        return null;
    }

    static M4A1Stock stockState(ItemStack rifle) {
        var data = rifle.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        M4A1Stock stock = data.contains(STOCK) ? M4A1Stock.fromId(data.getStringOr(STOCK, "")) : M4A1Stock.OEM;
        return stock != M4A1Stock.M4SS && data.contains(STOCK_ITEM) ? null : stock;
    }

    static ItemStack stockItem() {
        var item = new ItemStack(Items.BRICK);
        item.set(DataComponents.CUSTOM_NAME, Component.literal(M4A1Stock.ITEM_NAME));
        item.set(DataComponents.MAX_STACK_SIZE, 1);
        CustomData.update(DataComponents.CUSTOM_DATA, item, tag -> tag.putString(ATTACHMENT, M4A1Stock.M4SS.id));
        return item;
    }

    static ItemStack installedStock(ServerPlayer player, ItemStack rifle) {
        var data = rifle.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        var saved = data.get(STOCK_ITEM);
        if (saved == null) {
            return stockItem();
        }
        return ItemStack.CODEC.parse(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), saved)
                .result().filter(item -> isAttachment(item, Items.BRICK, M4A1Stock.M4SS.id)).orElse(ItemStack.EMPTY);
    }

    private static void writeStock(ItemStack rifle, M4A1Stock stock, Tag source) {
        CustomData.update(DataComponents.CUSTOM_DATA, rifle, data -> {
            data.putString(STOCK, stock.id);
            if (source == null) {
                data.remove(STOCK_ITEM);
            } else {
                data.put(STOCK_ITEM, source);
            }
        });
        writeStockMarker(rifle, stock.id);
    }

    private static void writeStockMarker(ItemStack rifle, String stockId) {
        var model = rifle.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY);
        var strings = new ArrayList<>(model.strings());
        strings.removeIf(id -> M4A1Stock.fromId(id) != null || GunType.HK416D_STOCK_ID.equals(id));
        strings.add(stockId);
        rifle.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(model.floats(), model.flags(),
                List.copyOf(strings), model.colors()));
    }

    static boolean installStock(ServerPlayer player, M4A1Stock current, int slot) {
        var inventory = player.getInventory();
        var source = inventory.getItem(slot);
        if (current == null || !isAttachment(source, Items.BRICK, M4A1Stock.M4SS.id)) {
            return false;
        }
        var held = player.getMainHandItem();
        var previous = current == M4A1Stock.M4SS ? installedStock(player, held) : ItemStack.EMPTY;
        if (current == M4A1Stock.M4SS && previous.isEmpty()) {
            return false;
        }
        var saved = ItemStack.CODEC.encodeStart(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), source)
                .result();
        if (saved.isEmpty()) {
            return false;
        }
        var updated = held.copy();
        writeStock(updated, M4A1Stock.M4SS, saved.get());
        inventory.setItem(inventory.getSelectedSlot(), updated);
        inventory.setItem(slot, previous);
        inventory.setChanged();
        return true;
    }

    static String changeStock(ServerPlayer player, M4A1Stock current) {
        if (current == null) {
            return M4A1Stock.INVALID;
        }
        var inventory = player.getInventory();
        var held = player.getMainHandItem();
        var updated = held.copy();
        writeStock(updated, current == M4A1Stock.EMPTY ? M4A1Stock.OEM : M4A1Stock.EMPTY, null);
        if (current == M4A1Stock.M4SS) {
            int destination = inventory.getFreeSlot();
            if (destination < 0) {
                return M4A1Stock.NO_SPACE;
            }
            var previous = installedStock(player, held);
            if (previous.isEmpty()) {
                return M4A1Stock.INVALID;
            }
            inventory.setItem(destination, previous);
        }
        inventory.setItem(inventory.getSelectedSlot(), updated);
        inventory.setChanged();
        return null;
    }

    static int reserve(Inventory inventory, AmmoType type) {
        return ReloadAmmo.reserve(slot -> {
            ItemStack item = inventory.getItem(slot);
            if (ammoType(item) == type) {
                return item.getCount();
            }
            var box = FabricIronAmmoBox.read(item);
            return box == null ? 0 : box.reserveFor(type);
        });
    }

    static int consume(Inventory inventory, AmmoType type, int limit) {
        return ReloadAmmo.take(limit, (slot, remaining) -> {
            ItemStack item = inventory.getItem(slot);
            if (ammoType(item) == type) {
                int taken = Math.min(item.getCount(), remaining);
                inventory.removeItem(slot, taken);
                return taken;
            }
            var box = FabricIronAmmoBox.read(item);
            int taken = box == null ? 0 : Math.min(box.reserveFor(type), remaining);
            if (taken > 0) {
                ItemStack updated = item.copy();
                FabricIronAmmoBox.write(updated, box.withdraw(taken));
                inventory.setItem(slot, updated);
            }
            return taken;
        });
    }

    static AmmoType ammoType(ItemStack item) {
        return item.is(Items.IRON_NUGGET) ? AmmoType.fromStorageTag(item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getIntOr(AMMO, 0)) : null;
    }

    private static String modeKey(GunType gunType) {
        return "taczport_" + gunType.name + "_fire_mode";
    }
}
