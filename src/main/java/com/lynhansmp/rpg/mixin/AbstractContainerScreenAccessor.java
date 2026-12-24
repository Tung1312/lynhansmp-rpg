package com.lynhansmp.rpg.mixin;

import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the screen panel geometry and slot state used by our inventory tabs mixins. */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int lynhansmp$leftPos();

    @Accessor("topPos")
    int lynhansmp$topPos();

    @Accessor("topPos")
    void lynhansmp$setTopPos(int topPos);

    @Accessor("imageWidth")
    int lynhansmp$imageWidth();

    @Accessor("imageHeight")
    int lynhansmp$imageHeight();

    @Accessor("menu")
    net.minecraft.world.inventory.AbstractContainerMenu lynhansmp$menu();

    @Accessor("hoveredSlot")
    @Nullable
    Slot lynhansmp$hoveredSlot();

    @Accessor("hoveredSlot")
    void lynhansmp$setHoveredSlot(@Nullable Slot slot);

    @Accessor("draggingItem")
    ItemStack lynhansmp$draggingItem();

    @Accessor("isSplittingStack")
    boolean lynhansmp$isSplittingStack();

    @Accessor("isQuickCrafting")
    boolean lynhansmp$isQuickCrafting();

    @Accessor("quickCraftSlots")
    Set<Slot> lynhansmp$quickCraftSlots();

    @Accessor("quickCraftingRemainder")
    int lynhansmp$quickCraftingRemainder();

    @Accessor("snapbackItem")
    ItemStack lynhansmp$snapbackItem();

    @Accessor("snapbackItem")
    void lynhansmp$setSnapbackItem(ItemStack item);

    @Accessor("snapbackTime")
    long lynhansmp$snapbackTime();

    @Accessor("snapbackStartX")
    int lynhansmp$snapbackStartX();

    @Accessor("snapbackStartY")
    int lynhansmp$snapbackStartY();

    @Accessor("snapbackEnd")
    @Nullable
    Slot lynhansmp$snapbackEnd();
}
