package io.github.minsuho.taczport.fabric.gunpack;

import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class GlockObserverPose {
    private static final RenderStateDataKey<GlockObserverPose> KEY = RenderStateDataKey.create();
    private final GlockPackRender.Pose frame;
    private final Matrix4f[] bones;
    private final Matrix4f gun;
    private final Matrix4f grip;
    private final GlockPackRender.ObserverSmoke smoke;

    GlockObserverPose(GlockPackRender.Pose frame, Matrix4f[] bones, AvatarRenderState state,
                      GlockPackRender.ObserverSmoke smoke) {
        this.frame = frame;
        this.bones = bones;
        this.smoke = smoke;
        float aim = frame.aim();
        float side = frame.leftHanded() ? 1f : -1f;
        float yaw = Math.clamp(state.yRot, -65f, 65f) * Mth.DEG_TO_RAD;
        float pitch = Math.clamp(state.xRot, -50f, 60f) * Mth.DEG_TO_RAD;
        float scale = frame.model().thirdScale();
        Vector3f locator = frame.model().thirdHand();
        boolean longGun = frame.model().foregrip() >= 0;
        // Minecraft model pixels have Y down. The rig has Y up and uses its right-handed gun as the source.
        gun = new Matrix4f().translation(side * Mth.lerp(aim, .7f, .25f), state.isCrouching ? 3.2f : 0f, 0f)
                .rotateY(yaw * Mth.lerp(aim, .36f, .66f))
                .rotateX(pitch * Mth.lerp(aim, .4f, .7f))
                .translate(0, Mth.lerp(aim, longGun ? 7.2f : 6f, -1.5f),
                        -Mth.lerp(aim, longGun ? 6f : 7.65f, longGun ? 7.2f : 9.1f))
                .rotateX(Mth.lerp(aim, .30f, 0f))
                .rotateY(longGun ? side * Mth.lerp(aim, .38f, .16f) : 0f)
                .scale(side * scale, -scale, scale)
                .translate(-locator.x, -locator.y, -locator.z);
        grip = new Matrix4f(gun).mul(bones[frame.model().thirdGrip()]);
    }

    static void set(AvatarRenderState state, GlockObserverPose pose) {
        ((FabricRenderState) state).setData(KEY, pose);
    }

    public static GlockObserverPose get(AvatarRenderState state) {
        return ((FabricRenderState) state).getData(KEY);
    }

    GlockPackRender.Pose frame() {
        return frame;
    }

    Matrix4f[] bones() {
        return bones;
    }

    Matrix4f gun() {
        return gun;
    }

    GlockPackRender.ObserverSmoke smoke() {
        return smoke;
    }

    public void poseArms(HumanoidModel<?> model, HumanoidArm primary) {
        poseArm(model.getArm(primary), primary, true);
        poseArm(model.getArm(primary.getOpposite()), primary.getOpposite(), false);
    }

    private void poseArm(ModelPart arm, HumanoidArm side, boolean primary) {
        Vector3f locator = frame.model().thirdHand();
        // Both native arm meshes have their inside face one pixel from their shoulder pivot.
        float innerX = side == HumanoidArm.RIGHT ? 1f : -1f;
        int foregrip = frame.model().foregrip();
        Vector3f palm;
        if (!primary && foregrip >= 0) {
            // The support hand wraps the handguard ahead of the magazine.
            Vector3f contact = new Vector3f(frame.model().bones().get(foregrip).pivot()).add(-1.05f, .8f, 2.9f);
            palm = gun.transformPosition(bones[foregrip].transformPosition(contact));
        } else {
            palm = grip.transformPosition(new Vector3f(locator)
                    .add(primary ? .65f : -.65f, primary ? -1.45f : -2.15f, 2.65f));
        }
        palm.sub(arm.x, arm.y, arm.z);

        // Point the inside face at the upper grip, leaving the sleeve and hand on its own side.
        float reach = Mth.sqrt(palm.x * palm.x + palm.z * palm.z);
        float yaw = (float) Mth.atan2(-palm.x, -palm.z)
                + (float) Math.asin(Math.clamp(innerX / Math.max(reach, 1f), -1f, 1f));
        float forward = Mth.sqrt(Math.max(0f, reach * reach - innerX * innerX));
        // Use the upper edge of the inside face; centering the whole hand here would cover the slide.
        float upperEdge = primary ? 1.35f : 1.65f;
        float length = Mth.sqrt(forward * forward + palm.y * palm.y);
        float towardGrip = (float) Mth.atan2(-forward, palm.y);
        float edgeAngle = (float) Math.asin(Math.clamp(upperEdge / Math.max(length, 1f), 0f, 1f));
        arm.setRotation(towardGrip + edgeAngle, yaw, 0f);
    }
}
