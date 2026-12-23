package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

/** Draws Creative-style Inventory/Stats tabs and the stats panel. */
public final class InventoryTabs {
    public static final int TAB_WIDTH = 26;
    public static final int TAB_HEIGHT = 32;
    public static final int STATS_PANEL_HEIGHT = 221;
    private static final int TAB_STRIDE = 27;
    private static final int STATS_TOP_OFFSET = -55;
    private static final int STATS_PANEL_TOP = 35;
    private static final ResourceLocation STATS_GUI =
            ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "textures/gui/stats_gui.png");

    private InventoryTabs() {}

    public static int inventoryTabX(int leftPos) {
        return leftPos;
    }

    public static int statsTabX(int leftPos) {
        return leftPos + TAB_STRIDE;
    }

    public static int tabY(int topPos, boolean statsActive) {
        return topPos + (statsActive ? STATS_TOP_OFFSET : 0) - 28;
    }

    /** Top position that vertically centers the 221px-tall stats panel on screen. */
    public static int statsTopPos(int screenHeight) {
        return (screenHeight - STATS_PANEL_HEIGHT) / 2 - STATS_TOP_OFFSET;
    }

    public static boolean inside(double mouseX, double mouseY, int x, int y) {
        return mouseX >= x && mouseX < x + TAB_WIDTH && mouseY >= y && mouseY < y + TAB_HEIGHT;
    }

    /** Survival inventory keeps main inventory (9..35) and hotbar (36..44); hides crafting/armor/offhand. */
    public static boolean isVisibleSlot(Slot slot) {
        return slot.index >= 9 && slot.index <= 44;
    }

    public static void renderStatsBackground(GuiGraphics graphics, int leftPos, int topPos) {
        int y = topPos + STATS_TOP_OFFSET - STATS_PANEL_TOP;
        graphics.blit(STATS_GUI, leftPos - 6, y, 0.0F, 0.0F, 256, 256, 256, 256);
    }

    /** Draws the inactive tab before the panel so the panel covers its bottom edge, like Creative. */
    public static void renderUnselectedTab(GuiGraphics graphics, int leftPos, int topPos, boolean statsActive) {
        int y = tabY(topPos, statsActive);
        if (statsActive) {
            renderTab(graphics, inventoryTabX(leftPos), y, playerHead(), 0, false);
        } else {
            renderTab(graphics, statsTabX(leftPos), y, new ItemStack(Items.WRITABLE_BOOK), 1, false);
        }
    }

    /** Draws the active tab after the panel so its bottom edge overlaps the panel seam, like Creative. */
    public static void renderSelectedTab(GuiGraphics graphics, int leftPos, int topPos, boolean statsActive) {
        int y = tabY(topPos, statsActive);
        if (statsActive) {
            renderTab(graphics, statsTabX(leftPos), y, new ItemStack(Items.WRITABLE_BOOK), 1, true);
        } else {
            renderTab(graphics, inventoryTabX(leftPos), y, playerHead(), 0, true);
        }
    }

    private static ItemStack playerHead() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
        stack.set(DataComponents.PROFILE, new ResolvableProfile(minecraft.player.getGameProfile()));
        return stack;
    }

    private static void renderTab(GuiGraphics graphics, int x, int y, ItemStack icon, int column, boolean selected) {
        ResourceLocation sprite = ResourceLocation.withDefaultNamespace(
                "container/creative_inventory/tab_top_"
                        + (selected ? "selected_" : "unselected_") + (column + 1));
        graphics.blitSprite(sprite, x, y, TAB_WIDTH, TAB_HEIGHT);
        if (icon.isEmpty()) return;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 100.0F);
        graphics.renderItem(icon, x + 5, y + 8 + (selected ? 1 : -1));
        graphics.pose().popPose();
    }
}
