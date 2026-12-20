package io.github.minsuho.taczport.fabric.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.minsuho.taczport.fabric.gunpack.GlockObserverPose;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerItemInHandLayer.class)
abstract class GlockHeldItemMixin extends ItemInHandLayer<AvatarRenderState, PlayerModel> {
    protected GlockHeldItemMixin(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Inject(method = "submitArmWithItem(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lnet/minecraft/client/renderer/item/ItemStackRenderState;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V",
            at = @At("HEAD"), cancellable = true)
    private void taczport$submitGlock(AvatarRenderState state, ItemStackRenderState item, ItemStack stack,
                                     HumanoidArm arm, PoseStack poses, SubmitNodeCollector collector, int light,
                                     CallbackInfo ci) {
        GlockObserverPose pose = GlockObserverPose.get(state);
        if (pose == null) {
            return;
        }
        if (arm != state.mainArm) {
            // Both arms belong to the active gun pose, so suppress the logical offhand item.
            if (!stack.isEmpty()) {
                ci.cancel();
            }
            return;
        }
        poses.pushPose();
        getParentModel().root().translateAndRotate(poses);
        GlockPackRender.submitObserver(pose, poses, collector, light, state.id, stack);
        poses.popPose();
        ci.cancel();
    }
}
