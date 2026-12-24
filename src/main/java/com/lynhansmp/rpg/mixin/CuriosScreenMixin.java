package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.client.InventoryTabs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.client.gui.CuriosButton;
import top.theillusivec4.curios.client.gui.CuriosScreen;
import top.theillusivec4.curios.common.inventory.container.CuriosContainer;

/** Renders the custom LynhanSMP inventory with Curios' panel always visible beside it. */
@Mixin(value = CuriosScreen.class, remap = false)
public abstract class CuriosScreenMixin {
    @Shadow @Final private RecipeBookComponent recipeBookGui;
    @Shadow private ImageButton recipeBookButton;
    @Shadow private CuriosButton buttonCurios;

    private static boolean lynhansmp$isSurvival() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.gameMode != null && !minecraft.gameMode.hasInfiniteItems();
    }

    @Inject(method = "init", at = @At("TAIL"), remap = false)
    private void lynhansmp$applyLayout(CallbackInfo ci) {
        if (!lynhansmp$isSurvival()) return;
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        CuriosScreen self = (CuriosScreen) (Object) this;
        screen.lynhansmp$setTopPos(InventoryTabs.inventoryTopPos(self.height));
        if (recipeBookGui.isVisible()) {
            ((RecipeBookComponentAccessor) recipeBookGui).lynhansmp$setVisible(false);
        }
        ((ScreenAccessor) this).lynhansmp$children().removeIf(
                child -> child == recipeBookGui || child == recipeBookButton || child == buttonCurios);
        ((Screen) self).renderables.removeIf(
                r -> r == recipeBookGui || r == recipeBookButton || r == buttonCurios || r instanceof ImageButton);
    }

    @Redirect(method = "renderBg", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;renderEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphics;IIIIIFFFLnet/minecraft/world/entity/LivingEntity;)V"),
            remap = false)
    private void lynhansmp$skipPlayerModel(GuiGraphics graphics, int x0, int y0, int x1, int y1, int scale,
                                           float bodyYaw, float mouseX, float mouseY, LivingEntity player,
                                           GuiGraphics screenGraphics, float partialTick, int screenMouseX,
                                           int screenMouseY) {
        if (!lynhansmp$isSurvival()) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x0, y0, x1, y1, scale,
                    bodyYaw, mouseX, mouseY, player);
        }
    }

    @Inject(method = "renderLabels", at = @At("HEAD"), cancellable = true, remap = false)
    private void lynhansmp$hideLabels(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (lynhansmp$isSurvival()) ci.cancel();
    }

    @Inject(method = "renderBg", at = @At("TAIL"), remap = false)
    private void lynhansmp$renderCustomBackground(GuiGraphics graphics, float partialTick, int mouseX, int mouseY,
                                                   CallbackInfo ci) {
        if (!lynhansmp$isSurvival()) return;
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        InventoryTabs.renderInventoryBackground(graphics, screen.lynhansmp$leftPos(), screen.lynhansmp$topPos(), mouseX, mouseY);
    }

    @Inject(method = "render", at = @At("TAIL"), remap = false)
    private void lynhansmp$renderTooltip(GuiGraphics graphics, int mouseX, int mouseY, float partialTick,
                                         CallbackInfo ci) {
        if (!lynhansmp$isSurvival()) return;
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        InventoryTabs.renderInventoryTooltip(graphics, screen.lynhansmp$leftPos(), screen.lynhansmp$topPos(),
                mouseX, mouseY);
    }

    @Inject(method = "hasClickedOutside", at = @At("RETURN"), cancellable = true, remap = false)
    private void lynhansmp$hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton,
                                             CallbackInfoReturnable<Boolean> cir) {
        if (!lynhansmp$isSurvival()) return;
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        int leftPos = screen.lynhansmp$leftPos();
        int topPos = screen.lynhansmp$topPos();
        int panelWidth = ((CuriosContainer) ((AbstractContainerScreenAccessor) this).lynhansmp$menu()).panelWidth;
        int left = Math.min(leftPos - 6, leftPos - Math.max(0, panelWidth));
        boolean outside = mouseX < left || mouseX >= leftPos + screen.lynhansmp$imageWidth()
                || mouseY < InventoryTabs.panelTop(topPos)
                || mouseY >= InventoryTabs.panelBottom(topPos);
        cir.setReturnValue(outside);
    }
}
