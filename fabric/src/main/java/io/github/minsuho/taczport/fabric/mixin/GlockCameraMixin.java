package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.GlockClient;
import io.github.minsuho.taczport.fabric.KillHudClock;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
abstract class GlockCameraMixin {
    @Shadow private float xRot;
    @Shadow private float yRot;
    @Unique private final Quaternionf taczport$inspectRotation = new Quaternionf();
    @Unique private final Matrix4f taczport$inspectView = new Matrix4f();

    @Inject(method = "update", at = @At("HEAD"))
    private void taczport$inspectCameraFrame(DeltaTracker delta, CallbackInfo ci) {
        var client = Minecraft.getInstance();
        // Camera.update runs before GameRenderer.extract records the current frame.
        GlockPackRender.beginCameraFovFrame(client, KillHudClock.eventNanos(System.nanoTime(), client.isPaused()));
        GlockClient.applyViewRecoil(client);
        GlockPackRender.beginInspectCameraFrame(client);
    }

    @ModifyArg(method = "createCullFrustum", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/culling/Frustum;<init>(Lorg/joml/Matrix4fc;Lorg/joml/Matrix4f;)V"),
            index = 0)
    private Matrix4fc taczport$inspectCullRotation(Matrix4fc vanilla) {
        return GlockPackRender.inspectWorldRotation(xRot, yRot, taczport$inspectRotation)
                ? taczport$inspectView.rotation(taczport$inspectRotation.conjugate()) : vanilla;
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void taczport$inspectRenderRotation(CameraRenderState state, DeltaTracker delta, CallbackInfo ci) {
        // The hand pass cancels this view matrix and applies the authored hand rotation separately.
        // Leave the live camera angles alone so visual motion never changes input or targeting.
        if (state.isFirstPerson && GlockPackRender.inspectWorldRotation(state.xRot, state.yRot, state.orientation)) {
            state.viewRotationMatrix.rotation(state.orientation.conjugate(taczport$inspectRotation));
        }
    }

    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void taczport$aimFov(float partialTick, CallbackInfoReturnable<Float> result) {
        Minecraft client = Minecraft.getInstance();
        var player = client.player;
        if (player != null && !player.isSpectator() && client.getCameraEntity() == player
                && client.options.getCameraType().isFirstPerson()) {
            result.setReturnValue(GlockPackRender.worldFov(player, result.getReturnValueF(), GlockClient.aiming(), partialTick));
        }
    }

    @Inject(method = "calculateHudFov", at = @At("RETURN"), cancellable = true)
    private void taczport$handFov(float partialTick, CallbackInfoReturnable<Float> result) {
        Minecraft client = Minecraft.getInstance();
        var player = client.player;
        if (player != null && !player.isSpectator() && client.getCameraEntity() == player
                && client.options.getCameraType().isFirstPerson()) {
            result.setReturnValue(GlockPackRender.modelFov(player, result.getReturnValueF(), partialTick));
        }
    }
}
