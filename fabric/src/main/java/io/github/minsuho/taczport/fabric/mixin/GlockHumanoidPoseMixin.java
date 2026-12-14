package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.gunpack.GlockObserverPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
abstract class GlockHumanoidPoseMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void taczport$poseGlockArms(HumanoidRenderState humanoid, CallbackInfo ci) {
        if (!(humanoid instanceof AvatarRenderState state)) {
            return;
        }
        GlockObserverPose pose = GlockObserverPose.get(state);
        if (pose != null) {
            pose.poseArms((HumanoidModel<?>) (Object) this, state.mainArm);
        }
    }
}
