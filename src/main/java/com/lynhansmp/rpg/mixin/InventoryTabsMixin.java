package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.client.InventoryTabs;
import com.lynhansmp.rpg.client.InventoryTabsState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds Creative-style Inventory/Stats tabs to the survival inventory screen. */
@Mixin(InventoryScreen.class)
public abstract class InventoryTabsMixin implements InventoryTabsState {
    @Shadow @Final private RecipeBookComponent recipeBookComponent;
    @Unique
    private boolean lynhansmp$statsTab;
    @Unique
    private boolean lynhansmp$recipeBookWasVisible;

    @Override
    public boolean lynhansmp$isStatsTab() {
        return lynhansmp$statsTab;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void lynhansmp$applyStatsLayout(CallbackInfo ci) {
        if (!lynhansmp$statsTab) return;
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        InventoryScreen inventory = (InventoryScreen) (Object) this;
        screen.lynhansmp$setTopPos(InventoryTabs.statsTopPos(inventory.height));
        if (recipeBookComponent.isVisible()) {
            ((RecipeBookComponentAccessor) recipeBookComponent).lynhansmp$setVisible(false);
        }
    }

    @Inject(method = "renderLabels", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$hideLabelsOnStats(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (lynhansmp$statsTab) ci.cancel();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void lynhansmp$renderStatsTooltip(GuiGraphics graphics, int mouseX, int mouseY, float partialTick,
                                               CallbackInfo ci) {
        if (!lynhansmp$statsTab) return;
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        InventoryTabs.renderStatsTooltip(graphics, screen.lynhansmp$leftPos(), screen.lynhansmp$topPos(),
                mouseX, mouseY);
    }

    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$renderBackground(GuiGraphics graphics, float partialTick, int mouseX, int mouseY,
                                            CallbackInfo ci) {
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        int leftPos = screen.lynhansmp$leftPos();
        int topPos = screen.lynhansmp$topPos();
        InventoryTabs.renderUnselectedTab(graphics, leftPos, topPos, lynhansmp$statsTab);
        if (lynhansmp$statsTab) {
            InventoryTabs.renderStatsBackground(graphics, leftPos, topPos);
            InventoryTabs.renderSelectedTab(graphics, leftPos, topPos, true);
            ci.cancel();
        }
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void lynhansmp$renderSelectedTab(GuiGraphics graphics, float partialTick, int mouseX, int mouseY,
                                             CallbackInfo ci) {
        if (lynhansmp$statsTab) return;
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        InventoryTabs.renderSelectedTab(graphics, screen.lynhansmp$leftPos(), screen.lynhansmp$topPos(), false);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$mouseClicked(double mouseX, double mouseY, int button,
                                        CallbackInfoReturnable<Boolean> cir) {
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        int leftPos = screen.lynhansmp$leftPos();
        int tabY = InventoryTabs.tabY(screen.lynhansmp$topPos(), lynhansmp$statsTab);
        if (InventoryTabs.inside(mouseX, mouseY, InventoryTabs.inventoryTabX(leftPos), tabY)) {
            lynhansmp$setStatsTab(false);
            cir.setReturnValue(true);
        } else if (InventoryTabs.inside(mouseX, mouseY, InventoryTabs.statsTabX(leftPos), tabY)) {
            lynhansmp$setStatsTab(true);
            cir.setReturnValue(true);
        }
    }

    @Unique
    private void lynhansmp$setStatsTab(boolean active) {
        if (lynhansmp$statsTab == active) return;
        lynhansmp$statsTab = active;
        InventoryScreen screen = (InventoryScreen) (Object) this;
        AbstractContainerScreenAccessor access = (AbstractContainerScreenAccessor) this;
        access.lynhansmp$setTopPos(active
                ? InventoryTabs.statsTopPos(screen.height)
                : (screen.height - access.lynhansmp$imageHeight()) / 2);
        if (active) {
            lynhansmp$recipeBookWasVisible = recipeBookComponent.isVisible();
            if (lynhansmp$recipeBookWasVisible) {
                ((RecipeBookComponentAccessor) recipeBookComponent).lynhansmp$setVisible(false);
            }
        } else if (lynhansmp$recipeBookWasVisible && !recipeBookComponent.isVisible()) {
            ((RecipeBookComponentAccessor) recipeBookComponent).lynhansmp$setVisible(true);
        }
    }

    @Inject(method = "hasClickedOutside", at = @At("RETURN"), cancellable = true)
    private void lynhansmp$hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton,
                                             CallbackInfoReturnable<Boolean> cir) {
        if (!lynhansmp$statsTab) return;
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        int leftPos = screen.lynhansmp$leftPos();
        int topPos = screen.lynhansmp$topPos();
        int top = topPos - 55;
        boolean outside = mouseX < leftPos || mouseX >= leftPos + screen.lynhansmp$imageWidth()
                || mouseY < top || mouseY >= topPos + screen.lynhansmp$imageHeight();
        cir.setReturnValue(outside);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$keyPressed(int keyCode, int scanCode, int modifiers,
                                      CallbackInfoReturnable<Boolean> cir) {
        if (lynhansmp$statsTab && keyCode != 256 && keyCode != 69) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$charTyped(char codePoint, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (lynhansmp$statsTab) cir.setReturnValue(false);
    }

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$slotClicked(Slot slot, int slotId, int mouseButton, ClickType type, CallbackInfo ci) {
        if (lynhansmp$statsTab && slot != null && !InventoryTabs.isVisibleSlot(slot)) ci.cancel();
    }
}
