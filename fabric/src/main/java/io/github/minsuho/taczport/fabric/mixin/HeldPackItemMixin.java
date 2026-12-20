package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.gunpack.HeldPackItem;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemModelResolver.class)
abstract class HeldPackItemMixin {
    @Inject(method = "appendItemLayers", at = @At("HEAD"), cancellable = true)
    private void taczport$appendHeldItem(ItemStackRenderState state, ItemStack stack, ItemDisplayContext context,
                                       Level level, ItemOwner owner, int seed, CallbackInfo ci) {
        if (HeldPackItem.append(state, stack, context)) {
            ci.cancel();
        }
    }
}
