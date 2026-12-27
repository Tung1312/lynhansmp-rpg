package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.block.GemstoneStationBlockEntity;
import com.lynhansmp.rpg.menu.GemstoneStationMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class GemstoneStationScreen extends AbstractContainerScreen<GemstoneStationMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            LynhanSmpRpg.MOD_ID, "textures/gui/gemstone_station.png");
    private static final int PANEL_WIDTH = 176;
    private static final int PANEL_HEIGHT = 166;
    private static final int TEXTURE_WIDTH = 176;
    private static final int TEXTURE_HEIGHT = 184;
    private static final int FRAME_U = 0;
    private static final int FRAME_V = 166;
    private static final int FRAME_SIZE = 18;
    private static final int TITLE_Y = 7;
    private static final int TITLE_COLOR = 0xF0E0C0;

    public GemstoneStationScreen(GemstoneStationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = PANEL_WIDTH;
        this.imageHeight = PANEL_HEIGHT;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        this.menu.syncGemSlotPositions();
        int left = this.leftPos;
        int top = this.topPos;
        graphics.blit(TEXTURE, left, top, 0.0F, 0.0F,
                PANEL_WIDTH, PANEL_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        Slot baseSlot = this.menu.getSlot(GemstoneStationBlockEntity.BASE_SLOT);
        graphics.blit(TEXTURE, left + baseSlot.x - 1, top + baseSlot.y - 1, (float) FRAME_U, (float) FRAME_V,
                FRAME_SIZE, FRAME_SIZE, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        int gemSlots = this.menu.getGemSlotCount();
        for (int i = 0; i < gemSlots; i++) {
            Slot gemSlot = this.menu.getSlot(GemstoneStationBlockEntity.BASE_SLOT + 1 + i);
            graphics.blit(TEXTURE, left + gemSlot.x - 1, top + gemSlot.y - 1, (float) FRAME_U, (float) FRAME_V,
                    FRAME_SIZE, FRAME_SIZE, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int titleX = (this.imageWidth - this.font.width(this.title)) / 2;
        graphics.drawString(this.font, this.title, titleX, TITLE_Y, TITLE_COLOR, true);
    }
}
