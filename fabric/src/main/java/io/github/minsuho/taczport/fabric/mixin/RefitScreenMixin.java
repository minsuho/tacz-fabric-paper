package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.RefitClient;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
abstract class RefitScreenMixin {
    @Shadow public abstract AbstractContainerMenu getMenu();

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void taczport$refitClick(SlotWidget widget, int slot, int button, ContainerInput input, CallbackInfo ci) {
        int rawSlot = widget == null ? slot : widget.slot().index;
        if (RefitClient.click(getMenu(), rawSlot, button, input)) {
            ci.cancel();
        }
    }
}
