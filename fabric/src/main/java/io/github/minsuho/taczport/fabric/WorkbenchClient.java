package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.WorkbenchCrafting;
import io.github.minsuho.taczport.protocol.CraftClick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;

import java.util.UUID;

final class WorkbenchClient {
    private WorkbenchClient() {
    }

    static boolean click(AbstractContainerMenu menu, int slot, int button, ContainerInput input) {
        if (!ClientPlayNetworking.canSend(PortPayloads.CraftClickPayload.TYPE)) {
            return false;
        }
        var data = menu.getSlot(WorkbenchCrafting.RESULT_SLOT).getItem().get(DataComponents.CUSTOM_MODEL_DATA);
        String marker = data == null ? null : data.getString(0);
        if (marker == null || !marker.startsWith(CraftClick.MARKER)) {
            return false;
        }
        if (input == ContainerInput.PICKUP && (button == 0 || button == 1)
                && slot == WorkbenchCrafting.RESULT_SLOT && menu.getCarried().isEmpty()) {
            String action = data.getString(button);
            if (action != null && action.startsWith(CraftClick.MARKER)) {
                try {
                    var token = UUID.fromString(action.substring(CraftClick.MARKER.length()));
                    ClientPlayNetworking.send(new PortPayloads.CraftClickPayload(new CraftClick(token)));
                } catch (IllegalArgumentException ignored) {
                    // A malformed preview marker cannot authorize crafting.
                }
            }
        }
        return true;
    }
}
