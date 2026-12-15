package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.gunpack.WorkbenchRenderData;
import io.github.minsuho.taczport.gun.WorkbenchCrafting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BarrelBlockEntity.class)
abstract class GunWorkbenchBarrelMixin extends RandomizableContainerBlockEntity implements WorkbenchRenderData {
    @Unique private static final String WORKBENCH_VISUAL_TAG = "taczport:gun_workbench_visual";
    @Unique private boolean taczport$gunWorkbench;

    protected GunWorkbenchBarrelMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        var tag = super.getUpdateTag(registries);
        if (getCustomName() != null && getCustomName().getContents() instanceof TranslatableContents name
                && WorkbenchCrafting.M4A1.benchName.equals(name.getKey())) {
            tag.putBoolean(WORKBENCH_VISUAL_TAG, true);
        }
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void taczport$readWorkbenchVisual(ValueInput input, CallbackInfo callback) {
        boolean gunWorkbench = input.getBooleanOr(WORKBENCH_VISUAL_TAG, false);
        if (getLevel() == null) {
            taczport$gunWorkbench = gunWorkbench;
        } else {
            taczport$setGunWorkbench(gunWorkbench);
        }
    }

    @Override
    public Object getRenderData() {
        return taczport$gunWorkbench ? Boolean.TRUE : null;
    }

    @Override
    public void taczport$setGunWorkbench(boolean gunWorkbench) {
        if (taczport$gunWorkbench != gunWorkbench && getLevel() instanceof ClientLevel client) {
            taczport$gunWorkbench = gunWorkbench;
            var section = SectionPos.of(getBlockPos());
            client.setSectionDirtyWithNeighbors(section.x(), section.y(), section.z());
        }
    }
}
