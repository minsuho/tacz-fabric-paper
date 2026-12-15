package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.FabricIronAmmoBox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class IronAmmoBoxClickMixin {
    @Inject(method = "overrideStackedOnOther", at = @At("HEAD"), cancellable = true)
    private void taczport$clickAmmoBox(Slot slot, ClickAction action, Player player, CallbackInfoReturnable<Boolean> result) {
        if (action == ClickAction.SECONDARY && FabricIronAmmoBox.secondaryClick((ItemStack) (Object) this, slot, player)) {
            result.setReturnValue(true);
        }
    }
}
