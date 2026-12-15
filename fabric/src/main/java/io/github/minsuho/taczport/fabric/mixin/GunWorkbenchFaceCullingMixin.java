package io.github.minsuho.taczport.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.minsuho.taczport.fabric.gunpack.GunWorkbenchPackModel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.AltModelBlockRendererImpl", remap = false)
abstract class GunWorkbenchFaceCullingMixin {
    @Shadow private BlockAndTintGetter level;
    @Shadow @Final private BlockPos.MutableBlockPos scratchPos;

    @WrapOperation(method = "shouldCullFace", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z"))
    private boolean taczport$showFacesAdjacentToWorkbench(BlockState state, BlockState neighbor, Direction face,
                                                         Operation<Boolean> original) {
        // Model gaps expose the neighboring faces that a solid vanilla barrel would cover.
        return neighbor.is(Blocks.BARREL) && GunWorkbenchPackModel.hasWorkbenchMesh(level, scratchPos)
                || original.call(state, neighbor, face);
    }
}
