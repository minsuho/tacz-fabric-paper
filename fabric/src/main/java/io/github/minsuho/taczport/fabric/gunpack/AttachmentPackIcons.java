package io.github.minsuho.taczport.fabric.gunpack;

import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.WorkbenchCrafting;
import io.github.minsuho.taczport.protocol.CraftClick;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.HopperScreen;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public final class AttachmentPackIcons {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static final Map<Icon, TextureResources> TEXTURES = new EnumMap<>(Icon.class);
    private static final int PACK_ICON_SIZE = 64;

    private AttachmentPackIcons() {
    }

    static void load(Minecraft client, Path directory) {
        for (Icon icon : Icon.values()) {
            TextureResources texture = null;
            try {
                Path file = GunPackModel.resource(directory.toRealPath(), "assets", icon.attachmentId,
                        "textures/attachment/slot/", ".png");
                texture = GlockPackRender.attachmentTexture(file, PACK_ICON_SIZE, PACK_ICON_SIZE,
                        "TaCZ external attachment icon " + icon.attachmentId);
                client.getTextureManager().registerProvider(icon.textureId, new ExternalTextureProvider(texture));
                TEXTURES.put(icon, texture);
                LOGGER.info("Loaded external TaCZ slot icon {}", icon.attachmentId);
            } catch (IOException | RuntimeException error) {
                if (texture != null) {
                    texture.close();
                }
                LOGGER.warn("Could not load the external TaCZ slot icon {}: {}", icon.attachmentId, error.toString());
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

    public static Identifier textureFor(ItemStack stack, Screen screen) {
        if (TEXTURES.isEmpty() || stack.getCount() != 1) {
            return null;
        }
        Icon icon;
        if (stack.is(Items.AMETHYST_SHARD)) {
            icon = Icon.EXP3;
        } else if (stack.is(Items.BRICK)) {
            icon = Icon.STOCK;
        } else {
            return null;
        }
        if (!TEXTURES.containsKey(icon)) {
            return null;
        }
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom != null) {
            var data = custom.copyTag();
            String attachment = data.contains("taczport_attachment")
                    ? data.getStringOr("taczport_attachment", "")
                    : data.getCompoundOrEmpty("PublicBukkitValues").getStringOr("taczport:attachment", "");
            return icon.attachmentId.equals(attachment) ? icon.textureId : null;
        }
        return isWorkbenchPreview(stack, screen) ? icon.textureId : null;
    }

    private static boolean isWorkbenchPreview(ItemStack stack, Screen screen) {
        // The server's display stack carries a crafting token in place of the real attachment data.
        if (!(screen instanceof HopperScreen hopper)
                || hopper.getMenu().getSlot(WorkbenchCrafting.RESULT_SLOT).getItem() != stack
                || !WorkbenchCrafting.EXP3.title.equals(hopper.getTitle().getString())) {
            return false;
        }
        var model = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        String marker = model == null ? null : model.getString(0);
        if (marker == null || !marker.startsWith(CraftClick.MARKER)
                || marker.length() != CraftClick.MARKER.length() + 36) {
            return false;
        }
        try {
            UUID.fromString(marker.substring(CraftClick.MARKER.length()));
            return true;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private enum Icon {
        EXP3(GunType.M4A1_OPTIC_ID, "external_sight_exp3_icon"),
        STOCK(GunType.M4A1_STOCK_ID, "external_stock_m4ss_icon");

        private final String attachmentId;
        private final Identifier textureId;

        Icon(String attachmentId, String textureId) {
            this.attachmentId = attachmentId;
            this.textureId = Identifier.fromNamespaceAndPath("taczport", textureId);
        }
    }
}
