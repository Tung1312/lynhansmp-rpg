package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.client.InventoryTabs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Replaces the vanilla survival inventory screen with the custom LynhanSMP inventory panel. */
@Mixin(InventoryScreen.class)
public abstract class InventoryTabsMixin {
    @Shadow @Final private RecipeBookComponent recipeBookComponent;

    @Inject(method = "init", at = @At("TAIL"))
    private void lynhansmp$applyInventoryLayout(CallbackInfo ci) {
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        InventoryScreen inventory = (InventoryScreen) (Object) this;
        screen.lynhansmp$setTopPos(InventoryTabs.inventoryTopPos(inventory.height));
        if (recipeBookComponent.isVisible()) {
            ((RecipeBookComponentAccessor) recipeBookComponent).lynhansmp$setVisible(false);
        }
        Screen self = (Screen) (Object) this;
        ((ScreenAccessor) this).lynhansmp$children().removeIf(
                child -> child == recipeBookComponent || child instanceof ImageButton);
        self.renderables.removeIf(
                renderable -> renderable == recipeBookComponent || renderable instanceof ImageButton);
    }

    @Inject(method = "renderLabels", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$hideLabels(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void lynhansmp$renderInventoryTooltip(GuiGraphics graphics, int mouseX, int mouseY, float partialTick,
                                                 CallbackInfo ci) {
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        InventoryTabs.renderInventoryTooltip(graphics, screen.lynhansmp$leftPos(), screen.lynhansmp$topPos(),
                mouseX, mouseY);
    }

    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$renderBackground(GuiGraphics graphics, float partialTick, int mouseX, int mouseY,
                                            CallbackInfo ci) {
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        InventoryTabs.renderInventoryBackground(graphics, screen.lynhansmp$leftPos(), screen.lynhansmp$topPos(), mouseX, mouseY);
        ci.cancel();
    }

    @Inject(method = "hasClickedOutside", at = @At("RETURN"), cancellable = true)
    private void lynhansmp$hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton,
                                             CallbackInfoReturnable<Boolean> cir) {
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        int leftPos = screen.lynhansmp$leftPos();
        int topPos = screen.lynhansmp$topPos();
        boolean outside = mouseX < leftPos || mouseX >= leftPos + screen.lynhansmp$imageWidth()
                || mouseY < InventoryTabs.panelTop(topPos)
                || mouseY >= InventoryTabs.panelBottom(topPos);
        cir.setReturnValue(outside);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$keyPressed(int keyCode, int scanCode, int modifiers,
                                      CallbackInfoReturnable<Boolean> cir) {
        if (keyCode != 256 && keyCode != 69) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$charTyped(char codePoint, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
