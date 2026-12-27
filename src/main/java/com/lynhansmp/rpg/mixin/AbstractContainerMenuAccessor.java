package com.lynhansmp.rpg.mixin;

import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Exposes slot bookkeeping and stack moving for the inventory slot removal mixin. */
@Mixin(AbstractContainerMenu.class)
public interface AbstractContainerMenuAccessor {
    @Accessor("lastSlots")
    NonNullList<ItemStack> lynhansmp$lastSlots();

    @Accessor("remoteSlots")
    NonNullList<ItemStack> lynhansmp$remoteSlots();

    @Invoker("moveItemStackTo")
    boolean lynhansmp$moveItemStackTo(ItemStack stack, int startIndex, int endIndex, boolean fromLast);

    @Invoker("addSlot")
    net.minecraft.world.inventory.Slot lynhansmp$addSlot(net.minecraft.world.inventory.Slot slot);
}
