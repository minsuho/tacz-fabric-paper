package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import io.github.minsuho.taczport.gun.RefitSession;
import io.github.minsuho.taczport.protocol.RefitClick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;

import java.util.UUID;

public final class RefitClient {
    private RefitClient() {
    }

    static void register() {
        // Advertising this receiver lets servers choose the larger refit layout. No message is needed.
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.RefitLaserLayoutPayload.TYPE, (payload, context) -> {});
    }

    public static boolean click(AbstractContainerMenu menu, int slot, int button, ContainerInput input) {
        if (!supportsMenu(menu)) {
            return false;
        }
        if (menu instanceof HopperMenu && WorkbenchClient.click(menu, slot, button, input)) {
            return true;
        }
        if (!ClientPlayNetworking.canSend(PortPayloads.RefitClickPayload.TYPE)) {
            return false;
        }
        String marker = refitMarker(menu);
        if (marker == null) {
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

    public static boolean isRefitScreen(Screen screen) {
        return screen instanceof AbstractContainerScreen<?> container && supportsMenu(container.getMenu())
                && refitMarker(container.getMenu()) != null;
    }

    private static boolean supportsMenu(AbstractContainerMenu menu) {
        return menu instanceof HopperMenu || menu instanceof ChestMenu && menu.getType() == MenuType.GENERIC_9x1;
    }

    private static String refitMarker(AbstractContainerMenu menu) {
        var model = menu.getSlot(RefitSession.OPTIC_SLOT).getItem().get(DataComponents.CUSTOM_MODEL_DATA);
        String marker = model == null ? null : model.getString(0);
        return marker != null && marker.startsWith(RefitClick.MARKER) ? marker : null;
    }

    static boolean available() {
        return ClientPlayNetworking.canSend(PortPayloads.RefitClickPayload.TYPE);
    }
}
