package com.lynhansmp.rpg.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ResultContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes ItemCombinerMenu slots to mixins targeting subclasses that inherit them. */
@Mixin(ItemCombinerMenu.class)
public interface ItemCombinerMenuAccessor {
    @Accessor("inputSlots")
    Container lynhansmp$inputSlots();

    @Accessor("resultSlots")
    ResultContainer lynhansmp$resultSlots();
}
