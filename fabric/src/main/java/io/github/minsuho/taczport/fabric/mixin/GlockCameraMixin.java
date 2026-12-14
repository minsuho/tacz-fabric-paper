package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.GlockClient;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
abstract class GlockCameraMixin {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void taczport$aimFov(float partialTick, CallbackInfoReturnable<Float> result) {
        if (GlockClient.aiming() && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            result.setReturnValue(result.getReturnValueF() * GlockPackRender.aimFovMultiplier());
        }
    }
}
