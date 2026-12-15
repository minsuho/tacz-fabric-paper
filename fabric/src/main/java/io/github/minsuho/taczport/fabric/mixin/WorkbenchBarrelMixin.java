package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.gunpack.WorkbenchRenderData;
import io.github.minsuho.taczport.gun.WorkbenchCrafting;
import io.github.minsuho.taczport.gun.WorkbenchKind;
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
abstract class WorkbenchBarrelMixin extends RandomizableContainerBlockEntity implements WorkbenchRenderData {
    @Unique private static final String GUN_WORKBENCH_TAG = "taczport:gun_workbench_visual";
    @Unique private static final String WORKBENCH_KIND_TAG = "taczport:workbench_visual_kind";
    @Unique private WorkbenchKind taczport$kind = WorkbenchKind.NONE;

    protected WorkbenchBarrelMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        var tag = super.getUpdateTag(registries);
        if (getCustomName() != null && getCustomName().getContents() instanceof TranslatableContents name) {
            var kind = WorkbenchKind.forBench(WorkbenchCrafting.forBench(name.getKey()));
            if (kind == WorkbenchKind.GUN) {
                tag.putBoolean(GUN_WORKBENCH_TAG, true);
            } else if (kind != WorkbenchKind.NONE) {
                tag.putInt(WORKBENCH_KIND_TAG, kind.wireId());
            }
        }
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void taczport$readWorkbenchVisual(ValueInput input, CallbackInfo callback) {
        var kind = WorkbenchKind.fromWire(input.getIntOr(WORKBENCH_KIND_TAG, -1));
        if (kind == null) {
            kind = input.getBooleanOr(GUN_WORKBENCH_TAG, false) ? WorkbenchKind.GUN : WorkbenchKind.NONE;
        }
        if (getLevel() == null) {
            taczport$kind = kind;
        } else {
            taczport$setWorkbenchKind(kind);
        }
    }

    @Override
    public Object getRenderData() {
        return taczport$kind == WorkbenchKind.NONE ? null : taczport$kind;
    }

    @Override
    public void taczport$setWorkbenchKind(WorkbenchKind kind) {
        if (taczport$kind != kind && getLevel() instanceof ClientLevel client) {
            taczport$kind = kind;
            var section = SectionPos.of(getBlockPos());
            client.setSectionDirtyWithNeighbors(section.x(), section.y(), section.z());
        }
    }
}
