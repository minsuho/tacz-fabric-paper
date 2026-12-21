package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.AmmoType;
import io.github.minsuho.taczport.gun.CreativeAmmoBox;
import io.github.minsuho.taczport.gun.LoadedAmmo;
import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.AmmoModifier;
import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.MinigunHeat;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.WorkbenchCrafting;
import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.RifleStock;
import io.github.minsuho.taczport.gun.Foregrip;
import io.github.minsuho.taczport.gun.LaserAttachment;
import io.github.minsuho.taczport.gun.ReloadAmmo;
import io.github.minsuho.taczport.gun.RefitPartSlot;
import io.github.minsuho.taczport.gun.RefitSession;
import io.github.minsuho.taczport.gun.MuzzleAttachment;
import io.github.minsuho.taczport.protocol.ScoutZoomRequest;
import io.github.minsuho.taczport.protocol.ScoutZoomRequest.Marker;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.IntFunction;

final class GlockItems {
    private static final int STATE_BYTES = 19;
    private static final int MAX_ATTACHMENT_BYTES = 65536;
    private static final NamespacedKey STATE = key("glock_state");
    private static final NamespacedKey AMMO = key("glock_ammo");
    private static final NamespacedKey PACK_GUN = key("pack_gun");
    private static final NamespacedKey PACK_RULES = key("pack_rules");
    private static final NamespacedKey PACK_AMMO = key("pack_ammo");
    private static final NamespacedKey VIRTUAL_ROUNDS = key("virtual_rounds");
    private static final NamespacedKey VIRTUAL_ORDER = key("virtual_round_order");
    private static final NamespacedKey PACK_GRIP = key("pack_grip");
    private static final NamespacedKey PACK_GRIP_ITEM = key("pack_grip_item");
    private static final NamespacedKey PACK_LASER = key("pack_laser");
    private static final NamespacedKey PACK_LASER_ITEM = key("pack_laser_item");
    private static final NamespacedKey PACK_MUZZLE = key("pack_muzzle");
    private static final NamespacedKey PACK_MUZZLE_ITEM = key("pack_muzzle_item");
    private static final NamespacedKey PACK_STOCK = key("pack_stock");
    private static final NamespacedKey PACK_STOCK_ITEM = key("pack_stock_item");
    private static final NamespacedKey PACK_SCOPE = key("pack_scope");
    private static final NamespacedKey PACK_SCOPE_ITEM = key("pack_scope_item");
    private static final NamespacedKey SCOUT_ZOOM = key(ScoutZoomRequest.ITEM_KEY);
    private static final NamespacedKey MAGAZINE_ITEM = key("extended_magazine_item");
    private static final NamespacedKey AMMO_MODIFIER_ID = key("ammo_modifier");
    private static final NamespacedKey AMMO_MODIFIER_ITEM = key("ammo_modifier_item");
    private static final NamespacedKey MAGAZINE_ID = key("extended_magazine_id");
    private static final NamespacedKey MAGAZINE_CAPACITY = key("extended_magazine_capacity");
    private static final NamespacedKey FIRE_MODE = key("m4a1_fire_mode");
    private static final NamespacedKey HK416D_FIRE_MODE = key("hk416d_fire_mode");
    private static final NamespacedKey B93R_FIRE_MODE = key("b93r_fire_mode");
    private static final NamespacedKey PACK_FIRE_MODE = key("pack_fire_mode");
    private static final NamespacedKey MINIGUN_HEAT = key(MinigunHeat.ITEM_KEY);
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

    ItemStack createCrafted(GlockState state, WorkbenchCrafting.Recipe recipe) {
        ItemStack item = create(state);
        if (state.gunType() == GunType.M4A1) {
            writeStock(item, state.gunType(), RifleStock.M4SS, null);
        } else if (state.gunType() == GunType.HK416D) {
            writeStock(item, state.gunType(), RifleStock.HK_SLIM_LINE, null);
        }
        if (recipe.defaultScope() != null) {
            writePackScope(item, recipe.defaultScope(), null, null);
        }
        if (GunType.MK18_STOCK_ID.equals(recipe.defaultStock())) {
            writeStock(item, state.gunType(), RifleStock.MILITECH_B5, null);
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
        if (gunType == null || (chamber != 0 && (chamber != 1 || gunType.openBolt()))) {
            return null;
        }
        ExtendedMagazine extension = null;
        if (saved.has(MAGAZINE_ID) || saved.has(MAGAZINE_ITEM) || saved.has(MAGAZINE_CAPACITY)) {
            if (!saved.has(MAGAZINE_ID, PersistentDataType.STRING)) {
                return null;
            }
            var part = ExtendedMagazine.Part.fromId(saved.get(MAGAZINE_ID, PersistentDataType.STRING));
            if (saved.has(AMMO_MODIFIER_ID) || saved.has(AMMO_MODIFIER_ITEM)) {
                return null;
            }
            extension = catalog.extendedMagazine(gunType, part);
            if (extension == null
                    || !saved.has(MAGAZINE_CAPACITY, PersistentDataType.INTEGER)
                    || saved.getOrDefault(MAGAZINE_CAPACITY, PersistentDataType.INTEGER, 0) != extension.capacity()
                    || !saved.has(MAGAZINE_ITEM, PersistentDataType.BYTE_ARRAY)) {
                return null;
            }
        }
        if (magazine > (extension == null ? gunType.capacity : extension.capacity())) {
            return null;
        }
        FireMode mode = gunType.hasFireSelector() ? FireMode.SEMI : gunType.defaultMode();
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
        MinigunHeat heat = null;
        if (GunType.inventoryFed(gunType.packId)) {
            heat = saved.has(MINIGUN_HEAT, PersistentDataType.INTEGER)
                    ? MinigunHeat.decode(saved.getOrDefault(MINIGUN_HEAT, PersistentDataType.INTEGER, Integer.MIN_VALUE)) : null;
            if (heat == null) {
                return null;
            }
        }
        return new GlockState(id, magazine, chamber == 1, gunType, mode, optic, extension, heat);
    }

    void write(ItemStack item, GlockState state) {
        write(item, state, null);
    }

    void write(ItemStack item, GlockState state, byte[] virtualRounds) {
        ItemMeta meta = item.getItemMeta();
        var data = meta.getPersistentDataContainer();
        if (virtualRounds != null) {
            data.remove(VIRTUAL_ROUNDS);
            if (virtualRounds.length == 0) {
                data.remove(VIRTUAL_ORDER);
            } else {
                data.set(VIRTUAL_ORDER, PersistentDataType.BYTE_ARRAY, virtualRounds);
            }
        }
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
        if (state.heat() != null) {
            meta.getPersistentDataContainer().set(MINIGUN_HEAT, PersistentDataType.INTEGER, state.heat().encode());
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
        if (ExtendedMagazine.usesCapacityMarker(state.gunType().packId)) {
            var model = meta.getCustomModelDataComponent();
            String marker = ExtendedMagazine.CAPACITY_MARKER + state.capacity();
            if (!model.getStrings().contains(marker)) {
                var strings = new ArrayList<>(model.getStrings());
                strings.removeIf(value -> value.startsWith(ExtendedMagazine.CAPACITY_MARKER));
                strings.add(marker);
                model.setStrings(strings);
                meta.setCustomModelDataComponent(model);
            }
        }
        item.setItemMeta(meta);
    }

    ItemStack optic() {
        return scopeItem(GunType.M4A1_OPTIC_ID);
    }

    static ItemStack scopeItem(String id) {
        ItemStack item = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(switch (id) {
            case GunPackCatalog.CONTENDER_ID -> "Contender";
            case GunPackCatalog.KAR98_SCOPE_ID -> WorkbenchCrafting.KAR98_SCOPE.resultName;
            case GunPackCatalog.SIGHT_552_ID -> WorkbenchCrafting.SIGHT_552.resultName;
            case GunPackCatalog.SIGHT_T1_ID -> WorkbenchCrafting.SIGHT_T1.resultName;
            case GunPackCatalog.SIGHT_T2_ID -> WorkbenchCrafting.SIGHT_T2.resultName;
            case GunPackCatalog.SIGHT_1P87_ID -> WorkbenchCrafting.SIGHT_1P87.resultName;
            case GunPackCatalog.SIGHT_COYOTE_ID -> WorkbenchCrafting.SIGHT_COYOTE.resultName;
            case GunPackCatalog.SIGHT_OKP7_ID -> WorkbenchCrafting.SIGHT_OKP7.resultName;
            case GunPackCatalog.SIGHT_SRS_02_ID -> WorkbenchCrafting.SIGHT_SRS_02.resultName;
            case GunPackCatalog.SIGHT_APM4S_ID -> WorkbenchCrafting.SIGHT_APM4S.resultName;
            case GunPackCatalog.SIGHT_UH1_ID -> WorkbenchCrafting.SIGHT_UH1.resultName;
            case GunPackCatalog.ACOG_TA31_ID -> WorkbenchCrafting.ACOG_TA31.resultName;
            case GunPackCatalog.ELCAN_ID -> WorkbenchCrafting.ELCAN.resultName;
            case GunPackCatalog.HAMR_ID -> WorkbenchCrafting.HAMR.resultName;
            case GunPackCatalog.LPVO_ID -> WorkbenchCrafting.LPVO.resultName;
            case GunPackCatalog.VUDU_ID -> WorkbenchCrafting.VUDU.resultName;
            case GunPackCatalog.AMG_10_ID -> WorkbenchCrafting.AMG_10.resultName;
            case GunPackCatalog.XM157_ID -> WorkbenchCrafting.XM157.resultName;
            case GunPackCatalog.REAP_IR_ID -> WorkbenchCrafting.REAP_IR.resultName;
            case GunPackCatalog.C79_ID -> WorkbenchCrafting.C79.resultName;
            case GunPackCatalog.QMK152_ID -> WorkbenchCrafting.QMK152.resultName;
            case GunPackCatalog.MK4ERT_ID -> WorkbenchCrafting.MK4ERT.resultName;
            case GunPackCatalog.MK5HD_ID -> WorkbenchCrafting.MK5HD.resultName;
            case GunPackCatalog.XL50_ID -> WorkbenchCrafting.XL50.resultName;
            case GunPackCatalog.SCOUT_ID -> WorkbenchCrafting.SCOUT.resultName;
            case GunPackCatalog.RETRO_2X_ID -> WorkbenchCrafting.RETRO_2X.resultName;
            case GunPackCatalog.M1866_SCOPE_ID -> WorkbenchCrafting.M1866_SCOPE.resultName;
            case GunPackCatalog.SPRINGFIELD_SCOPE_ID -> WorkbenchCrafting.SPRINGFIELD_SCOPE.resultName;
            case GunPackCatalog.SIGHT_RMR_ID -> WorkbenchCrafting.SIGHT_RMR.resultName;
            case GunPackCatalog.SIGHT_SRO_ID -> WorkbenchCrafting.SIGHT_SRO.resultName;
            case GunPackCatalog.SIGHT_ACRO_PISTOL_ID -> WorkbenchCrafting.SIGHT_ACRO_PISTOL.resultName;
            case GunPackCatalog.SIGHT_DELTAPOINT_PISTOL_ID -> WorkbenchCrafting.SIGHT_DELTAPOINT_PISTOL.resultName;
            case GunPackCatalog.SIGHT_FASTFIRE_PISTOL_ID -> WorkbenchCrafting.SIGHT_FASTFIRE_PISTOL.resultName;
            case GunPackCatalog.SIGHT_PK06_PISTOL_ID -> WorkbenchCrafting.SIGHT_PK06_PISTOL.resultName;
            case GunPackCatalog.SIGHT_INFITAC_FMP13_ID -> WorkbenchCrafting.SIGHT_INFITAC_FMP13.resultName;
            default -> "EXP3 HCOG";
        }));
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

    ItemStack magazineItem(ExtendedMagazine.Part part) {
        var item = new ItemStack(Material.NETHER_BRICK);
        var meta = item.getItemMeta();
        meta.displayName(Component.text(part.displayName));
        meta.setMaxStackSize(1);
        meta.getPersistentDataContainer().set(ATTACHMENT, PersistentDataType.STRING, part.id);
        item.setItemMeta(meta);
        return item;
    }

    ExtendedMagazine.Part magazinePart(ItemStack item) {
        if (item == null || item.getType() != Material.NETHER_BRICK || item.getAmount() != 1) {
            return null;
        }
        var data = item.getPersistentDataContainer();
        return data.has(ATTACHMENT, PersistentDataType.STRING)
                ? ExtendedMagazine.Part.fromId(data.get(ATTACHMENT, PersistentDataType.STRING)) : null;
    }

    ItemStack installedMagazine(ItemStack held, ExtendedMagazine installed) {
        if (installed == null) {
            return null;
        }
        var part = readAttachment(held, MAGAZINE_ITEM);
        return magazinePart(part) == installed.part() ? part : null;
    }

    private static void writeMagazine(ItemStack held, ExtendedMagazine extension, byte[] payload) {
        var meta = held.getItemMeta();
        var data = meta.getPersistentDataContainer();
        if (extension == null) {
            data.remove(MAGAZINE_ID);
            data.remove(MAGAZINE_CAPACITY);
            data.remove(MAGAZINE_ITEM);
        } else {
            data.set(MAGAZINE_ID, PersistentDataType.STRING, extension.part().id);
            data.set(MAGAZINE_CAPACITY, PersistentDataType.INTEGER, extension.capacity());
            data.set(MAGAZINE_ITEM, PersistentDataType.BYTE_ARRAY, payload);
        }
        held.setItemMeta(meta);
    }

    ItemStack ammoModifierItem(AmmoModifier modifier) {
        return physicalPartItem(modifier.id, modifier.itemName);
    }

    AmmoModifier ammoModifierPart(ItemStack item) {
        if (item == null || item.getType() != Material.NETHER_BRICK || item.getAmount() != 1) {
            return null;
        }
        var data = item.getPersistentDataContainer();
        return data.has(ATTACHMENT, PersistentDataType.STRING)
                ? AmmoModifier.fromId(data.get(ATTACHMENT, PersistentDataType.STRING)) : null;
    }

    String ammoModifierId(ItemStack rifle) {
        var data = rifle.getPersistentDataContainer();
        return data.has(AMMO_MODIFIER_ID, PersistentDataType.STRING)
                ? data.get(AMMO_MODIFIER_ID, PersistentDataType.STRING)
                : data.has(AMMO_MODIFIER_ID) || data.has(AMMO_MODIFIER_ITEM) ? "" : null;
    }

    ItemStack installedAmmoModifier(ItemStack held, String id) {
        if (AmmoModifier.fromId(id) == null) {
            return null;
        }
        var saved = readAttachment(held, AMMO_MODIFIER_ITEM);
        return isAttachment(saved, Material.NETHER_BRICK, id) ? saved : null;
    }

    private static void writeAmmoModifier(ItemStack held, AmmoModifier modifier, byte[] payload) {
        var meta = held.getItemMeta();
        var data = meta.getPersistentDataContainer();
        if (modifier == null) {
            data.remove(AMMO_MODIFIER_ID);
            data.remove(AMMO_MODIFIER_ITEM);
        } else {
            data.set(AMMO_MODIFIER_ID, PersistentDataType.STRING, modifier.id);
            data.set(AMMO_MODIFIER_ITEM, PersistentDataType.BYTE_ARRAY, payload);
        }
        held.setItemMeta(meta);
    }

    String exchangeMagazine(Player player, GlockState gun, ExtendedMagazine offered,
                            AmmoModifier modifier, int slot) {
        var inventory = player.getInventory();
        var held = inventory.getItemInMainHand();
        String current = ammoModifierId(held);
        var previous = current == null ? installedMagazine(held, gun.extendedMagazine())
                : installedAmmoModifier(held, current);
        if ((gun.extendedMagazine() != null || current != null) && previous == null) {
            return RefitSession.MAGAZINE_INVALID;
        }
        boolean detach = slot < 0;
        int destination = detach ? inventory.firstEmpty() : slot;
        if (destination < 0) {
            return RefitSession.MAGAZINE_NO_SPACE;
        }
        byte[] incoming = detach ? null : inventory.getItem(slot).serializeAsBytes();
        if (incoming != null && incoming.length > MAX_ATTACHMENT_BYTES) {
            return RefitSession.MAGAZINE_INVALID;
        }
        var updated = held.clone();
        write(updated, gun.exchangeMagazine(offered), LoadedAmmo.keepChamber(virtualRounds(held, gun), gun));
        writeMagazine(updated, offered, incoming);
        writeAmmoModifier(updated, modifier, incoming);
        var before = inventory.getStorageContents();
        var storage = before.clone();
        storage[inventory.getHeldItemSlot()] = updated;
        storage[destination] = previous;
        if (gun.magazine() > 0 && !returnRounds(player, gun, before, storage)) {
            return RefitSession.MAGAZINE_OVERFLOW_FAILED;
        }
        inventory.setStorageContents(storage);
        return null;
    }

    boolean returnReloadAmmo(Player player, GlockState gun) {
        var inventory = player.getInventory();
        var before = inventory.getStorageContents();
        var storage = before.clone();
        int slot = inventory.getHeldItemSlot();
        storage[slot] = before[slot].clone();
        write(storage[slot], gun.emptyMagazine(), LoadedAmmo.keepChamber(virtualRounds(before[slot], gun), gun));
        if (!returnRounds(player, gun, before, storage)) {
            return false;
        }
        inventory.setStorageContents(storage);
        return true;
    }

    private boolean returnRounds(Player player, GlockState gun, ItemStack[] before, ItemStack[] storage) {
        int refundable = LoadedAmmo.refundable(virtualRounds(before[player.getInventory().getHeldItemSlot()], gun), gun);
        if (refundable == 0) {
            return true;
        }
        var ammo = ammo(gun.gunType().ammoType, 1);
        int[] slots = new int[storage.length];
        for (int i = 0; i < slots.length; i++) {
            var item = storage[i];
            slots[i] = item == null || item.isEmpty() ? 0 : item.isSimilar(ammo) ? item.getAmount() : -1;
        }
        var returned = ExtendedMagazine.returnRounds(refundable, ammo.getMaxStackSize(), slots);
        for (int i = 0; i < slots.length; i++) {
            if (returned.put()[i] > 0) {
                storage[i] = ammo.asQuantity(slots[i] + returned.put()[i]);
            }
        }
        if (returned.overflow() > 0) {
            var drops = new ArrayList<Item>();
            for (int remaining = returned.overflow(); remaining > 0;) {
                int count = Math.min(remaining, ammo.getMaxStackSize());
                var drop = player.getWorld().dropItem(player.getLocation(), ammo.asQuantity(count),
                        entity -> entity.setPickupDelay(20));
                drops.add(drop);
                if (!drop.isValid()) {
                    drops.forEach(Item::remove);
                    return false;
                }
                remaining -= count;
            }
            if (drops.stream().anyMatch(drop -> !drop.isValid())
                    || !java.util.Arrays.equals(before, player.getInventory().getStorageContents())) {
                drops.forEach(Item::remove);
                return false;
            }
        }
        return true;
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
        if (!catalog.knowsScope(id) || !catalog.hasScopeSlot(gun)
                || ((GunPackCatalog.builtInPistolSightHost(gun) || gun == GunType.DEAGLE) && !catalog.allowsScope(gun, id))
                || (gun == GunType.M4A1 && (!catalog.allowsScope(gun, id)
                        || held.getPersistentDataContainer().has(OPTIC) || hasSavedOptic(held)))) {
            return null;
        }
        if (!held.getPersistentDataContainer().has(PACK_SCOPE_ITEM)) {
            return catalog.factoryScope(gun, id) ? scopeItem(id) : null;
        }
        var stored = readAttachment(held, PACK_SCOPE_ITEM);
        return isAttachment(stored, Material.AMETHYST_SHARD, id) ? stored : null;
    }

    private static void writePackScope(ItemStack held, String id, byte[] saved, Marker zoom) {
        var meta = held.getItemMeta();
        var data = meta.getPersistentDataContainer();
        var model = meta.getCustomModelDataComponent();
        var markers = new ArrayList<>(model.getStrings());
        markers.removeIf(GunPackCatalog::supportedScope);
        Marker.replace(markers, zoom);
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

    private static int scopeSelection(String id, ItemStack scope) {
        return ScoutZoomRequest.savedSelection(id, scope.getPersistentDataContainer()
                .getOrDefault(SCOUT_ZOOM, PersistentDataType.INTEGER, 0));
    }

    private ItemStack attachedScout(ItemStack held, GunType gun, GunPackCatalog catalog) {
        return ScoutZoomRequest.viewCount(packScope(held)) > 0 && catalog.allowsScope(gun, packScope(held))
                ? installedPackScope(held, gun, catalog) : null;
    }

    void prepareScoutZoom(PlayerInventory inventory, ItemStack held, GunType gun, GunPackCatalog catalog) {
        var part = attachedScout(held, gun, catalog);
        if (part == null) {
            return;
        }
        var model = held.getItemMeta().getCustomModelDataComponent();
        var previous = Marker.read(model.getStrings());
        String id = packScope(held);
        int selection = scopeSelection(id, part);
        if (previous != null && previous.selection() == selection) {
            return;
        }
        var updated = held.clone();
        writePackScope(updated, id,
                held.getPersistentDataContainer().get(PACK_SCOPE_ITEM, PersistentDataType.BYTE_ARRAY),
                Marker.create(selection));
        inventory.setItemInMainHand(updated);
    }

    void selectScoutZoom(PlayerInventory inventory, GunType gun, GunPackCatalog catalog, ScoutZoomRequest request) {
        var held = inventory.getItemInMainHand();
        String id = packScope(held);
        var part = attachedScout(held, gun, catalog);
        if (part == null || !request.changes(Marker.read(held.getItemMeta().getCustomModelDataComponent().getStrings()),
                scopeSelection(id, part), id)) {
            return;
        }
        var meta = part.getItemMeta();
        meta.getPersistentDataContainer().set(SCOUT_ZOOM, PersistentDataType.INTEGER, request.selection());
        part.setItemMeta(meta);
        byte[] saved = part.serializeAsBytes();
        if (saved.length <= MAX_ATTACHMENT_BYTES) {
            var updated = held.clone();
            writePackScope(updated, id, saved, Marker.create(request.selection()));
            inventory.setItemInMainHand(updated);
        }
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
        if (gun == GunType.M4A1 && (held.getPersistentDataContainer().has(OPTIC)
                || hasSavedOptic(held) || packScope(held) != null)) {
            return false;
        }
        var previous = installedPackScope(held, gun, catalog);
        if (packScope(held) != null && previous == null) {
            return false;
        }
        byte[] saved = source.serializeAsBytes();
        if (saved.length > MAX_ATTACHMENT_BYTES) {
            return false;
        }
        var updated = held.clone();
        writePackScope(updated, id, saved, ScoutZoomRequest.viewCount(id) > 0 ? Marker.create(scopeSelection(id, source)) : null);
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
        writePackScope(updated, null, null, null);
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
        if (gun.optic() || !isOptic(source) || hasSavedOptic(held) || packScope(held) != null) {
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
        if (gunType.external()) {
            return PACK_STOCK;
        }
        return gunType == GunType.HK416D ? HK416D_STOCK : STOCK;
    }

    private static NamespacedKey stockItemKey(GunType gunType) {
        if (gunType.external()) {
            return PACK_STOCK_ITEM;
        }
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
            return stock == RifleStock.factoryPart(gunType) ? stockItem(stock) : null;
        }
        ItemStack saved = readAttachment(rifle, key);
        return isAttachment(saved, Material.BRICK, stock.id) ? saved : null;
    }

    private static void writeStock(ItemStack rifle, GunType gunType, RifleStock stock, byte[] source) {
        var meta = rifle.getItemMeta();
        var data = meta.getPersistentDataContainer();
        String id = gunType != GunType.M4A1 && stock.itemName == null ? null : stock.id;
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
        writePartMarker(meta, id, value -> RifleStock.fromId(value) != null);
        rifle.setItemMeta(meta);
    }

    private static void writePartMarker(ItemMeta meta, String partId, java.util.function.Predicate<String> sameSlot) {
        var model = meta.getCustomModelDataComponent();
        var strings = new ArrayList<>(model.getStrings());
        strings.removeIf(sameSlot);
        if (partId != null) {
            strings.add(partId);
        }
        model.setStrings(strings);
        meta.setCustomModelDataComponent(model);
    }

    boolean installStock(PlayerInventory inventory, GunType gunType, RifleStock current, GunPackCatalog catalog, int slot) {
        ItemStack source = inventory.getItem(slot);
        var data = source == null ? null : source.getPersistentDataContainer();
        var part = RifleStock.fromId(data == null ? null : data.get(ATTACHMENT, PersistentDataType.STRING));
        if (current == null || !catalog.allowsStock(gunType, part) || !isAttachment(source, Material.BRICK, part.id)) {
            return false;
        }
        ItemStack held = inventory.getItemInMainHand();
        ItemStack previous = current.physical() ? installedStock(held, gunType, current) : null;
        if (current.physical() && previous == null) {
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
        if (gunType != GunType.M4A1 && current.itemName == null) {
            return RefitSession.stockHint();
        }
        ItemStack updated = held.clone();
        RifleStock next = RifleStock.afterRemoval(gunType, current);
        writeStock(updated, gunType, next, null);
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

    ItemStack gripItem(Foregrip grip) {
        return physicalPartItem(grip.id, grip.itemName);
    }

    ItemStack muzzleItem(MuzzleAttachment muzzle) {
        return physicalPartItem(muzzle.id, muzzle.itemName);
    }

    ItemStack laserItem(LaserAttachment laser) {
        return physicalPartItem(laser.id, laser.itemName);
    }

    private ItemStack physicalPartItem(String id, String name) {
        var item = new ItemStack(Material.NETHER_BRICK);
        var meta = item.getItemMeta();
        meta.displayName(Component.text(name));
        meta.setMaxStackSize(1);
        meta.getPersistentDataContainer().set(ATTACHMENT, PersistentDataType.STRING, id);
        item.setItemMeta(meta);
        return item;
    }

    private static NamespacedKey partKey(RefitPartSlot partSlot) {
        return switch (partSlot) {
            case GRIP -> PACK_GRIP;
            case MUZZLE -> PACK_MUZZLE;
            case LASER -> PACK_LASER;
        };
    }

    private static NamespacedKey partItemKey(RefitPartSlot partSlot) {
        return switch (partSlot) {
            case GRIP -> PACK_GRIP_ITEM;
            case MUZZLE -> PACK_MUZZLE_ITEM;
            case LASER -> PACK_LASER_ITEM;
        };
    }

    String packPart(ItemStack rifle, RefitPartSlot partSlot) {
        var data = rifle.getPersistentDataContainer();
        var key = partKey(partSlot);
        return data.has(key, PersistentDataType.STRING) ? data.get(key, PersistentDataType.STRING)
                : data.has(key) || data.has(partItemKey(partSlot)) ? "" : null;
    }

    ItemStack installedPart(ItemStack rifle, RefitPartSlot partSlot, String id) {
        if (RefitPartSlot.fromId(id) != partSlot) {
            return null;
        }
        ItemStack saved = readAttachment(rifle, partItemKey(partSlot));
        return isAttachment(saved, Material.NETHER_BRICK, id) ? saved : null;
    }

    private static void writePart(ItemStack rifle, RefitPartSlot partSlot, String id, byte[] source) {
        var key = partKey(partSlot);
        var itemKey = partItemKey(partSlot);
        var meta = rifle.getItemMeta();
        var data = meta.getPersistentDataContainer();
        if (id == null) {
            data.remove(key);
            data.remove(itemKey);
        } else {
            data.set(key, PersistentDataType.STRING, id);
            data.set(itemKey, PersistentDataType.BYTE_ARRAY, source);
        }
        writePartMarker(meta, id, value -> RefitPartSlot.fromId(value) == partSlot);
        rifle.setItemMeta(meta);
    }

    boolean installPhysicalPart(PlayerInventory inventory, GunType gun, GunPackCatalog catalog, int slot, boolean laserLayout) {
        ItemStack source = inventory.getItem(slot);
        var data = source == null ? null : source.getPersistentDataContainer();
        String id = data == null ? null : data.get(ATTACHMENT, PersistentDataType.STRING);
        var partSlot = RefitPartSlot.fromId(id);
        if (partSlot == null || (partSlot == RefitPartSlot.LASER && !laserLayout) || !partSlot.allows(catalog, gun, id) || !isAttachment(source, Material.NETHER_BRICK, id)) {
            return false;
        }
        ItemStack held = inventory.getItemInMainHand();
        String current = packPart(held, partSlot);
        ItemStack previous = installedPart(held, partSlot, current);
        if (current != null && previous == null) {
            return false;
        }
        byte[] payload = source.serializeAsBytes();
        if (payload.length > MAX_ATTACHMENT_BYTES) {
            return false;
        }
        ItemStack updated = held.clone();
        writePart(updated, partSlot, id, payload);
        inventory.setItemInMainHand(updated);
        inventory.setItem(slot, previous);
        return true;
    }

    String removePhysicalPart(PlayerInventory inventory, RefitPartSlot partSlot, String current) {
        if (current == null) {
            return partSlot.hint;
        }
        ItemStack held = inventory.getItemInMainHand();
        ItemStack previous = installedPart(held, partSlot, current);
        if (previous == null) {
            return partSlot.invalid;
        }
        int slot = inventory.firstEmpty();
        if (slot < 0) {
            return partSlot.noSpace;
        }
        ItemStack updated = held.clone();
        writePart(updated, partSlot, null, null);
        inventory.setItemInMainHand(updated);
        inventory.setItem(slot, previous);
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

    boolean warmMinigun(ItemStack stack) {
        if (stack == null || stack.getType() != Material.PAPER) {
            return false;
        }
        var data = stack.getPersistentDataContainer();
        return data.has(MINIGUN_HEAT, PersistentDataType.INTEGER)
                && data.getOrDefault(MINIGUN_HEAT, PersistentDataType.INTEGER, 0) != 0
                && GunType.inventoryFed(data.get(PACK_GUN, PersistentDataType.STRING));
    }

    void writeHeat(ItemStack stack, MinigunHeat heat) {
        stack.editPersistentDataContainer(data -> data.set(MINIGUN_HEAT, PersistentDataType.INTEGER, heat.encode()));
    }

    int reserve(PlayerInventory inventory, AmmoType type) {
        return ReloadAmmo.reserve(slot -> availableAmmo(inventory.getItem(slot), type));
    }

    boolean hasAmmo(PlayerInventory inventory, AmmoType type) {
        return ReloadAmmo.hasAmmo(slot -> availableAmmo(inventory.getItem(slot), type));
    }

    private int availableAmmo(ItemStack item, AmmoType type) {
        if (matchesAmmo(item, type)) {
            return item.getAmount();
        }
        if (CreativeAmmoBox.supplies(PaperCreativeAmmoBox.read(item), type)) {
            return ReloadAmmo.UNLIMITED;
        }
        var box = PaperIronAmmoBox.read(item, type);
        return box == null ? 0 : box.reserveFor(type);
    }

    ReloadAmmo.Feed feed(ItemStack[] contents, AmmoType type, int limit) {
        return feedSlots(slot -> contents[slot], (slot, stack) -> contents[slot] = stack, type, limit);
    }

    boolean consumeRound(PlayerInventory inventory, AmmoType type) {
        return feedSlots(inventory::getItem, inventory::setItem, type, 1).rounds() == 1;
    }

    private ReloadAmmo.Feed feedSlots(IntFunction<ItemStack> read, BiConsumer<Integer, ItemStack> write, AmmoType type, int limit) {
        return ReloadAmmo.feed(limit, (slot, remaining) -> {
            ItemStack item = read.apply(slot);
            if (matchesAmmo(item, type)) {
                int taken = Math.min(item.getAmount(), remaining);
                write.accept(slot, taken == item.getAmount() ? null : item.asQuantity(item.getAmount() - taken));
                return taken;
            }
            if (CreativeAmmoBox.supplies(PaperCreativeAmmoBox.read(item), type)) {
                return ReloadAmmo.UNLIMITED;
            }
            var box = PaperIronAmmoBox.read(item, type);
            int taken = box == null ? 0 : Math.min(box.reserveFor(type), remaining);
            if (taken > 0) {
                write.accept(slot, PaperIronAmmoBox.write(item, box.withdraw(taken)));
            }
            return taken;
        });
    }

    boolean matchesAmmo(ItemStack item, AmmoType type) {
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

    byte[] virtualRounds(ItemStack gun, GlockState state) {
        var data = gun.getPersistentDataContainer();
        return data.has(VIRTUAL_ORDER, PersistentDataType.BYTE_ARRAY) ? data.get(VIRTUAL_ORDER, PersistentDataType.BYTE_ARRAY)
                : LoadedAmmo.legacy(data.getOrDefault(VIRTUAL_ROUNDS, PersistentDataType.INTEGER, 0), state.total());
    }

    String packAmmoId(ItemStack item) {
        var data = item.getPersistentDataContainer();
        return data.has(PACK_AMMO, PersistentDataType.STRING) ? data.get(PACK_AMMO, PersistentDataType.STRING) : null;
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
        if (gunType.external()) {
            return PACK_FIRE_MODE;
        }
        if (gunType == GunType.HK416D) {
            return HK416D_FIRE_MODE;
        }
        return gunType == GunType.B93R ? B93R_FIRE_MODE : FIRE_MODE;
    }
}
