package io.github.minsuho.taczport.fabric.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CustomData.class)
public interface CustomDataAccessor {
    /** Read-only access. Use CustomData.update to change the component. */
    @Accessor("tag")
    CompoundTag taczport$tag();
}
