package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
abstract class GlockAvatarPoseMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"))
    private void taczport$heldPose(Avatar player, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        if (!GlockPackRender.observerHolding(player.getId(), player.getMainHandItem())) {
            return;
        }
        if (state.mainArm == HumanoidArm.RIGHT) {
            state.rightArmPose = HumanoidModel.ArmPose.CROSSBOW_HOLD;
        } else {
            state.leftArmPose = HumanoidModel.ArmPose.CROSSBOW_HOLD;
        }
    }
}
