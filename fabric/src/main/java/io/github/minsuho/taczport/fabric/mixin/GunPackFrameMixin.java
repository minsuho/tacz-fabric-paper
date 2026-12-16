package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GunPackFrameMixin {
    @Inject(method = "render()V", at = @At("RETURN"))
    private void taczport$endPackFrame(CallbackInfo ci) {
        GlockPackRender.endFrame();
    }
}
