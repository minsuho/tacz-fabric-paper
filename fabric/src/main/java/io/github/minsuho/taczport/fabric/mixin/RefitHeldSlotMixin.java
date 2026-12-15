package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.FabricRefitMenu;
import io.github.minsuho.taczport.fabric.GlockSingleplayer;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class RefitHeldSlotMixin {
    @Shadow public ServerPlayer player;

    @Inject(method = "handleSetCarriedItem", at = @At("RETURN"))
    private void taczport$invalidateRefit(ServerboundSetCarriedItemPacket packet, CallbackInfo callback) {
        FabricRefitMenu.heldSlotChanged(player);
        GlockSingleplayer.heldSlotChanged(player);
    }
}
