package io.github.minsuho.taczport.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
abstract class GlockHandBobMixin {
    @WrapOperation(method = "renderItemInHand", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private void taczport$blendWalkWithGlockShot(GameRenderer renderer, CameraRenderState camera, PoseStack poses,
                                               Operation<Void> original, @Local(argsOnly = true) PlayerRenderState player) {
        var hands = player.firstPersonHandsAndItems;
        float weight = hands == null || hands.isScoping ? 1f
                : GlockPackRender.handBobWeight(Minecraft.getInstance().player, hands.mainHandItem);
        if (weight == 1f) {
            original.call(renderer, camera, poses);
            return;
        }

        // Sample vanilla's current walk phase without changing world-camera bob or other held items.
        PoseStack walk = new PoseStack();
        original.call(renderer, camera, walk);
        Matrix4f motion = walk.last().pose();
        Vector3f offset = motion.getTranslation(new Vector3f()).mul(weight);
        Quaternionf rotation = new Quaternionf().slerp(motion.getNormalizedRotation(new Quaternionf()), weight);
        poses.mulPose(new Matrix4f().translation(offset).rotate(rotation));
    }
}
