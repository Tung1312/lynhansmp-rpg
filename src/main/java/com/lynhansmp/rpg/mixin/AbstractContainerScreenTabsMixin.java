package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.client.InventoryTabs;
import com.lynhansmp.rpg.client.InventoryTabsState;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides crafting/armor slots and recipe widgets on the Stats tab while keeping other HUD overlays alive. */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenTabsMixin {
    @Unique
    private boolean lynhansmp$isStatsTab() {
        return (Object) this instanceof InventoryScreen
                && ((InventoryTabsState) this).lynhansmp$isStatsTab();
    }

    @Inject(method = "renderSlot(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;)V",
            at = @At("HEAD"), cancellable = true)
    private void lynhansmp$hideHiddenSlots(net.minecraft.client.gui.GuiGraphics graphics, Slot slot,
                                           CallbackInfo ci) {
        if (lynhansmp$isStatsTab() && !InventoryTabs.isVisibleSlot(slot)) {
            ci.cancel();
        }
    }

    @Inject(method = "renderSlotHighlight(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;IIF)V",
            at = @At("HEAD"), cancellable = true)
    private void lynhansmp$hideHiddenSlotHighlight(net.minecraft.client.gui.GuiGraphics graphics, Slot slot,
                                                   int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (lynhansmp$isStatsTab() && !InventoryTabs.isVisibleSlot(slot)) {
            ci.cancel();
        }
    }

    @Inject(method = "renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;II)V",
            at = @At("HEAD"), cancellable = true)
    private void lynhansmp$hideHiddenSlotTooltip(net.minecraft.client.gui.GuiGraphics graphics,
                                                 int mouseX, int mouseY, CallbackInfo ci) {
        if (!lynhansmp$isStatsTab()) return;
        Slot hovered = ((AbstractContainerScreenAccessor) this).lynhansmp$hoveredSlot();
        if (hovered != null && !InventoryTabs.isVisibleSlot(hovered)) {
            ci.cancel();
        }
    }

    @Redirect(method = "render",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/Renderable;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private void lynhansmp$hideRecipeWidgets(Renderable renderable, net.minecraft.client.gui.GuiGraphics graphics,
                                             int mouseX, int mouseY, float partialTick) {
        if (lynhansmp$isStatsTab()) return;
        renderable.render(graphics, mouseX, mouseY, partialTick);
    }
}
