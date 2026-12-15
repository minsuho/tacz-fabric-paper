package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.gun.GunType;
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

    ItemStack ammo(GunType gunType, int amount) {
        ItemStack item = new ItemStack(Material.IRON_NUGGET, amount);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(gunType == GunType.GLOCK_17 ? "Glock 17 예비탄 (개발용)"
                : gunType.displayName + " 예비탄 (" + gunType.ammoId + ")"));
        meta.getPersistentDataContainer().set(AMMO, PersistentDataType.BYTE, (byte) gunType.storageTag);
        item.setItemMeta(meta);
        return item;
    }

    int reserve(PlayerInventory inventory, GunType gunType) {
        int total = 0;
        for (ItemStack item : inventory.getStorageContents()) {
            if (isAmmo(item, gunType)) {
                total += item.getAmount();
            }
        }
        return total;
    }

    int consume(ItemStack[] storage, GunType gunType, int limit) {
        int used = 0;
        for (int slot = 0; slot < storage.length && used < limit; slot++) {
            ItemStack item = storage[slot];
            if (isAmmo(item, gunType)) {
                int taken = Math.min(item.getAmount(), limit - used);
                used += taken;
                if (taken == item.getAmount()) {
                    storage[slot] = null;
                } else {
                    storage[slot] = item.asQuantity(item.getAmount() - taken);
                }
            }
        }
        return used;
    }

    private boolean isAmmo(ItemStack item, GunType gunType) {
        return item != null && item.getType() == Material.IRON_NUGGET
                && item.getPersistentDataContainer().has(AMMO, PersistentDataType.BYTE)
                && item.getPersistentDataContainer().getOrDefault(AMMO, PersistentDataType.BYTE, (byte) 0) == gunType.storageTag;
    }

    private static NamespacedKey key(String path) {
        return Objects.requireNonNull(NamespacedKey.fromString("taczport:" + path));
    }
}
