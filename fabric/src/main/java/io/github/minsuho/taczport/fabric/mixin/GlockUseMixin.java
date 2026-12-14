package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.GlockClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class GlockUseMixin {
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void taczport$suppressVanillaUse(CallbackInfo ci) {
        if (GlockClient.controlsUse((Minecraft) (Object) this)) {
            ci.cancel();
        }
    }
}
