package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.ReloadAmmo;
import io.github.minsuho.taczport.gun.RefitSession;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Objects;
import java.util.UUID;

final class GlockItems {
    private static final int STATE_BYTES = 19;
    private static final NamespacedKey STATE = key("glock_state");
    private static final NamespacedKey AMMO = key("glock_ammo");
    private static final NamespacedKey FIRE_MODE = key("m4a1_fire_mode");
    private static final NamespacedKey OPTIC = key("m4a1_optic");
    private static final NamespacedKey STOCK = key("m4a1_stock");
    private static final NamespacedKey OPTIC_ITEM = key("m4a1_optic_item");
    private static final NamespacedKey ATTACHMENT = key("attachment");

    ItemStack create(GlockState state) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(state.gunType().displayName + " (개발용 임시 모델)"));
        meta.setItemModel(NamespacedKey.fromString(state.gunType().modelId));
        meta.setMaxStackSize(1);
        item.setItemMeta(meta);
        write(item, state);
        return item;
    }

    ItemStack createCrafted(GlockState state) {
        ItemStack item = create(state);
        if (state.gunType() == GunType.M4A1) {
            ItemMeta meta = item.getItemMeta();
            meta.getPersistentDataContainer().set(STOCK, PersistentDataType.STRING, GunType.M4A1_STOCK_ID);
            var model = meta.getCustomModelDataComponent();
            var strings = new ArrayList<>(model.getStrings());
            strings.add(GunType.M4A1_STOCK_ID);
            model.setStrings(strings);
            meta.setCustomModelDataComponent(model);
            item.setItemMeta(meta);
        }
        return item;
    }

    boolean marked(ItemStack item) {
        return item.getPersistentDataContainer().has(STATE);
    }

    GlockState read(ItemStack item) {
        if (item.getType() != Material.PAPER || item.getAmount() != 1
                || !item.getPersistentDataContainer().has(STATE, PersistentDataType.BYTE_ARRAY)) {
            return null;
        }
        byte[] raw = item.getPersistentDataContainer().get(STATE, PersistentDataType.BYTE_ARRAY);
        if (raw == null || raw.length != STATE_BYTES) {
            return null;
        }
        ByteBuffer data = ByteBuffer.wrap(raw);
        GunType gunType = GunType.fromStorageTag(data.get());
        UUID id = new UUID(data.getLong(), data.getLong());
        int magazine = Byte.toUnsignedInt(data.get());
        byte chamber = data.get();
        if (gunType == null || magazine > gunType.capacity || (chamber != 0 && chamber != 1)) {
            return null;
        }
        FireMode mode = FireMode.SEMI;
        if (gunType == GunType.M4A1 && item.getPersistentDataContainer().has(FIRE_MODE)) {
            if (!item.getPersistentDataContainer().has(FIRE_MODE, PersistentDataType.BYTE)) {
                return null;
            }
            mode = FireMode.fromCode(item.getPersistentDataContainer().getOrDefault(FIRE_MODE, PersistentDataType.BYTE, (byte) -1));
        }
        boolean optic = gunType == GunType.M4A1 && item.getPersistentDataContainer().has(OPTIC);
        if (mode == null || (optic && (!item.getPersistentDataContainer().has(OPTIC, PersistentDataType.STRING)
                || !GunType.M4A1_OPTIC_ID.equals(item.getPersistentDataContainer().get(OPTIC, PersistentDataType.STRING))))) {
            return null;
        }
        return new GlockState(id, magazine, chamber == 1, gunType, mode, optic);
    }

    void write(ItemStack item, GlockState state) {
        ItemMeta meta = item.getItemMeta();
        UUID id = state.id();
        meta.getPersistentDataContainer().set(STATE, PersistentDataType.BYTE_ARRAY, ByteBuffer.allocate(STATE_BYTES)
                .put((byte) state.gunType().storageTag).putLong(id.getMostSignificantBits()).putLong(id.getLeastSignificantBits())
                .put((byte) state.magazine()).put((byte) (state.chambered() ? 1 : 0)).array());
        if (state.gunType() == GunType.M4A1) {
            meta.getPersistentDataContainer().set(FIRE_MODE, PersistentDataType.BYTE, (byte) state.fireMode().ordinal());
            if (state.optic()) {
                meta.getPersistentDataContainer().set(OPTIC, PersistentDataType.STRING, GunType.M4A1_OPTIC_ID);
            } else {
                meta.getPersistentDataContainer().remove(OPTIC);
                meta.getPersistentDataContainer().remove(OPTIC_ITEM);
            }
            // Vanilla equipment tracking sends this render marker to the owner and observers.
            var model = meta.getCustomModelDataComponent();
            if (model.getStrings().contains(GunType.M4A1_OPTIC_ID) != state.optic()) {
                var strings = new ArrayList<>(model.getStrings());
                if (state.optic()) {
                    strings.add(GunType.M4A1_OPTIC_ID);
                } else {
                    strings.removeIf(GunType.M4A1_OPTIC_ID::equals);
                }
                model.setStrings(strings);
                meta.setCustomModelDataComponent(model);
            }
        }
        item.setItemMeta(meta);
    }

    ItemStack optic() {
        ItemStack item = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("EXP3 HCOG"));
        meta.setMaxStackSize(1);
        meta.getPersistentDataContainer().set(ATTACHMENT, PersistentDataType.STRING, GunType.M4A1_OPTIC_ID);
        item.setItemMeta(meta);
        return item;
    }

    private boolean isOptic(ItemStack item) {
        return item != null && item.getType() == Material.AMETHYST_SHARD && item.getAmount() == 1
                && item.getPersistentDataContainer().has(ATTACHMENT, PersistentDataType.STRING)
                && GunType.M4A1_OPTIC_ID.equals(item.getPersistentDataContainer().get(ATTACHMENT, PersistentDataType.STRING));
    }

    boolean hasSavedOptic(ItemStack rifle) {
        return rifle.getPersistentDataContainer().has(OPTIC_ITEM);
    }

    ItemStack installedOptic(ItemStack rifle) {
        if (!hasSavedOptic(rifle)) {
            return optic();
        }
        var data = rifle.getPersistentDataContainer();
        if (!data.has(OPTIC_ITEM, PersistentDataType.BYTE_ARRAY)) {
            return null;
        }
        byte[] raw = data.get(OPTIC_ITEM, PersistentDataType.BYTE_ARRAY);
        if (raw == null || raw.length > 65536) {
            return null;
        }
        try {
            ItemStack item = ItemStack.deserializeBytes(raw);
            return isOptic(item) ? item : null;
        } catch (IllegalArgumentException error) {
            return null;
        }
    }

    boolean installOptic(PlayerInventory inventory, GlockState gun, int sourceSlot) {
        ItemStack source = inventory.getItem(sourceSlot);
        ItemStack updated = withStoredOptic(inventory.getItemInMainHand(), gun, source);
        if (updated == null) {
            return false;
        }
        inventory.setItemInMainHand(updated);
        inventory.setItem(sourceSlot, null);
        return true;
    }

    ItemStack withStoredOptic(ItemStack held, GlockState gun, ItemStack source) {
        if (gun.optic() || !isOptic(source) || hasSavedOptic(held)) {
            return null;
        }
        byte[] payload = source.serializeAsBytes();
        if (payload.length > 65536) {
            return null;
        }
        ItemStack updated = held.clone();
        write(updated, gun.withOptic(true));
        ItemMeta meta = updated.getItemMeta();
        meta.getPersistentDataContainer().set(OPTIC_ITEM, PersistentDataType.BYTE_ARRAY, payload);
        updated.setItemMeta(meta);
        return updated;
    }

    String removeOptic(PlayerInventory inventory, GlockState gun) {
        int destination = inventory.firstEmpty();
        if (destination < 0) {
            return RefitSession.NO_SPACE;
        }
        ItemStack held = inventory.getItemInMainHand();
        ItemStack optic = installedOptic(held);
        if (optic == null) {
            return "저장된 EXP3를 읽을 수 없어 장착 상태를 유지했습니다.";
        }
        ItemStack updated = held.clone();
        write(updated, gun.withOptic(false));
        inventory.setItemInMainHand(updated);
        inventory.setItem(destination, optic);
        return null;
    }

    ItemStack ammo(GunType gunType, int amount) {
        ItemStack item = new ItemStack(Material.IRON_NUGGET, amount);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(gunType == GunType.GLOCK_17 ? "Glock 17 예비탄 (개발용)"
                : gunType.displayName + " 예비탄 (" + gunType.ammoId + ")"));
        meta.setMaxStackSize(gunType.ammoStackSize);
        meta.getPersistentDataContainer().set(AMMO, PersistentDataType.BYTE, (byte) gunType.storageTag);
        item.setItemMeta(meta);
        return item;
    }

    int reserve(PlayerInventory inventory, GunType gunType) {
        return ReloadAmmo.reserve(slot -> {
            ItemStack item = inventory.getItem(slot);
            if (isAmmo(item, gunType)) {
                return item.getAmount();
            }
            var box = PaperIronAmmoBox.read(item);
            return box == null ? 0 : box.reserveFor(gunType);
        });
    }

    int consume(ItemStack[] contents, GunType gunType, int limit) {
        return ReloadAmmo.take(limit, (slot, remaining) -> {
            ItemStack item = contents[slot];
            if (isAmmo(item, gunType)) {
                int taken = Math.min(item.getAmount(), remaining);
                contents[slot] = taken == item.getAmount() ? null : item.asQuantity(item.getAmount() - taken);
                return taken;
            }
            var box = PaperIronAmmoBox.read(item);
            int taken = box == null ? 0 : Math.min(box.reserveFor(gunType), remaining);
            if (taken > 0) {
                contents[slot] = PaperIronAmmoBox.write(item, box.withdraw(taken));
            }
            return taken;
        });
    }

    private boolean isAmmo(ItemStack item, GunType gunType) {
        return ammoType(item) == gunType;
    }

    GunType ammoType(ItemStack item) {
        if (item == null || item.getType() != Material.IRON_NUGGET) {
            return null;
        }
        var data = item.getPersistentDataContainer();
        return data.has(AMMO, PersistentDataType.BYTE)
                ? GunType.fromStorageTag(data.getOrDefault(AMMO, PersistentDataType.BYTE, (byte) 0)) : null;
    }

    private static NamespacedKey key(String path) {
        return Objects.requireNonNull(NamespacedKey.fromString("taczport:" + path));
    }
}
