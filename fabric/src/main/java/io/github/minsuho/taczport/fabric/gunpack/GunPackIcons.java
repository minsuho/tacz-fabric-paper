package io.github.minsuho.taczport.fabric.gunpack;

import io.github.minsuho.taczport.fabric.GunModels;
import io.github.minsuho.taczport.fabric.mixin.CustomDataAccessor;
import io.github.minsuho.taczport.gun.AmmoType;
import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.gun.AmmoModifier;
import io.github.minsuho.taczport.gun.RefitPartSlot;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.RifleStock;
import io.github.minsuho.taczport.gun.WorkbenchCrafting;
import io.github.minsuho.taczport.gun.WorkbenchSelection;
import io.github.minsuho.taczport.protocol.CraftClick;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.HopperScreen;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.nio.ByteBuffer;

public final class GunPackIcons {
    private static final int PAPER_GUN_STATE_BYTES = 19;

    public static boolean matchesInspectItem(ItemStack stack, UUID item) {
        return item.equals(gunItemId(stack));
    }

    public static UUID gunItemId(ItemStack stack) {
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null || !stack.is(Items.PAPER) || stack.getCount() != 1) {
            return null;
        }
        var data = ((CustomDataAccessor) (Object) custom).taczport$tag();
        var saved = data.getCompoundOrEmpty("taczport_glock");
        if (data.contains("taczport_glock")) {
            var most = saved.getLong("id_most");
            var least = saved.getLong("id_least");
            return most.isPresent() && least.isPresent() ? new UUID(most.get(), least.get()) : null;
        }
        var encoded = data.getCompoundOrEmpty("PublicBukkitValues").getByteArray("taczport:glock_state").orElse(null);
        if (encoded == null || encoded.length != PAPER_GUN_STATE_BYTES) {
            return null;
        }
        var buffer = ByteBuffer.wrap(encoded, 1, 2 * Long.BYTES);
        return new UUID(buffer.getLong(), buffer.getLong());
    }
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static final Map<Icon, TextureResources> TEXTURES = new EnumMap<>(Icon.class);

    private GunPackIcons() {
    }

    public static HudIcons ownerHud(String gun, FireMode mode, boolean empty) {
        return PackDisplayAssets.hud(gun, mode, empty);
    }

    public static boolean ownerHudUsesPercent(String gun) {
        return PackDisplayAssets.hudUsesPercent(gun);
    }

    public static Identifier heatBase() {
        return PackDisplayAssets.heatBase();
    }

    public record HudIcons(Identifier gun, Identifier ammo, Identifier mode, boolean redGun) {}

    static void load(Minecraft client, Path directory) {
        for (Icon icon : Icon.values()) {
            TextureResources texture = null;
            try {
                Path file = GunPackModel.resource(directory.toRealPath(), "assets", icon.assetId,
                        icon.folder, ".png");
                texture = GlockPackRender.attachmentTexture(file, icon.size, icon.size,
                        "TaCZ external slot icon " + icon.assetId);
                client.getTextureManager().registerProvider(icon.textureId, new ExternalTextureProvider(texture));
                TEXTURES.put(icon, texture);
                LOGGER.info("Loaded external TaCZ slot icon {}", icon.assetId);
            } catch (IOException | RuntimeException error) {
                if (texture != null) {
                    texture.close();
                }
                LOGGER.warn("Could not load the external TaCZ slot icon {}: {}", icon.assetId, error.toString());
            }
        }
    }

    static void close(Minecraft client) {
        TEXTURES.forEach((icon, texture) -> {
            client.getTextureManager().release(icon.textureId);
            texture.close();
        });
        TEXTURES.clear();
    }

    private static boolean usesPackStockIcon(String id) {
        var stock = RifleStock.fromId(id);
        return stock != null && stock.physical() && stock != RifleStock.M4SS && stock != RifleStock.HK_SLIM_LINE;
    }

    public static Identifier textureFor(ItemStack stack, Screen screen) {
        if (stack.isEmpty()) {
            return null;
        }
        String packGun = ownedPackGun(stack);
        if (packGun != null) {
            return PackDisplayAssets.icon(packGun, false);
        }
        if (stack.is(Items.PAPER) && stack.getCount() == 1 && !stack.has(DataComponents.CUSTOM_DATA)) {
            var preview = previewData(stack, screen, WorkbenchCrafting.M4A1);
            String id = preview == null ? null : idFromMarker(preview.getString(2), GunType.PACK_MODEL_PREFIX);
            if (id != null && GunModels.matchesPack(stack, id)) {
                return PackDisplayAssets.icon(id, false);
            }
        }
        if (stack.is(Items.IRON_NUGGET)) {
            String id = packAmmo(stack, screen);
            if (id != null) {
                return PackDisplayAssets.icon(id, true);
            }
        }
        if (stack.is(Items.AMETHYST_SHARD) && stack.getCount() == 1) {
            String id = storedAttachment(stack);
            if (stack.get(DataComponents.CUSTOM_DATA) == null) {
                var preview = previewData(stack, screen, WorkbenchCrafting.EXP3);
                if (preview != null) {
                    id = idFromMarker(preview.getString(2), WorkbenchSelection.ATTACHMENT_PREVIEW_MARKER);
                }
            }
            if (GunPackCatalog.KAR98_SCOPE_ID.equals(id) || GunPackCatalog.isPackRedDot(id)) {
                return PackDisplayAssets.scopeIcon(id);
            }
            if (GunPackCatalog.supportedScope(id)) {
                var icon = PackDisplayAssets.scopeIcon(id);
                if (icon != null) {
                    return icon;
                }
            }
        }
        if (stack.getCount() == 1 && stack.is(Items.BRICK)) {
            String id = storedAttachment(stack);
            if (usesPackStockIcon(id)) {
                return PackDisplayAssets.scopeIcon(id);
            }
        }
        if (stack.is(Items.NETHER_BRICK) && stack.getCount() == 1) {
            String id = storedAttachment(stack);
            var part = ExtendedMagazine.Part.fromId(id);
            if (part == null) {
                var preview = previewData(stack, screen, WorkbenchCrafting.EXP3);
                if (preview != null) {
                    id = idFromMarker(preview.getString(2), WorkbenchSelection.ATTACHMENT_PREVIEW_MARKER);
                    part = ExtendedMagazine.Part.fromId(id);
                }
            }
            if (part != null || RefitPartSlot.fromId(id) != null || AmmoModifier.fromId(id) != null || usesPackStockIcon(id)) {
                return PackDisplayAssets.scopeIcon(id);
            }
        }
        if (TEXTURES.isEmpty()) {
            return null;
        }
        Icon icon;
        if (stack.is(Items.PAPER)) {
            icon = gunIcon(stack, screen);
        } else if (stack.is(Items.IRON_NUGGET)) {
            icon = ammoIcon(stack, screen);
        } else {
            icon = attachmentIcon(stack, screen);
        }
        return icon != null && TEXTURES.containsKey(icon) ? icon.textureId : null;
    }

    static PackDisplayAssets.Loaded heldAsset(ItemStack stack) {
        boolean ammo = stack.is(Items.IRON_NUGGET);
        if (stack.isEmpty() || (!ammo && (stack.getCount() != 1
                || (!stack.is(Items.AMETHYST_SHARD) && !stack.is(Items.BRICK) && !stack.is(Items.NETHER_BRICK))))) {
            return null;
        }
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) {
            return null;
        }
        String id = heldId(((CustomDataAccessor) (Object) custom).taczport$tag(), ammo);
        if (id == null || (!ammo && !heldAttachmentCarrier(stack, id))) {
            return null;
        }
        return PackDisplayAssets.held(id, ammo);
    }

    private static boolean heldAttachmentCarrier(ItemStack stack, String id) {
        if (stack.is(Items.AMETHYST_SHARD)) {
            return GunPackCatalog.supportedScope(id);
        }
        if (stack.is(Items.BRICK)) {
            return RifleStock.isPhysicalId(id);
        }
        return ExtendedMagazine.Part.fromId(id) != null || RefitPartSlot.fromId(id) != null || AmmoModifier.fromId(id) != null;
    }

    static String heldId(CompoundTag data, boolean ammo) {
        if (!ammo) {
            String id = storedAttachment(data);
            return GunPackCatalog.validId(id) ? id : null;
        }
        var type = storedAmmoType(data);
        return type != null ? type.packId : storedPackAmmo(data);
    }

    private static Icon gunIcon(ItemStack stack, Screen screen) {
        var type = gunModelType(stack);
        if (type == null) {
            return null;
        }
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null ? previewData(stack, screen, WorkbenchCrafting.M4A1) == null
                : !matchesStoredGunType(custom, type)) {
            return null;
        }
        return switch (type.kind()) {
            case GLOCK_17 -> Icon.GLOCK_17;
            case DEAGLE -> Icon.DEAGLE;
            case M4A1 -> Icon.M4A1;
            case HK416D -> Icon.HK416D;
            case B93R -> Icon.B93R;
        };
    }

    static String ownedPackGun(ItemStack stack) {
        if (!stack.is(Items.PAPER) || stack.getCount() != 1) {
            return null;
        }
        var model = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        String id = model == null ? null : idFromMarker(model.getString(0), GunType.PACK_MODEL_PREFIX);
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (id == null || custom == null || !GunModels.matchesPack(stack, id)) {
            return null;
        }
        var data = custom.copyTag();
        if (data.contains("taczport_glock")) {
            var saved = data.getCompoundOrEmpty("taczport_glock");
            return saved.getIntOr("version", -1) == 0 && id.equals(saved.getStringOr("pack_id", "")) ? id : null;
        }
        var pdc = data.getCompoundOrEmpty("PublicBukkitValues");
        return id.equals(pdc.getStringOr("taczport:pack_gun", ""))
                && pdc.getByteArray("taczport:glock_state")
                        .filter(state -> state.length == PAPER_GUN_STATE_BYTES && state[0] == 0).isPresent() ? id : null;
    }

    private static String packAmmo(ItemStack stack, Screen screen) {
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) {
            var preview = previewData(stack, screen, WorkbenchCrafting.AMMO_556);
            String id = preview == null ? null : idFromMarker(preview.getString(2), WorkbenchSelection.AMMO_PREVIEW_MARKER);
            return AmmoType.fromPackId(id) == null ? id : null;
        }
        return storedPackAmmo(custom.copyTag());
    }

    private static String storedPackAmmo(CompoundTag data) {
        var pdc = data.getCompoundOrEmpty("PublicBukkitValues");
        if (data.contains("taczport_glock_ammo") || pdc.contains("taczport:glock_ammo")) {
            return null;
        }
        String id = data.getString("taczport_pack_ammo").orElseGet(() -> pdc.getStringOr("taczport:pack_ammo", ""));
        return GunPackCatalog.validId(id) ? id : null;
    }

    private static String idFromMarker(String marker, String prefix) {
        if (marker == null || !marker.startsWith(prefix)) {
            return null;
        }
        String id = marker.substring(prefix.length());
        return GunPackCatalog.validId(id) ? id : null;
    }

    static GunType ownedGunType(ItemStack stack) {
        var type = gunModelType(stack);
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        return type != null && custom != null && matchesStoredGunType(custom, type) ? type : null;
    }

    static boolean hasGunMarker(ItemStack stack) {
        if (!stack.is(Items.PAPER)) {
            return false;
        }
        var model = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        if (gunModelType(stack) != null || model != null && model.strings().stream()
                .anyMatch(marker -> marker.startsWith(GunType.PACK_MODEL_PREFIX))) {
            return true;
        }
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) {
            return false;
        }
        var data = ((CustomDataAccessor) (Object) custom).taczport$tag();
        var pdc = data.getCompoundOrEmpty("PublicBukkitValues");
        return data.contains("taczport_glock") || pdc.contains("taczport:glock_state")
                || pdc.contains("taczport:pack_gun");
    }

    private static GunType gunModelType(ItemStack stack) {
        if (!stack.is(Items.PAPER) || stack.getCount() != 1) {
            return null;
        }
        if (GunModels.matches(stack, GunType.GLOCK_17)) {
            return GunType.GLOCK_17;
        }
        if (GunModels.matches(stack, GunType.DEAGLE)) {
            return GunType.DEAGLE;
        }
        if (GunModels.matches(stack, GunType.M4A1)) {
            return GunType.M4A1;
        }
        if (GunModels.matches(stack, GunType.HK416D)) {
            return GunType.HK416D;
        }
        return GunModels.matches(stack, GunType.B93R) ? GunType.B93R : null;
    }

    private static boolean matchesStoredGunType(CustomData custom, GunType type) {
        var data = custom.copyTag();
        if (data.contains("taczport_glock")) {
            return data.getCompoundOrEmpty("taczport_glock").getIntOr("version", 0) == type.storageTag;
        }
        return data.getCompoundOrEmpty("PublicBukkitValues").getByteArray("taczport:glock_state")
                .filter(state -> state.length == PAPER_GUN_STATE_BYTES && state[0] == type.storageTag).isPresent();
    }

    private static Icon attachmentIcon(ItemStack stack, Screen screen) {
        if (stack.getCount() != 1) {
            return null;
        }
        if (stack.is(Items.NETHER_BRICK)) {
            var model = previewData(stack, screen, WorkbenchCrafting.EXP3);
            return model != null && (WorkbenchSelection.ATTACHMENT_PREVIEW_MARKER + GunType.HK416D_STOCK_ID)
                    .equals(model.getString(2)) ? Icon.HK_STOCK : null;
        }
        if (!stack.is(Items.AMETHYST_SHARD) && !stack.is(Items.BRICK)) {
            return null;
        }
        Icon icon = stack.is(Items.AMETHYST_SHARD) ? Icon.EXP3 : Icon.STOCK;
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) {
            var preview = previewData(stack, screen, WorkbenchCrafting.EXP3);
            return preview != null && preview.getString(2) == null ? icon : null;
        }
        String attachment = storedAttachment(stack);
        if (stack.is(Items.BRICK) && GunType.HK416D_STOCK_ID.equals(attachment)) {
            return Icon.HK_STOCK;
        }
        return icon.assetId.equals(attachment) ? icon : null;
    }

    private static String storedAttachment(ItemStack stack) {
        return storedAttachment(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
    }

    private static String storedAttachment(CompoundTag data) {
        return data.contains("taczport_attachment") ? data.getStringOr("taczport_attachment", "")
                : data.getCompoundOrEmpty("PublicBukkitValues").getStringOr("taczport:attachment", "");
    }

    private static Icon ammoIcon(ItemStack stack, Screen screen) {
        AmmoType type;
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom != null) {
            type = storedAmmoType(custom.copyTag());
        } else {
            var model = previewData(stack, screen, WorkbenchCrafting.AMMO_556);
            String marker = model == null ? null : model.getString(2);
            if (marker == null || !marker.startsWith(WorkbenchSelection.AMMO_PREVIEW_MARKER)) {
                return null;
            }
            type = AmmoType.fromPackId(marker.substring(WorkbenchSelection.AMMO_PREVIEW_MARKER.length()));
        }
        if (type == null) {
            return null;
        }
        return switch (type.kind()) {
            case NATO_556 -> Icon.AMMO_556;
            case NINE_MM -> Icon.AMMO_9MM;
            case FIFTY_AE -> Icon.AMMO_50AE;
        };
    }

    private static AmmoType storedAmmoType(CompoundTag data) {
        int tag = data.contains("taczport_glock_ammo")
                ? data.getIntOr("taczport_glock_ammo", 0)
                : data.getCompoundOrEmpty("PublicBukkitValues").getByte("taczport:glock_ammo").orElse((byte) 0);
        return AmmoType.fromStorageTag(tag);
    }

    private static CustomModelData previewData(ItemStack stack, Screen screen, WorkbenchCrafting bench) {
        // A workbench's result has display data and a craft token, without the owned item's NBT.
        if (!(screen instanceof HopperScreen hopper)
                || hopper.getMenu().getSlot(WorkbenchCrafting.RESULT_SLOT).getItem() != stack
                || !bench.title.equals(hopper.getTitle().getString())) {
            return null;
        }
        var model = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        String marker = model == null ? null : model.getString(0);
        if (marker == null || !marker.startsWith(CraftClick.MARKER)
                || marker.length() != CraftClick.MARKER.length() + 36) {
            return null;
        }
        try {
            UUID.fromString(marker.substring(CraftClick.MARKER.length()));
            return model;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private enum Icon {
        EXP3(GunType.M4A1_OPTIC_ID, "attachment", 64),
        STOCK(GunType.M4A1_STOCK_ID, "attachment", 64),
        HK_STOCK(GunType.HK416D_STOCK_ID, "attachment", 64),
        AMMO_556(AmmoType.NATO_556.packId, "ammo", 32),
        AMMO_9MM(AmmoType.NINE_MM.packId, "ammo", 32),
        AMMO_50AE(AmmoType.FIFTY_AE.packId, "ammo", 32),
        GLOCK_17(GunType.GLOCK_17.packId, "gun", 64),
        DEAGLE(GunType.DEAGLE.packId, "gun", 64),
        M4A1(GunType.M4A1.packId, "gun", 64),
        // In the fixed pack, the HK416D display definition references the A5 slot image.
        HK416D("tacz:hk416a5", "gun", 64),
        B93R("tacz:b93r_slot", "gun", 64);

        private final String assetId;
        private final String folder;
        private final int size;
        private final Identifier textureId;

        Icon(String assetId, String category, int size) {
            this.assetId = assetId;
            this.folder = "textures/" + category + "/slot/";
            this.size = size;
            this.textureId = Identifier.fromNamespaceAndPath("taczport",
                    "external_" + Identifier.parse(assetId).getPath() + "_icon");
        }
    }
}
