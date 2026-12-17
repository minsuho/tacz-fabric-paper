package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.gunpack.GunPackIcons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
abstract class GunPackGuiIconMixin {
    @Inject(method = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;"
            + "Lnet/minecraft/world/item/ItemStack;III)V", at = @At("HEAD"), cancellable = true)
    private void taczport$gunPackIcon(LivingEntity entity, Level level, ItemStack stack, int x, int y, int seed,
                                        CallbackInfo ci) {
        var icon = GunPackIcons.textureFor(stack, Minecraft.getInstance().gui.screen());
        if (icon != null) {
            var graphics = (GuiGraphicsExtractor) (Object) this;
            // The icon lookup only returns an iron nugget texture for recognized ammunition.
            if (stack.is(Items.IRON_NUGGET)) {
                // Leave room for the vanilla count while keeping the full texture inside the slot.
                graphics.blit(icon, x, y, x + 15, y + 15, 0, 1, 0, 1);
            } else if (stack.getCount() > 1) {
                // Keep the existing count clearance for other pack icons.
                graphics.blit(icon, x + 2, y - 1, x + 13, y + 10, 0, 1, 0, 1);
            } else {
                graphics.blit(icon, x, y, x + 16, y + 16, 0, 1, 0, 1);
            }
            ci.cancel();
        }
    }
}
