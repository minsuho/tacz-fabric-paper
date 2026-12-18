package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import io.github.minsuho.taczport.gun.RefitSession;
import io.github.minsuho.taczport.protocol.RefitClick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.HopperMenu;

import java.util.UUID;

public final class RefitClient {
    private RefitClient() {
    }

    public static boolean click(AbstractContainerMenu menu, int slot, int button, ContainerInput input) {
        if (!(menu instanceof HopperMenu)) {
            return false;
        }
        if (WorkbenchClient.click(menu, slot, button, input)) {
            return true;
        }
        if (!ClientPlayNetworking.canSend(PortPayloads.RefitClickPayload.TYPE)) {
            return false;
        }
        var model = menu.getSlot(RefitSession.OPTIC_SLOT).getItem().get(DataComponents.CUSTOM_MODEL_DATA);
        String marker = model == null ? null : model.getString(0);
        if (marker == null || !marker.startsWith(RefitClick.MARKER)) {
            return false;
        }
        if (input == ContainerInput.PICKUP && button == 0 && slot >= 0 && slot < menu.slots.size()
                && menu.getCarried().isEmpty()) {
            try {
                var token = UUID.fromString(marker.substring(RefitClick.MARKER.length()));
                GlockPackRender.clearScoutZoom();
                ClientPlayNetworking.send(new PortPayloads.RefitClickPayload(new RefitClick(token, slot)));
            } catch (IllegalArgumentException ignored) {
                // A malformed display marker cannot authorize an exchange.
            }
        }
        return true;
    }

    static boolean available() {
        return ClientPlayNetworking.canSend(PortPayloads.RefitClickPayload.TYPE);
    }
}
