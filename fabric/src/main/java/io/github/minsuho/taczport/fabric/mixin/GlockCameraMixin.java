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
        Minecraft client = Minecraft.getInstance();
        if (client.getCameraEntity() == client.player && client.options.getCameraType().isFirstPerson()) {
            result.setReturnValue(GlockPackRender.worldFov(client.player, result.getReturnValueF(), GlockClient.aiming()));
        }
    }

    @Inject(method = "calculateHudFov", at = @At("RETURN"), cancellable = true)
    private void taczport$handFov(float partialTick, CallbackInfoReturnable<Float> result) {
        Minecraft client = Minecraft.getInstance();
        if (client.getCameraEntity() == client.player && client.options.getCameraType().isFirstPerson()) {
            result.setReturnValue(GlockPackRender.modelFov(client.player, result.getReturnValueF()));
        }
    }
}
