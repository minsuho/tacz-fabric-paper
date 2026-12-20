package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.KillHudClock;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GunPackFrameMixin {
    @Inject(method = "extract", at = @At("HEAD"))
    private void taczport$beginPackFrame(CallbackInfo ci) {
        KillHudClock.beginFrame(System.nanoTime(), Minecraft.getInstance().isPaused());
    }

    @Inject(method = "render()V", at = @At("RETURN"))
    private void taczport$endPackFrame(CallbackInfo ci) {
        GlockPackRender.endFrame();
    }
}
