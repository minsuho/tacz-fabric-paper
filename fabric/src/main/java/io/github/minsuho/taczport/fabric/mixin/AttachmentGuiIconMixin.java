package io.github.minsuho.taczport.fabric.mixin;

import io.github.minsuho.taczport.fabric.gunpack.AttachmentPackIcons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
abstract class AttachmentGuiIconMixin {
    @Inject(method = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;"
            + "Lnet/minecraft/world/item/ItemStack;III)V", at = @At("HEAD"), cancellable = true)
    private void taczport$attachmentIcon(LivingEntity entity, Level level, ItemStack stack, int x, int y, int seed,
                                        CallbackInfo ci) {
        var icon = AttachmentPackIcons.textureFor(stack, Minecraft.getInstance().gui.screen());
        if (icon != null) {
            ((GuiGraphicsExtractor) (Object) this).blit(icon, x, y, x + 16, y + 16, 0, 1, 0, 1);
            ci.cancel();
        }
    }
}
