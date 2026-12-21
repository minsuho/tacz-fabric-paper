package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.AmmoType;
import io.github.minsuho.taczport.gun.CreativeAmmoBox;
import io.github.minsuho.taczport.gun.LoadedAmmo;
import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.AmmoModifier;
import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.MinigunHeat;
import io.github.minsuho.taczport.fabric.mixin.CustomDataAccessor;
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
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.item.ItemEntity;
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
    private static final String PACK_AMMO = "taczport_pack_ammo";
    private static final String VIRTUAL_ROUNDS = "taczport_virtual_rounds";
    private static final String VIRTUAL_ORDER = "taczport_virtual_round_order";
    private static final String PACK_GRIP = "taczport_pack_grip";
    private static final String PACK_GRIP_ITEM = "taczport_pack_grip_item";
    private static final String PACK_LASER = "taczport_pack_laser";
    private static final String PACK_LASER_ITEM = "taczport_pack_laser_item";
    private static final String PACK_MUZZLE = "taczport_pack_muzzle";
    private static final String PACK_MUZZLE_ITEM = "taczport_pack_muzzle_item";
    private static final String PACK_STOCK = "taczport_pack_stock";
    private static final String PACK_STOCK_ITEM = "taczport_pack_stock_item";
    private static final String PACK_SCOPE = "taczport_pack_scope";
    private static final String PACK_SCOPE_ITEM = "taczport_pack_scope_item";
    private static final String SCOUT_ZOOM = "taczport_" + ScoutZoomRequest.ITEM_KEY;
    private static final String MAGAZINE_ITEM = "taczport_extended_magazine_item";
    private static final String AMMO_MODIFIER_ID = "taczport_ammo_modifier";
    private static final String AMMO_MODIFIER_ITEM = "taczport_ammo_modifier_item";
    private static final String MAGAZINE_ID = "taczport_extended_magazine_id";
    private static final String MAGAZINE_CAPACITY = "taczport_extended_magazine_capacity";
    private static final String OPTIC = "taczport_m4a1_optic";
    private static final String STOCK = "taczport_m4a1_stock";
    private static final String STOCK_ITEM = "taczport_m4a1_stock_item";
    private static final String HK416D_STOCK = "taczport_hk416d_stock";
    private static final String HK416D_STOCK_ITEM = "taczport_hk416d_stock_item";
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

    static ItemStack createCrafted(GlockState state, WorkbenchCrafting.Recipe recipe) {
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

    static ItemStack ammo(AmmoType type, int amount) {
        ItemStack item = new ItemStack(Items.IRON_NUGGET, amount);
        item.set(DataComponents.MAX_STACK_SIZE, type.stackSize);
        item.set(DataComponents.CUSTOM_NAME, type.external() ? Component.literal(type.packId) : switch (type.kind()) {
            case NINE_MM -> Component.translatable("item.taczport.glock_reserve");
            case FIFTY_AE -> Component.literal("Desert Eagle (" + type.packId + ")");
            case NATO_556 -> Component.literal("M4A1 (" + type.packId + ")");
        });
        CustomData.update(DataComponents.CUSTOM_DATA, item, tag -> {
            if (type.external()) {
                tag.putString(PACK_AMMO, type.packId);
            } else {
                tag.putInt(AMMO, type.storageTag);
            }
        });
        return item;
    }

    static boolean marked(ItemStack item) {
        CustomData data = item.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().contains(STATE);
    }

    static String packGunId(ItemStack item) {
        return item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getCompoundOrEmpty(STATE).getString("pack_id").orElse(null);
    }

    static GlockState read(ItemStack item) {
        return read(item, GunPackCatalog.empty());
    }

    static GlockState read(ItemStack item, GunPackCatalog catalog) {
        if (!item.is(Items.PAPER) || item.getCount() != 1) {
            return null;
        }
        CustomData data = item.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return null;
        }
        CompoundTag root = data.copyTag();
        CompoundTag tag = root.getCompoundOrEmpty(STATE);
        int version = tag.getIntOr("version", -1);
        GunType gunType = version == 0
                ? catalog.resolveGun(tag.getString("pack_id").orElse(null), tag.getString("pack_rules").orElse(null))
                : tag.contains("pack_id") ? null : GunType.fromStorageTag(version);
        if (gunType == null || !GunModels.matches(item, gunType)) {
            return null;
        }
        int magazine = tag.getIntOr("magazine", -1);
        int chamber = tag.getByte("chamber").orElse((byte) -1);
        var most = tag.getLong("id_most");
        var least = tag.getLong("id_least");
        ExtendedMagazine extension = null;
        if (root.contains(MAGAZINE_ID) || root.contains(MAGAZINE_ITEM) || root.contains(MAGAZINE_CAPACITY)) {
            var part = ExtendedMagazine.Part.fromId(root.getStringOr(MAGAZINE_ID, ""));
            if (root.contains(AMMO_MODIFIER_ID) || root.contains(AMMO_MODIFIER_ITEM)) {
                return null;
            }
            extension = catalog.extendedMagazine(gunType, part);
            if (extension == null
                    || root.getIntOr(MAGAZINE_CAPACITY, 0) != extension.capacity()
                    || !(root.get(MAGAZINE_ITEM) instanceof CompoundTag)) {
                return null;
            }
        }
        if (most.isEmpty() || least.isEmpty() || magazine < 0 || magazine > (extension == null ? gunType.capacity : extension.capacity())
                || (chamber != 0 && (chamber != 1 || gunType.openBolt()))) {
            return null;
        }
        String modeKey = modeKey(gunType);
        FireMode mode = gunType.hasFireSelector() && root.contains(modeKey)
                ? FireMode.fromCode(root.getByte(modeKey).orElse((byte) -1))
                : gunType.hasFireSelector() ? FireMode.SEMI : gunType.defaultMode();
        boolean optic = gunType == GunType.M4A1 && root.contains(OPTIC);
        if (!gunType.supportsMode(mode) || (optic && !GunType.M4A1_OPTIC_ID.equals(root.getStringOr(OPTIC, "")))) {
            return null;
        }
        MinigunHeat heat = null;
        if (GunType.inventoryFed(gunType.packId)) {
            heat = root.get(MinigunHeat.ITEM_KEY) instanceof net.minecraft.nbt.IntTag
                    ? MinigunHeat.decode(root.getIntOr(MinigunHeat.ITEM_KEY, Integer.MIN_VALUE)) : null;
            if (heat == null) {
                return null;
            }
        }
        return new GlockState(new UUID(most.get(), least.get()), magazine, chamber == 1, gunType, mode, optic, extension, heat);
    }

    static void write(ItemStack item, GlockState state) {
        write(item, state, null);
    }

    static void write(ItemStack item, GlockState state, byte[] virtualRounds) {
        var tag = new CompoundTag();
        tag.putInt("version", state.gunType().storageTag);
        if (state.gunType().external()) {
            tag.putString("pack_id", state.gunType().packId);
            tag.putString("pack_rules", state.gunType().packRules);
        }
        tag.putLong("id_most", state.id().getMostSignificantBits());
        tag.putLong("id_least", state.id().getLeastSignificantBits());
        tag.putInt("magazine", state.magazine());
        tag.putBoolean("chamber", state.chambered());
        CustomData.update(DataComponents.CUSTOM_DATA, item, data -> {
            data.put(STATE, tag);
            if (virtualRounds != null) {
                data.remove(VIRTUAL_ROUNDS);
                if (virtualRounds.length == 0) {
                    data.remove(VIRTUAL_ORDER);
                } else {
                    data.putByteArray(VIRTUAL_ORDER, virtualRounds);
                }
            }
            if (state.gunType().hasFireSelector()) {
                data.putByte(modeKey(state.gunType()), (byte) state.fireMode().ordinal());
            }
            if (state.heat() != null) {
                data.putInt(MinigunHeat.ITEM_KEY, state.heat().encode());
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
        if (ExtendedMagazine.usesCapacityMarker(state.gunType().packId)) {
            var model = item.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY);
            String marker = ExtendedMagazine.CAPACITY_MARKER + state.capacity();
            if (!model.strings().contains(marker)) {
                var strings = new ArrayList<>(model.strings());
                strings.removeIf(value -> value.startsWith(ExtendedMagazine.CAPACITY_MARKER));
                strings.add(marker);
                item.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(model.floats(), model.flags(),
                        List.copyOf(strings), model.colors()));
            }
        }
    }

    static ItemStack optic() {
        return scopeItem(GunType.M4A1_OPTIC_ID);
    }

    static ItemStack scopeItem(String id) {
        var item = new ItemStack(Items.AMETHYST_SHARD);
        item.set(DataComponents.CUSTOM_NAME, Component.literal(switch (id) {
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
        item.set(DataComponents.MAX_STACK_SIZE, 1);
        CustomData.update(DataComponents.CUSTOM_DATA, item, tag -> tag.putString(ATTACHMENT, id));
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
        if (gun.optic() || !isOptic(source) || hasSavedOptic(held) || packScope(held) != null) {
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

    static ItemStack magazineItem(ExtendedMagazine.Part part) {
        var item = new ItemStack(Items.NETHER_BRICK);
        item.set(DataComponents.CUSTOM_NAME, Component.literal(part.displayName));
        item.set(DataComponents.MAX_STACK_SIZE, 1);
        CustomData.update(DataComponents.CUSTOM_DATA, item, tag -> tag.putString(ATTACHMENT, part.id));
        return item;
    }

    static ExtendedMagazine.Part magazinePart(ItemStack item) {
        if (!item.is(Items.NETHER_BRICK) || item.getCount() != 1) {
            return null;
        }
        var data = item.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : ExtendedMagazine.Part.fromId(data.copyTag().getStringOr(ATTACHMENT, ""));
    }

    static ItemStack installedMagazine(ServerPlayer player, ItemStack held, ExtendedMagazine installed) {
        if (installed == null) {
            return ItemStack.EMPTY;
        }
        var data = held.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        var saved = data.get(MAGAZINE_ITEM);
        if (saved == null) {
            return ItemStack.EMPTY;
        }
        return ItemStack.CODEC.parse(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), saved)
                .result().filter(part -> magazinePart(part) == installed.part()).orElse(ItemStack.EMPTY);
    }

    private static void writeMagazine(ItemStack held, ExtendedMagazine extension, Tag payload) {
        CustomData.update(DataComponents.CUSTOM_DATA, held, data -> {
            if (extension == null) {
                data.remove(MAGAZINE_ID);
                data.remove(MAGAZINE_CAPACITY);
                data.remove(MAGAZINE_ITEM);
            } else {
                data.putString(MAGAZINE_ID, extension.part().id);
                data.putInt(MAGAZINE_CAPACITY, extension.capacity());
                data.put(MAGAZINE_ITEM, payload);
            }
        });
    }

    static ItemStack ammoModifierItem(AmmoModifier modifier) {
        return physicalPartItem(modifier.id, modifier.itemName);
    }

    static AmmoModifier ammoModifierPart(ItemStack item) {
        if (!item.is(Items.NETHER_BRICK) || item.getCount() != 1) {
            return null;
        }
        var data = item.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : AmmoModifier.fromId(data.copyTag().getStringOr(ATTACHMENT, ""));
    }

    static String ammoModifierId(ItemStack rifle) {
        var data = rifle.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return data.getString(AMMO_MODIFIER_ID)
                .orElse(data.contains(AMMO_MODIFIER_ID) || data.contains(AMMO_MODIFIER_ITEM) ? "" : null);
    }

    static ItemStack installedAmmoModifier(ServerPlayer player, ItemStack held, String id) {
        if (AmmoModifier.fromId(id) == null) {
            return ItemStack.EMPTY;
        }
        var data = held.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        var saved = data.get(AMMO_MODIFIER_ITEM);
        if (saved == null) {
            return ItemStack.EMPTY;
        }
        return ItemStack.CODEC.parse(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), saved)
                .result().filter(part -> isAttachment(part, Items.NETHER_BRICK, id)).orElse(ItemStack.EMPTY);
    }

    private static void writeAmmoModifier(ItemStack held, AmmoModifier modifier, Tag payload) {
        CustomData.update(DataComponents.CUSTOM_DATA, held, data -> {
            if (modifier == null) {
                data.remove(AMMO_MODIFIER_ID);
                data.remove(AMMO_MODIFIER_ITEM);
            } else {
                data.putString(AMMO_MODIFIER_ID, modifier.id);
                data.put(AMMO_MODIFIER_ITEM, payload);
            }
        });
    }

    static String exchangeMagazine(ServerPlayer player, GlockState gun, ExtendedMagazine offered,
                                   AmmoModifier modifier, int slot) {
        var inventory = player.getInventory();
        var held = player.getMainHandItem();
        String current = ammoModifierId(held);
        var previous = current == null ? installedMagazine(player, held, gun.extendedMagazine())
                : installedAmmoModifier(player, held, current);
        if ((gun.extendedMagazine() != null || current != null) && previous.isEmpty()) {
            return RefitSession.MAGAZINE_INVALID;
        }
        boolean detach = slot < 0;
        int destination = detach ? inventory.getFreeSlot() : slot;
        if (destination < 0) {
            return RefitSession.MAGAZINE_NO_SPACE;
        }
        Tag incoming = detach ? null : ItemStack.CODEC.encodeStart(player.registryAccess().createSerializationContext(NbtOps.INSTANCE),
                inventory.getItem(slot)).result().orElse(null);
        if (!detach && incoming == null) {
            return RefitSession.MAGAZINE_INVALID;
        }
        var updated = held.copy();
        write(updated, gun.exchangeMagazine(offered), LoadedAmmo.keepChamber(virtualRounds(held, gun), gun));
        writeMagazine(updated, offered, incoming);
        writeAmmoModifier(updated, modifier, incoming);
        var before = List.copyOf(inventory.getNonEquipmentItems());
        var storage = new ArrayList<>(before);
        storage.set(inventory.getSelectedSlot(), updated);
        storage.set(destination, previous);
        if (gun.magazine() > 0 && !returnRounds(player, gun, before, storage)) {
            return RefitSession.MAGAZINE_OVERFLOW_FAILED;
        }
        for (int i = 0; i < storage.size(); i++) {
            if (storage.get(i) != before.get(i)) {
                inventory.setItem(i, storage.get(i));
            }
        }
        inventory.setChanged();
        return null;
    }

    static boolean returnReloadAmmo(ServerPlayer player, GlockState gun) {
        var inventory = player.getInventory();
        var before = List.copyOf(inventory.getNonEquipmentItems());
        var storage = new ArrayList<>(before);
        int slot = inventory.getSelectedSlot();
        var updated = before.get(slot).copy();
        write(updated, gun.emptyMagazine(), LoadedAmmo.keepChamber(virtualRounds(before.get(slot), gun), gun));
        storage.set(slot, updated);
        if (!returnRounds(player, gun, before, storage)) {
            return false;
        }
        for (int i = 0; i < storage.size(); i++) {
            if (storage.get(i) != before.get(i)) {
                inventory.setItem(i, storage.get(i));
            }
        }
        inventory.setChanged();
        return true;
    }

    private static boolean returnRounds(ServerPlayer player, GlockState gun, List<ItemStack> before, List<ItemStack> storage) {
        int refundable = LoadedAmmo.refundable(virtualRounds(before.get(player.getInventory().getSelectedSlot()), gun), gun);
        if (refundable == 0) {
            return true;
        }
        var ammo = ammo(gun.gunType().ammoType, 1);
        int[] slots = new int[storage.size()];
        for (int i = 0; i < slots.length; i++) {
            var item = storage.get(i);
            slots[i] = item.isEmpty() ? 0 : ItemStack.isSameItemSameComponents(item, ammo) ? item.getCount() : -1;
        }
        var returned = ExtendedMagazine.returnRounds(refundable, ammo.getMaxStackSize(), slots);
        for (int i = 0; i < slots.length; i++) {
            if (returned.put()[i] > 0) {
                storage.set(i, ammo.copyWithCount(slots[i] + returned.put()[i]));
            }
        }
        if (returned.overflow() > 0) {
            var level = player.level();
            var drops = new ArrayList<ItemEntity>();
            for (int remaining = returned.overflow(); remaining > 0;) {
                int count = Math.min(remaining, ammo.getMaxStackSize());
                var drop = new ItemEntity(level, player.getX(), player.getY(), player.getZ(), ammo.copyWithCount(count));
                drop.setDefaultPickUpDelay();
                if (!level.addFreshEntity(drop)) {
                    drop.discard();
                    drops.forEach(ItemEntity::discard);
                    return false;
                }
                drops.add(drop);
                remaining -= count;
            }
            if (!ItemStack.listMatches(before, player.getInventory().getNonEquipmentItems())) {
                drops.forEach(ItemEntity::discard);
                return false;
            }
        }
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

    static String packScope(ItemStack held) {
        return packScope(held.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
    }

    private static String packScope(CompoundTag data) {
        return data.contains(PACK_SCOPE) || data.contains(PACK_SCOPE_ITEM) ? data.getStringOr(PACK_SCOPE, "") : null;
    }

    static ItemStack installedPackScope(ServerPlayer player, ItemStack held, GunType gun, GunPackCatalog catalog) {
        var data = held.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String id = packScope(data);
        if (!catalog.knowsScope(id) || !catalog.hasScopeSlot(gun)
                || ((GunPackCatalog.builtInPistolSightHost(gun) || gun == GunType.DEAGLE) && !catalog.allowsScope(gun, id))
                || (gun == GunType.M4A1 && (!catalog.allowsScope(gun, id) || data.contains(OPTIC)
                        || data.contains(OPTIC_ITEM)))) {
            return ItemStack.EMPTY;
        }
        var saved = data.get(PACK_SCOPE_ITEM);
        if (saved == null) {
            return catalog.factoryScope(gun, id) ? scopeItem(id) : ItemStack.EMPTY;
        }
        return ItemStack.CODEC.parse(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), saved)
                .result().filter(item -> isAttachment(item, Items.AMETHYST_SHARD, id)).orElse(ItemStack.EMPTY);
    }

    private static void writePackScope(ItemStack held, String id, Tag saved, Marker zoom) {
        CustomData.update(DataComponents.CUSTOM_DATA, held, data -> {
            if (id == null) {
                data.remove(PACK_SCOPE);
            } else {
                data.putString(PACK_SCOPE, id);
            }
            if (saved == null) {
                data.remove(PACK_SCOPE_ITEM);
            } else {
                data.put(PACK_SCOPE_ITEM, saved);
            }
        });
        var model = held.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY);
        var strings = new ArrayList<>(model.strings());
        strings.removeIf(GunPackCatalog::supportedScope);
        Marker.replace(strings, zoom);
        if (id != null) {
            strings.add(id);
        }
        held.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(model.floats(), model.flags(),
                List.copyOf(strings), model.colors()));
    }

    private static int scopeSelection(String id, ItemStack scope) {
        return ScoutZoomRequest.savedSelection(id, scope.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getIntOr(SCOUT_ZOOM, 0));
    }

    private static ItemStack attachedScout(ServerPlayer player, ItemStack held, GunType gun, GunPackCatalog catalog) {
        return ScoutZoomRequest.viewCount(packScope(held)) > 0 && catalog.allowsScope(gun, packScope(held))
                ? installedPackScope(player, held, gun, catalog) : ItemStack.EMPTY;
    }

    static void prepareScoutZoom(ServerPlayer player, ItemStack held, GunType gun, GunPackCatalog catalog) {
        var part = attachedScout(player, held, gun, catalog);
        if (part.isEmpty()) {
            return;
        }
        var model = held.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY);
        var previous = Marker.read(model.strings());
        String id = packScope(held);
        int selection = scopeSelection(id, part);
        if (previous != null && previous.selection() == selection) {
            return;
        }
        var updated = held.copy();
        var data = held.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        writePackScope(updated, id, data.get(PACK_SCOPE_ITEM), Marker.create(selection));
        player.getInventory().setItem(player.getInventory().getSelectedSlot(), updated);
    }

    static void selectScoutZoom(ServerPlayer player, GunType gun, GunPackCatalog catalog, ScoutZoomRequest request) {
        var held = player.getMainHandItem();
        String id = packScope(held);
        var part = attachedScout(player, held, gun, catalog);
        var model = held.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY);
        if (part.isEmpty() || !request.changes(Marker.read(model.strings()), scopeSelection(id, part), id)) {
            return;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, part, data -> data.putInt(SCOUT_ZOOM, request.selection()));
        ItemStack.CODEC.encodeStart(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), part)
                .result().ifPresent(saved -> {
                    var updated = held.copy();
                    writePackScope(updated, id, saved, Marker.create(request.selection()));
                    player.getInventory().setItem(player.getInventory().getSelectedSlot(), updated);
                });
    }

    static boolean installPackScope(ServerPlayer player, GunType gun, GunPackCatalog catalog, int slot) {
        var inventory = player.getInventory();
        var source = inventory.getItem(slot);
        if (!source.is(Items.AMETHYST_SHARD) || source.getCount() != 1) {
            return false;
        }
        String id = source.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()
                .getStringOr(ATTACHMENT, "");
        if (!catalog.allowsScope(gun, id)) {
            return false;
        }
        var held = player.getMainHandItem();
        if (gun == GunType.M4A1) {
            var data = held.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            if (data.contains(OPTIC) || data.contains(OPTIC_ITEM) || packScope(data) != null) {
                return false;
            }
        }
        var previous = installedPackScope(player, held, gun, catalog);
        if (packScope(held) != null && previous.isEmpty()) {
            return false;
        }
        var saved = ItemStack.CODEC.encodeStart(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), source).result();
        if (saved.isEmpty()) {
            return false;
        }
        var updated = held.copy();
        writePackScope(updated, id, saved.get(),
                ScoutZoomRequest.viewCount(id) > 0 ? Marker.create(scopeSelection(id, source)) : null);
        inventory.setItem(inventory.getSelectedSlot(), updated);
        inventory.setItem(slot, previous);
        inventory.setChanged();
        return true;
    }

    static String removePackScope(ServerPlayer player, GunType gun, GunPackCatalog catalog) {
        var held = player.getMainHandItem();
        var previous = installedPackScope(player, held, gun, catalog);
        if (previous.isEmpty()) {
            return RefitSession.PACK_SCOPE_UNAVAILABLE;
        }
        var inventory = player.getInventory();
        int destination = inventory.getFreeSlot();
        if (destination < 0) {
            return RefitSession.PACK_SCOPE_NO_SPACE;
        }
        var updated = held.copy();
        writePackScope(updated, null, null, null);
        inventory.setItem(inventory.getSelectedSlot(), updated);
        inventory.setItem(destination, previous);
        inventory.setChanged();
        return null;
    }

    static RifleStock stockState(ItemStack rifle, GunType gunType) {
        var data = rifle.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String key = stockKey(gunType);
        String id = data.contains(key) ? data.getStringOr(key, "") : null;
        return RifleStock.readState(gunType, id, data.contains(stockItemKey(gunType)));
    }

    private static String stockKey(GunType gunType) {
        if (gunType.external()) {
            return PACK_STOCK;
        }
        return gunType == GunType.HK416D ? HK416D_STOCK : STOCK;
    }

    private static String stockItemKey(GunType gunType) {
        if (gunType.external()) {
            return PACK_STOCK_ITEM;
        }
        return gunType == GunType.HK416D ? HK416D_STOCK_ITEM : STOCK_ITEM;
    }

    static ItemStack stockItem(RifleStock stock) {
        var item = new ItemStack(Items.BRICK);
        item.set(DataComponents.CUSTOM_NAME, Component.literal(stock.itemName));
        item.set(DataComponents.MAX_STACK_SIZE, 1);
        CustomData.update(DataComponents.CUSTOM_DATA, item, tag -> tag.putString(ATTACHMENT, stock.id));
        return item;
    }

    static ItemStack installedStock(ServerPlayer player, ItemStack rifle, GunType gunType, RifleStock stock) {
        var data = rifle.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        var saved = data.get(stockItemKey(gunType));
        if (saved == null) {
            return stock == RifleStock.factoryPart(gunType) ? stockItem(stock) : ItemStack.EMPTY;
        }
        return ItemStack.CODEC.parse(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), saved)
                .result().filter(item -> isAttachment(item, Items.BRICK, stock.id)).orElse(ItemStack.EMPTY);
    }

    private static void writeStock(ItemStack rifle, GunType gunType, RifleStock stock, Tag source) {
        String id = gunType != GunType.M4A1 && stock.itemName == null ? null : stock.id;
        String key = stockKey(gunType);
        String itemKey = stockItemKey(gunType);
        CustomData.update(DataComponents.CUSTOM_DATA, rifle, data -> {
            if (id == null) {
                data.remove(key);
            } else {
                data.putString(key, id);
            }
            if (source == null) {
                data.remove(itemKey);
            } else {
                data.put(itemKey, source);
            }
        });
        writePartMarker(rifle, id, value -> RifleStock.fromId(value) != null);
    }

    private static void writePartMarker(ItemStack rifle, String partId, java.util.function.Predicate<String> sameSlot) {
        var model = rifle.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY);
        var strings = new ArrayList<>(model.strings());
        strings.removeIf(sameSlot);
        if (partId != null) {
            strings.add(partId);
        }
        rifle.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(model.floats(), model.flags(),
                List.copyOf(strings), model.colors()));
    }

    static boolean installStock(ServerPlayer player, GunType gunType, RifleStock current, GunPackCatalog catalog, int slot) {
        var inventory = player.getInventory();
        var source = inventory.getItem(slot);
        var data = source.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        var part = RifleStock.fromId(data.copyTag().getStringOr(ATTACHMENT, ""));
        if (current == null || !catalog.allowsStock(gunType, part) || !isAttachment(source, Items.BRICK, part.id)) {
            return false;
        }
        var held = player.getMainHandItem();
        var previous = current.physical() ? installedStock(player, held, gunType, current) : ItemStack.EMPTY;
        if (current.physical() && previous.isEmpty()) {
            return false;
        }
        var saved = ItemStack.CODEC.encodeStart(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), source)
                .result();
        if (saved.isEmpty()) {
            return false;
        }
        var updated = held.copy();
        writeStock(updated, gunType, part, saved.get());
        inventory.setItem(inventory.getSelectedSlot(), updated);
        inventory.setItem(slot, previous);
        inventory.setChanged();
        return true;
    }

    static String changeStock(ServerPlayer player, GunType gunType, RifleStock current) {
        if (current == null) {
            return RifleStock.INVALID;
        }
        var inventory = player.getInventory();
        var held = player.getMainHandItem();
        if (gunType != GunType.M4A1 && current.itemName == null) {
            return RefitSession.stockHint();
        }
        var updated = held.copy();
        RifleStock next = RifleStock.afterRemoval(gunType, current);
        writeStock(updated, gunType, next, null);
        if (current.itemName != null) {
            int destination = inventory.getFreeSlot();
            if (destination < 0) {
                return RifleStock.NO_SPACE;
            }
            var previous = installedStock(player, held, gunType, current);
            if (previous.isEmpty()) {
                return RifleStock.INVALID;
            }
            inventory.setItem(destination, previous);
        }
        inventory.setItem(inventory.getSelectedSlot(), updated);
        inventory.setChanged();
        return null;
    }

    static ItemStack gripItem(Foregrip grip) {
        return physicalPartItem(grip.id, grip.itemName);
    }

    static ItemStack muzzleItem(MuzzleAttachment muzzle) {
        return physicalPartItem(muzzle.id, muzzle.itemName);
    }

    static ItemStack laserItem(LaserAttachment laser) {
        return physicalPartItem(laser.id, laser.itemName);
    }

    private static ItemStack physicalPartItem(String id, String name) {
        var item = new ItemStack(Items.NETHER_BRICK);
        item.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        item.set(DataComponents.MAX_STACK_SIZE, 1);
        CustomData.update(DataComponents.CUSTOM_DATA, item, tag -> tag.putString(ATTACHMENT, id));
        return item;
    }

    private static String partKey(RefitPartSlot partSlot) {
        return switch (partSlot) {
            case GRIP -> PACK_GRIP;
            case MUZZLE -> PACK_MUZZLE;
            case LASER -> PACK_LASER;
        };
    }

    private static String partItemKey(RefitPartSlot partSlot) {
        return switch (partSlot) {
            case GRIP -> PACK_GRIP_ITEM;
            case MUZZLE -> PACK_MUZZLE_ITEM;
            case LASER -> PACK_LASER_ITEM;
        };
    }

    static String packPart(ItemStack rifle, RefitPartSlot partSlot) {
        var data = rifle.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        var key = partKey(partSlot);
        return data.getString(key).orElseGet(() -> data.contains(key) || data.contains(partItemKey(partSlot)) ? "" : null);
    }

    static ItemStack installedPart(ServerPlayer player, ItemStack rifle, RefitPartSlot partSlot, String id) {
        if (RefitPartSlot.fromId(id) != partSlot) {
            return ItemStack.EMPTY;
        }
        var saved = rifle.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().get(partItemKey(partSlot));
        if (saved == null) {
            return ItemStack.EMPTY;
        }
        return ItemStack.CODEC.parse(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), saved)
                .result().filter(item -> isAttachment(item, Items.NETHER_BRICK, id)).orElse(ItemStack.EMPTY);
    }

    private static void writePart(ItemStack rifle, RefitPartSlot partSlot, String id, Tag source) {
        var key = partKey(partSlot);
        var itemKey = partItemKey(partSlot);
        CustomData.update(DataComponents.CUSTOM_DATA, rifle, data -> {
            if (id == null) {
                data.remove(key);
                data.remove(itemKey);
            } else {
                data.putString(key, id);
                data.put(itemKey, source);
            }
        });
        writePartMarker(rifle, id, value -> RefitPartSlot.fromId(value) == partSlot);
    }

    static boolean installPhysicalPart(ServerPlayer player, GunType gun, GunPackCatalog catalog, int slot, boolean laserLayout) {
        var inventory = player.getInventory();
        var source = inventory.getItem(slot);
        var data = source.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        String id = data.copyTag().getStringOr(ATTACHMENT, "");
        var partSlot = RefitPartSlot.fromId(id);
        if (partSlot == null || (partSlot == RefitPartSlot.LASER && !laserLayout) || !partSlot.allows(catalog, gun, id) || !isAttachment(source, Items.NETHER_BRICK, id)) {
            return false;
        }
        var held = player.getMainHandItem();
        String current = packPart(held, partSlot);
        var previous = installedPart(player, held, partSlot, current);
        if (current != null && previous.isEmpty()) {
            return false;
        }
        var saved = ItemStack.CODEC.encodeStart(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), source)
                .result();
        if (saved.isEmpty()) {
            return false;
        }
        var updated = held.copy();
        writePart(updated, partSlot, id, saved.get());
        inventory.setItem(inventory.getSelectedSlot(), updated);
        inventory.setItem(slot, previous);
        inventory.setChanged();
        return true;
    }

    static String removePhysicalPart(ServerPlayer player, RefitPartSlot partSlot, String current) {
        if (current == null) {
            return partSlot.hint;
        }
        var held = player.getMainHandItem();
        var previous = installedPart(player, held, partSlot, current);
        if (previous.isEmpty()) {
            return partSlot.invalid;
        }
        var inventory = player.getInventory();
        int slot = inventory.getFreeSlot();
        if (slot < 0) {
            return partSlot.noSpace;
        }
        var updated = held.copy();
        writePart(updated, partSlot, null, null);
        inventory.setItem(inventory.getSelectedSlot(), updated);
        inventory.setItem(slot, previous);
        inventory.setChanged();
        return null;
    }

    static boolean warmMinigun(ItemStack stack) {
        return stack.is(Items.PAPER) && GunModels.matchesPack(stack, GunType.MINIGUN_ID)
                && minigunHeatValue(stack) != 0;
    }

    static int minigunHeatValue(ItemStack stack) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return 0;
        }
        var tag = ((CustomDataAccessor) (Object) data).taczport$tag();
        return tag.getIntOr(MinigunHeat.ITEM_KEY,
                tag.getCompoundOrEmpty("PublicBukkitValues").getIntOr("taczport:" + MinigunHeat.ITEM_KEY, 0));
    }

    static void writeHeat(ItemStack stack, MinigunHeat heat) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> data.putInt(MinigunHeat.ITEM_KEY, heat.encode()));
    }

    static int reserve(Inventory inventory, AmmoType type) {
        return ReloadAmmo.reserve(slot -> availableAmmo(inventory.getItem(slot), type));
    }

    static boolean hasAmmo(Inventory inventory, AmmoType type) {
        return ReloadAmmo.hasAmmo(slot -> availableAmmo(inventory.getItem(slot), type));
    }

    private static int availableAmmo(ItemStack item, AmmoType type) {
        if (matchesAmmo(item, type)) {
            return item.getCount();
        }
        if (CreativeAmmoBox.supplies(FabricCreativeAmmoBox.read(item), type)) {
            return ReloadAmmo.UNLIMITED;
        }
        var box = FabricIronAmmoBox.read(item, type);
        return box == null ? 0 : box.reserveFor(type);
    }

    static int consume(Inventory inventory, AmmoType type, int limit) {
        return feed(inventory, type, limit).rounds();
    }

    static ReloadAmmo.Feed feed(Inventory inventory, AmmoType type, int limit) {
        return ReloadAmmo.feed(limit, (slot, remaining) -> {
            ItemStack item = inventory.getItem(slot);
            if (matchesAmmo(item, type)) {
                int taken = Math.min(item.getCount(), remaining);
                inventory.removeItem(slot, taken);
                return taken;
            }
            if (CreativeAmmoBox.supplies(FabricCreativeAmmoBox.read(item), type)) {
                return ReloadAmmo.UNLIMITED;
            }
            var box = FabricIronAmmoBox.read(item, type);
            int taken = box == null ? 0 : Math.min(box.reserveFor(type), remaining);
            if (taken > 0) {
                ItemStack updated = item.copy();
                FabricIronAmmoBox.write(updated, box.withdraw(taken));
                inventory.setItem(slot, updated);
            }
            return taken;
        });
    }

    static boolean matchesAmmo(ItemStack item, AmmoType type) {
        if (!type.external()) {
            return ammoType(item) == type;
        }
        if (!item.is(Items.IRON_NUGGET) || item.getMaxStackSize() != type.stackSize || item.getCount() > type.stackSize) {
            return false;
        }
        var tag = item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return !tag.contains(AMMO) && type.packId.equals(tag.getStringOr(PACK_AMMO, ""));
    }

    static byte[] virtualRounds(ItemStack gun, GlockState state) {
        var data = gun.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return LoadedAmmo.PHYSICAL;
        }
        var tag = ((CustomDataAccessor) (Object) data).taczport$tag();
        var order = tag.getByteArray(VIRTUAL_ORDER).orElse(null);
        return order != null ? order : LoadedAmmo.legacy(tag.getIntOr(VIRTUAL_ROUNDS, 0), state.total());
    }

    static String packAmmoId(ItemStack item) {
        var data = item.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : ((CustomDataAccessor) (Object) data).taczport$tag().getString(PACK_AMMO).orElse(null);
    }

    static AmmoType ammoType(ItemStack item) {
        if (!item.is(Items.IRON_NUGGET)) {
            return null;
        }
        var tag = item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains(PACK_AMMO) ? null : AmmoType.fromStorageTag(tag.getIntOr(AMMO, 0));
    }

    private static String modeKey(GunType gunType) {
        return gunType.external() ? "taczport_pack_fire_mode" : "taczport_" + gunType.name + "_fire_mode";
    }
}
