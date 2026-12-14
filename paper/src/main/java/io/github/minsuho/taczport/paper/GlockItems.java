package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.Pistol;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.UUID;

final class GlockItems {
    private static final int STATE_BYTES = 19;
    private static final NamespacedKey STATE = key("glock_state");
    private static final NamespacedKey AMMO = key("glock_ammo");

    ItemStack create(GlockState state) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(state.pistol().displayName + " (개발용 임시 모델)"));
        meta.setItemModel(NamespacedKey.fromString(state.pistol().modelId));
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
        Pistol pistol = Pistol.fromStorageTag(data.get());
        UUID id = new UUID(data.getLong(), data.getLong());
        int magazine = Byte.toUnsignedInt(data.get());
        byte chamber = data.get();
        if (pistol == null || magazine > pistol.capacity || (chamber != 0 && chamber != 1)) {
            return null;
        }
        return new GlockState(id, magazine, chamber == 1, pistol);
    }

    void write(ItemStack item, GlockState state) {
        ItemMeta meta = item.getItemMeta();
        UUID id = state.id();
        meta.getPersistentDataContainer().set(STATE, PersistentDataType.BYTE_ARRAY, ByteBuffer.allocate(STATE_BYTES)
                .put((byte) state.pistol().storageTag).putLong(id.getMostSignificantBits()).putLong(id.getLeastSignificantBits())
                .put((byte) state.magazine()).put((byte) (state.chambered() ? 1 : 0)).array());
        item.setItemMeta(meta);
    }

    ItemStack ammo(Pistol pistol, int amount) {
        ItemStack item = new ItemStack(Material.IRON_NUGGET, amount);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(pistol == Pistol.GLOCK_17 ? "Glock 17 예비탄 (개발용)"
                : pistol.displayName + " 예비탄 (" + pistol.ammoId + ")"));
        meta.getPersistentDataContainer().set(AMMO, PersistentDataType.BYTE, (byte) pistol.storageTag);
        item.setItemMeta(meta);
        return item;
    }

    int reserve(PlayerInventory inventory, Pistol pistol) {
        int total = 0;
        for (ItemStack item : inventory.getStorageContents()) {
            if (isAmmo(item, pistol)) {
                total += item.getAmount();
            }
        }
        return total;
    }

    int consume(ItemStack[] storage, Pistol pistol, int limit) {
        int used = 0;
        for (int slot = 0; slot < storage.length && used < limit; slot++) {
            ItemStack item = storage[slot];
            if (isAmmo(item, pistol)) {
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

    private boolean isAmmo(ItemStack item, Pistol pistol) {
        return item != null && item.getType() == Material.IRON_NUGGET
                && item.getPersistentDataContainer().has(AMMO, PersistentDataType.BYTE)
                && item.getPersistentDataContainer().getOrDefault(AMMO, PersistentDataType.BYTE, (byte) 0) == pistol.storageTag;
    }

    private static NamespacedKey key(String path) {
        return Objects.requireNonNull(NamespacedKey.fromString("taczport:" + path));
    }
}
