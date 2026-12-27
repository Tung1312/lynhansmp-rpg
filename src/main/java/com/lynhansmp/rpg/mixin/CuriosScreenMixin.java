package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.client.InventoryTabs;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.client.gui.CuriosButton;
import top.theillusivec4.curios.client.gui.CuriosScreen;
import top.theillusivec4.curios.common.inventory.CurioSlot;
import top.theillusivec4.curios.common.inventory.container.CuriosContainer;

/** Renders the custom LynhanSMP inventory with Curios' panel always visible beside it. */
@Mixin(value = CuriosScreen.class, remap = false)
public abstract class CuriosScreenMixin {
    private static final ResourceLocation CURIO_INVENTORY =
            ResourceLocation.fromNamespaceAndPath("curios", "textures/gui/curios/inventory.png");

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

    @Inject(method = "renderLabels", at = @At("HEAD"), cancellable = true, remap = false)
    private void lynhansmp$hideLabels(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (lynhansmp$isSurvival()) ci.cancel();
    }

    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true, remap = false)
    private void lynhansmp$renderCustomBackground(GuiGraphics graphics, float partialTick, int mouseX, int mouseY,
                                                   CallbackInfo ci) {
        if (!lynhansmp$isSurvival()) return;
        AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
        int leftPos = screen.lynhansmp$leftPos();
        int topPos = screen.lynhansmp$topPos();
        InventoryTabs.renderInventoryBackground(graphics, leftPos, topPos, mouseX, mouseY);
        CuriosContainer container = (CuriosContainer) screen.lynhansmp$menu();
        lynhansmp$renderCuriosPanel(graphics, leftPos, topPos, container);
        ci.cancel();
    }

    private static void lynhansmp$renderCuriosPanel(GuiGraphics graphics, int leftPos, int topPos,
                                                    CuriosContainer container) {
        List<Integer> grid = container.grid;
        if (grid.isEmpty()) return;
        int xOffset = -33;
        int yOffset = InventoryTabs.panelTop(topPos);
        boolean pageOffset = container.totalPages > 1;

        if (container.hasCosmetics) {
            graphics.blit(CURIO_INVENTORY, leftPos + xOffset + 2, yOffset - 23, 32, 0, 28, 24);
        }
        xOffset -= (grid.size() - 1) * 18;
        for (int r = 0; r < grid.size(); r++) {
            int rows = grid.getFirst();
            int upperHeight = 7 + rows * 18 + (pageOffset ? 8 : 0);
            int xTexOffset = r == 0 ? 91 : 98;
            graphics.blit(CURIO_INVENTORY, leftPos + xOffset, yOffset, xTexOffset, 0, 25, upperHeight);
            graphics.blit(CURIO_INVENTORY, leftPos + xOffset, yOffset + upperHeight,
                    xTexOffset, 159, 25, 7);
            if (grid.size() == 1) {
                graphics.blit(CURIO_INVENTORY, leftPos + xOffset + 7, yOffset, 98, 0, 25, upperHeight);
                graphics.blit(CURIO_INVENTORY, leftPos + xOffset + 7, yOffset + upperHeight,
                        98, 159, 25, 7);
            }
            xOffset += r == 0 ? 25 : 18;
        }
        xOffset -= grid.size() * 18;
        if (pageOffset) yOffset += 8;

        for (int rows : grid) {
            graphics.blit(CURIO_INVENTORY, leftPos + xOffset, yOffset + 7, 7, 7, 18, rows * 18);
            xOffset += 18;
        }
        RenderSystem.enableBlend();
        for (Slot slot : container.slots) {
            if (slot instanceof CurioSlot curioSlot && curioSlot.isCosmetic()) {
                graphics.blit(CURIO_INVENTORY, slot.x + leftPos - 1, slot.y + topPos - 1,
                        32, 50, 18, 18);
            }
        }
        RenderSystem.disableBlend();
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
        int panelWidth = ((CuriosContainer) screen.lynhansmp$menu()).panelWidth;
        int left = Math.min(leftPos - 6, leftPos - Math.max(0, panelWidth));
        boolean outside = mouseX < left || mouseX >= leftPos + screen.lynhansmp$imageWidth()
                || mouseY < InventoryTabs.panelTop(topPos)
                || mouseY >= InventoryTabs.panelBottom(topPos);
        cir.setReturnValue(outside);
    }
}
