package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.AmmoType;
import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.RifleStock;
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
    private static final int MAX_ATTACHMENT_BYTES = 65536;
    private static final NamespacedKey STATE = key("glock_state");
    private static final NamespacedKey AMMO = key("glock_ammo");
    private static final NamespacedKey PACK_GUN = key("pack_gun");
    private static final NamespacedKey PACK_RULES = key("pack_rules");
    private static final NamespacedKey PACK_AMMO = key("pack_ammo");
    private static final NamespacedKey PACK_SCOPE = key("pack_scope");
    private static final NamespacedKey PACK_SCOPE_ITEM = key("pack_scope_item");
    private static final NamespacedKey FIRE_MODE = key("m4a1_fire_mode");
    private static final NamespacedKey HK416D_FIRE_MODE = key("hk416d_fire_mode");
    private static final NamespacedKey B93R_FIRE_MODE = key("b93r_fire_mode");
    private static final NamespacedKey OPTIC = key("m4a1_optic");
    private static final NamespacedKey STOCK = key("m4a1_stock");
    private static final NamespacedKey HK416D_STOCK = key("hk416d_stock");
    private static final NamespacedKey HK416D_STOCK_ITEM = key("hk416d_stock_item");
    private static final NamespacedKey STOCK_ITEM = key("m4a1_stock_item");
    private static final NamespacedKey OPTIC_ITEM = key("m4a1_optic_item");
    private static final NamespacedKey ATTACHMENT = key("attachment");

    ItemStack create(GlockState state) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(state.gunType().displayName
                + (state.gunType().external() ? "" : " (개발용 임시 모델)")));
        meta.setItemModel(NamespacedKey.fromString(state.gunType().itemModelId()));
        if (state.gunType().usesModelMarker()) {
            var model = meta.getCustomModelDataComponent();
            model.setStrings(java.util.List.of(state.gunType().modelId));
            meta.setCustomModelDataComponent(model);
        }
        meta.setMaxStackSize(1);
        item.setItemMeta(meta);
        write(item, state);
        return item;
    }

    ItemStack createCrafted(GlockState state, String scope) {
        ItemStack item = create(state);
        if (state.gunType() == GunType.M4A1) {
            writeStock(item, state.gunType(), RifleStock.M4SS, null);
        } else if (state.gunType() == GunType.HK416D) {
            writeStock(item, state.gunType(), RifleStock.HK_SLIM_LINE, null);
        }
        if (scope != null) {
            writePackScope(item, scope, null);
        }
        return item;
    }

    boolean marked(ItemStack item) {
        return item.getPersistentDataContainer().has(STATE);
    }

    String packGunId(ItemStack item) {
        return item.getPersistentDataContainer().get(PACK_GUN, PersistentDataType.STRING);
    }

    GlockState read(ItemStack item) {
        return read(item, GunPackCatalog.empty());
    }

    GlockState read(ItemStack item, GunPackCatalog catalog) {
        if (item.getType() != Material.PAPER || item.getAmount() != 1
                || !item.getPersistentDataContainer().has(STATE, PersistentDataType.BYTE_ARRAY)) {
            return null;
        }
        byte[] raw = item.getPersistentDataContainer().get(STATE, PersistentDataType.BYTE_ARRAY);
        if (raw == null || raw.length != STATE_BYTES) {
            return null;
        }
        ByteBuffer data = ByteBuffer.wrap(raw);
        int tag = data.get();
        var saved = item.getPersistentDataContainer();
        GunType gunType = tag == 0 ? catalog.resolveGun(packGunId(item), saved.get(PACK_RULES, PersistentDataType.STRING))
                : saved.has(PACK_GUN) ? null : GunType.fromStorageTag(tag);
        UUID id = new UUID(data.getLong(), data.getLong());
        int magazine = Byte.toUnsignedInt(data.get());
        byte chamber = data.get();
        if (gunType == null || magazine > gunType.capacity || (chamber != 0 && chamber != 1)) {
            return null;
        }
        FireMode mode = FireMode.SEMI;
        NamespacedKey modeKey = modeKey(gunType);
        if (gunType.hasFireSelector() && item.getPersistentDataContainer().has(modeKey)) {
            if (!item.getPersistentDataContainer().has(modeKey, PersistentDataType.BYTE)) {
                return null;
            }
            mode = FireMode.fromCode(item.getPersistentDataContainer().getOrDefault(modeKey, PersistentDataType.BYTE, (byte) -1));
        }
        boolean optic = gunType == GunType.M4A1 && item.getPersistentDataContainer().has(OPTIC);
        if (!gunType.supportsMode(mode) || (optic && (!item.getPersistentDataContainer().has(OPTIC, PersistentDataType.STRING)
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
        if (state.gunType().external()) {
            meta.getPersistentDataContainer().set(PACK_GUN, PersistentDataType.STRING, state.gunType().packId);
            meta.getPersistentDataContainer().set(PACK_RULES, PersistentDataType.STRING, state.gunType().packRules);
        }
        if (state.gunType().hasFireSelector()) {
            NamespacedKey modeKey = modeKey(state.gunType());
            meta.getPersistentDataContainer().set(modeKey, PersistentDataType.BYTE, (byte) state.fireMode().ordinal());
        }
        if (state.gunType() == GunType.M4A1) {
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
        return scopeItem(GunType.M4A1_OPTIC_ID);
    }

    private static ItemStack scopeItem(String id) {
        ItemStack item = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(GunPackCatalog.CONTENDER_ID.equals(id) ? "Contender" : "EXP3 HCOG"));
        meta.setMaxStackSize(1);
        meta.getPersistentDataContainer().set(ATTACHMENT, PersistentDataType.STRING, id);
        item.setItemMeta(meta);
        return item;
    }

    private boolean isOptic(ItemStack item) {
        return isAttachment(item, Material.AMETHYST_SHARD, GunType.M4A1_OPTIC_ID);
    }

    private static boolean isAttachment(ItemStack item, Material material, String id) {
        return item != null && item.getType() == material && item.getAmount() == 1
                && item.getPersistentDataContainer().has(ATTACHMENT, PersistentDataType.STRING)
                && id.equals(item.getPersistentDataContainer().get(ATTACHMENT, PersistentDataType.STRING));
    }

    boolean hasSavedOptic(ItemStack rifle) {
        return rifle.getPersistentDataContainer().has(OPTIC_ITEM);
    }

    ItemStack installedOptic(ItemStack rifle) {
        if (!hasSavedOptic(rifle)) {
            return optic();
        }
        ItemStack item = readAttachment(rifle, OPTIC_ITEM);
        return isOptic(item) ? item : null;
    }

    private static ItemStack readAttachment(ItemStack rifle, NamespacedKey key) {
        var data = rifle.getPersistentDataContainer();
        if (!data.has(key, PersistentDataType.BYTE_ARRAY)) {
            return null;
        }
        byte[] raw = data.get(key, PersistentDataType.BYTE_ARRAY);
        if (raw == null || raw.length > MAX_ATTACHMENT_BYTES) {
            return null;
        }
        try {
            return ItemStack.deserializeBytes(raw);
        } catch (IllegalArgumentException error) {
            return null;
        }
    }

    String packScope(ItemStack gun) {
        var data = gun.getPersistentDataContainer();
        if (data.has(PACK_SCOPE, PersistentDataType.STRING)) {
            return data.get(PACK_SCOPE, PersistentDataType.STRING);
        }
        return data.has(PACK_SCOPE) || data.has(PACK_SCOPE_ITEM) ? "" : null;
    }

    ItemStack installedPackScope(ItemStack held, GunType gun, GunPackCatalog catalog) {
        String id = packScope(held);
        if (!catalog.knowsScope(id) || !catalog.hasScopeSlot(gun)) {
            return null;
        }
        if (!held.getPersistentDataContainer().has(PACK_SCOPE_ITEM)) {
            return catalog.factoryScope(gun, id) ? scopeItem(id) : null;
        }
        var stored = readAttachment(held, PACK_SCOPE_ITEM);
        return isAttachment(stored, Material.AMETHYST_SHARD, id) ? stored : null;
    }

    private static void writePackScope(ItemStack held, String id, byte[] saved) {
        var meta = held.getItemMeta();
        var data = meta.getPersistentDataContainer();
        var model = meta.getCustomModelDataComponent();
        var markers = new ArrayList<>(model.getStrings());
        markers.removeIf(GunPackCatalog::supportedScope);
        if (id == null) {
            data.remove(PACK_SCOPE);
        } else {
            data.set(PACK_SCOPE, PersistentDataType.STRING, id);
            markers.add(id);
        }
        if (saved == null) {
            data.remove(PACK_SCOPE_ITEM);
        } else {
            data.set(PACK_SCOPE_ITEM, PersistentDataType.BYTE_ARRAY, saved);
        }
        model.setStrings(markers);
        meta.setCustomModelDataComponent(model);
        held.setItemMeta(meta);
    }

    boolean installPackScope(PlayerInventory inventory, GunType gun, GunPackCatalog catalog, int slot) {
        var source = inventory.getItem(slot);
        if (source == null || source.getType() != Material.AMETHYST_SHARD || source.getAmount() != 1) {
            return false;
        }
        var data = source.getPersistentDataContainer();
        String id = data.has(ATTACHMENT, PersistentDataType.STRING) ? data.get(ATTACHMENT, PersistentDataType.STRING) : null;
        if (!catalog.allowsScope(gun, id)) {
            return false;
        }
        var held = inventory.getItemInMainHand();
        var previous = installedPackScope(held, gun, catalog);
        if (packScope(held) != null && previous == null) {
            return false;
        }
        byte[] saved = source.serializeAsBytes();
        if (saved.length > MAX_ATTACHMENT_BYTES) {
            return false;
        }
        var updated = held.clone();
        writePackScope(updated, id, saved);
        inventory.setItemInMainHand(updated);
        inventory.setItem(slot, previous);
        return true;
    }

    String removePackScope(PlayerInventory inventory, GunType gun, GunPackCatalog catalog) {
        var held = inventory.getItemInMainHand();
        var previous = installedPackScope(held, gun, catalog);
        if (previous == null) {
            return RefitSession.PACK_SCOPE_UNAVAILABLE;
        }
        int destination = inventory.firstEmpty();
        if (destination < 0) {
            return RefitSession.PACK_SCOPE_NO_SPACE;
        }
        var updated = held.clone();
        writePackScope(updated, null, null);
        inventory.setItemInMainHand(updated);
        inventory.setItem(destination, previous);
        return null;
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
        if (payload.length > MAX_ATTACHMENT_BYTES) {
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

    RifleStock stockState(ItemStack rifle, GunType gunType) {
        var data = rifle.getPersistentDataContainer();
        var key = stockKey(gunType);
        String id = data.has(key, PersistentDataType.STRING)
                ? data.get(key, PersistentDataType.STRING) : data.has(key) ? "" : null;
        return RifleStock.readState(gunType, id, data.has(stockItemKey(gunType)));
    }

    private static NamespacedKey stockKey(GunType gunType) {
        return gunType == GunType.HK416D ? HK416D_STOCK : STOCK;
    }

    private static NamespacedKey stockItemKey(GunType gunType) {
        return gunType == GunType.HK416D ? HK416D_STOCK_ITEM : STOCK_ITEM;
    }

    ItemStack stockItem(RifleStock stock) {
        var item = new ItemStack(Material.BRICK);
        var meta = item.getItemMeta();
        meta.displayName(Component.text(stock.itemName));
        meta.setMaxStackSize(1);
        meta.getPersistentDataContainer().set(ATTACHMENT, PersistentDataType.STRING, stock.id);
        item.setItemMeta(meta);
        return item;
    }

    ItemStack installedStock(ItemStack rifle, GunType gunType, RifleStock stock) {
        var key = stockItemKey(gunType);
        if (!rifle.getPersistentDataContainer().has(key)) {
            return stockItem(stock);
        }
        ItemStack saved = readAttachment(rifle, key);
        return isAttachment(saved, Material.BRICK, stock.id) ? saved : null;
    }

    private static void writeStock(ItemStack rifle, GunType gunType, RifleStock stock, byte[] source) {
        var meta = rifle.getItemMeta();
        var data = meta.getPersistentDataContainer();
        String id = gunType == GunType.HK416D && stock == RifleStock.EMPTY ? null : stock.id;
        if (id == null) {
            data.remove(stockKey(gunType));
        } else {
            data.set(stockKey(gunType), PersistentDataType.STRING, id);
        }
        var itemKey = stockItemKey(gunType);
        if (source == null) {
            data.remove(itemKey);
        } else {
            data.set(itemKey, PersistentDataType.BYTE_ARRAY, source);
        }
        writeStockMarker(meta, id);
        rifle.setItemMeta(meta);
    }

    private static void writeStockMarker(ItemMeta meta, String stockId) {
        var model = meta.getCustomModelDataComponent();
        var strings = new ArrayList<>(model.getStrings());
        strings.removeIf(id -> RifleStock.fromId(id) != null);
        if (stockId != null) {
            strings.add(stockId);
        }
        model.setStrings(strings);
        meta.setCustomModelDataComponent(model);
    }

    boolean installStock(PlayerInventory inventory, GunType gunType, RifleStock current, int slot) {
        ItemStack source = inventory.getItem(slot);
        RifleStock part = RifleStock.supportedPart(gunType);
        if (part == null || current == null || !isAttachment(source, Material.BRICK, part.id)) {
            return false;
        }
        ItemStack held = inventory.getItemInMainHand();
        ItemStack previous = current == part ? installedStock(held, gunType, part) : null;
        if (current == part && previous == null) {
            return false;
        }
        byte[] payload = source.serializeAsBytes();
        if (payload.length > MAX_ATTACHMENT_BYTES) {
            return false;
        }
        ItemStack updated = held.clone();
        writeStock(updated, gunType, part, payload);
        inventory.setItemInMainHand(updated);
        inventory.setItem(slot, previous);
        return true;
    }

    String changeStock(PlayerInventory inventory, GunType gunType, RifleStock current) {
        if (current == null) {
            return RifleStock.INVALID;
        }
        ItemStack held = inventory.getItemInMainHand();
        if (gunType == GunType.HK416D && current == RifleStock.EMPTY) {
            return "인벤토리에서 HK416D 기본 개머리판을 클릭하세요.";
        }
        ItemStack updated = held.clone();
        writeStock(updated, gunType, current == RifleStock.EMPTY ? RifleStock.OEM : RifleStock.EMPTY, null);
        if (current.itemName != null) {
            int destination = inventory.firstEmpty();
            if (destination < 0) {
                return RifleStock.NO_SPACE;
            }
            ItemStack previous = installedStock(held, gunType, current);
            if (previous == null) {
                return RifleStock.INVALID;
            }
            inventory.setItem(destination, previous);
        }
        inventory.setItemInMainHand(updated);
        return null;
    }

    ItemStack ammo(AmmoType type, int amount) {
        ItemStack item = new ItemStack(Material.IRON_NUGGET, amount);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(type.external() ? type.packId : switch (type.kind()) {
            case NINE_MM -> "Glock 17 예비탄 (개발용)";
            case FIFTY_AE -> "Desert Eagle 예비탄 (" + type.packId + ")";
            case NATO_556 -> "M4A1 예비탄 (" + type.packId + ")";
        }));
        meta.setMaxStackSize(type.stackSize);
        if (type.external()) {
            meta.getPersistentDataContainer().set(PACK_AMMO, PersistentDataType.STRING, type.packId);
        } else {
            meta.getPersistentDataContainer().set(AMMO, PersistentDataType.BYTE, (byte) type.storageTag);
        }
        item.setItemMeta(meta);
        return item;
    }

    int reserve(PlayerInventory inventory, AmmoType type) {
        return ReloadAmmo.reserve(slot -> {
            ItemStack item = inventory.getItem(slot);
            if (matchesAmmo(item, type)) {
                return item.getAmount();
            }
            var box = PaperIronAmmoBox.read(item);
            return box == null ? 0 : box.reserveFor(type);
        });
    }

    int consume(ItemStack[] contents, AmmoType type, int limit) {
        return ReloadAmmo.take(limit, (slot, remaining) -> {
            ItemStack item = contents[slot];
            if (matchesAmmo(item, type)) {
                int taken = Math.min(item.getAmount(), remaining);
                contents[slot] = taken == item.getAmount() ? null : item.asQuantity(item.getAmount() - taken);
                return taken;
            }
            var box = PaperIronAmmoBox.read(item);
            int taken = box == null ? 0 : Math.min(box.reserveFor(type), remaining);
            if (taken > 0) {
                contents[slot] = PaperIronAmmoBox.write(item, box.withdraw(taken));
            }
            return taken;
        });
    }

    private boolean matchesAmmo(ItemStack item, AmmoType type) {
        if (!type.external()) {
            return ammoType(item) == type;
        }
        if (item == null || item.getType() != Material.IRON_NUGGET || item.getMaxStackSize() != type.stackSize
                || item.getAmount() > type.stackSize) {
            return false;
        }
        var data = item.getPersistentDataContainer();
        return !data.has(AMMO) && type.packId.equals(data.get(PACK_AMMO, PersistentDataType.STRING));
    }

    AmmoType ammoType(ItemStack item) {
        if (item == null || item.getType() != Material.IRON_NUGGET) {
            return null;
        }
        var data = item.getPersistentDataContainer();
        return !data.has(PACK_AMMO) && data.has(AMMO, PersistentDataType.BYTE)
                ? AmmoType.fromStorageTag(data.getOrDefault(AMMO, PersistentDataType.BYTE, (byte) 0)) : null;
    }

    private static NamespacedKey key(String path) {
        return Objects.requireNonNull(NamespacedKey.fromString("taczport:" + path));
    }

    private static NamespacedKey modeKey(GunType gunType) {
        if (gunType == GunType.HK416D) {
            return HK416D_FIRE_MODE;
        }
        return gunType == GunType.B93R ? B93R_FIRE_MODE : FIRE_MODE;
    }
}
