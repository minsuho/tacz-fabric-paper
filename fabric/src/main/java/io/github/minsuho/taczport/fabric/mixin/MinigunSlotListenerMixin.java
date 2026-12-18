package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.GlockSingleplayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class MinigunSlotListenerMixin {
    @Unique
    private ContainerListener taczport$minigunListener;

    @Inject(method = "initMenu", at = @At("TAIL"))
    private void taczport$listenForInventorySync(AbstractContainerMenu menu, CallbackInfo ci) {
        // Vanilla swaps can edit a slot directly instead of going through Inventory.setItem.
        if (taczport$minigunListener == null) {
            taczport$minigunListener = GlockSingleplayer.minigunSlotListener((ServerPlayer) (Object) this);
        }
        menu.addSlotListener(taczport$minigunListener);
    }
}
