package com.lynhansmp.rpg.mixin;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets the Curios panel shift its slots to the custom inventory header line. */
@Mixin(Slot.class)
public interface SlotAccessor {
    @Mutable
    @Accessor("y")
    void lynhansmp$setY(int y);
}
