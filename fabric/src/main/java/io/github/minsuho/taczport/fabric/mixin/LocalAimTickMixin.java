package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.GlockClient;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
abstract class LocalAimTickMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void taczport$tickAim(CallbackInfo ci) {
        GlockClient.tickLocalAim((LocalPlayer) (Object) this);
    }
}
