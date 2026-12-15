package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class OpticCrosshairMixin {
    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void taczport$useOpticReticle(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (client.getCameraEntity() == client.player && client.options.getCameraType().isFirstPerson()
                && GlockPackRender.showsOpticReticle(client.player)) {
            ci.cancel();
        }
    }
}
