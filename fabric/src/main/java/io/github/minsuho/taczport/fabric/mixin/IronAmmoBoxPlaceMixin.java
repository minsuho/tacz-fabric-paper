package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.FabricIronAmmoBox;
import io.github.minsuho.taczport.fabric.FabricCreativeAmmoBox;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class IronAmmoBoxPlaceMixin {
    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void taczport$keepAmmoBoxInInventory(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> result) {
        if (FabricCreativeAmmoBox.read(context.getItemInHand()) != null || FabricIronAmmoBox.isBox(context.getItemInHand())) {
            result.setReturnValue(InteractionResult.FAIL);
        }
    }
}
