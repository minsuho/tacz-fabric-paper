package io.github.minsuho.taczport.fabric.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
abstract class GlockFirstPersonMixin {
    @Inject(method = "submitHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void taczport$submitGunAndArms(float partialTick, PoseStack poses, SubmitNodeCollector collector,
                                          PlayerRenderState player, FirstPersonHandsAndItemsRenderState hands,
                                          CallbackInfo ci) {
        if (player.avatarRenderState != null && !hands.isScoping
                && GlockPackRender.submitFirstPerson(Minecraft.getInstance().player, hands.mainHandItem,
                poses, collector, player.avatarRenderState.lightCoords, partialTick)) {
            ci.cancel();
        }
    }
}
