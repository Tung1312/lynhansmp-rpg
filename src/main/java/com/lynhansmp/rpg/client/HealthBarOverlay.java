package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;

public final class HealthBarOverlay implements LayeredDraw.Layer {
    public static final HealthBarOverlay instance = new HealthBarOverlay();

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            LynhanSmpRpg.MOD_ID, "textures/gui/health_bar.png");
    private static final ResourceLocation ARMOR_ICON = ResourceLocation.fromNamespaceAndPath(
            LynhanSmpRpg.MOD_ID, "textures/gui/armor_icon.png");
    private static final int ARMOR_ICON_WIDTH = 10;
    private static final int ARMOR_ICON_HEIGHT = 9;
    private static final int ARMOR_ICON_GAP = 2;
    private static final int BAR_TOP_INSET = 5;
    private static final int TEX_SIZE = 128;
    private static final int BAR_WIDTH = 98;
    private static final int BAR_HEIGHT = 21;
    private static final int NORMAL_V = 21;
    private static final int ABSORPTION_V = 42;
    private static final int POISON_V = 63;
    private static final int WITHER_V = 84;
    private static final int FROZEN_V = 105;
    private static final int TEXT_RED = ChatFormatting.RED.getColor();
    private static final int TEXT_POISON = 0x7F9844;
    private static final int TEXT_WITHER = ChatFormatting.GRAY.getColor();
    private static final int TEXT_YELLOW = ChatFormatting.YELLOW.getColor();

    private HealthBarOverlay() {}

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (minecraft.options.hideGui || player == null || player.isSpectator()
                || minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()) {
            return;
        }

        float health = player.getHealth();
        float absorption = player.getAbsorptionAmount();
        float maxHealth = player.getMaxHealth();
        float capacity = Math.max(maxHealth, health + absorption);
        if (capacity <= 0f) {
            return;
        }

        // Match vanilla heart colors: poison wins over wither, and wither also darkens absorption hearts.
        int healthV;
        int absorptionV;
        if (player.hasEffect(MobEffects.POISON)) {
            healthV = POISON_V;
            absorptionV = ABSORPTION_V;
        } else if (player.hasEffect(MobEffects.WITHER)) {
            healthV = WITHER_V;
            absorptionV = WITHER_V;
        } else if (player.isFullyFrozen()) {
            healthV = FROZEN_V;
            absorptionV = ABSORPTION_V;
        } else {
            healthV = NORMAL_V;
            absorptionV = ABSORPTION_V;
        }

        int x = graphics.guiWidth() / 2 - BAR_WIDTH - 1;
        // Match Iron's default Hunger anchor (lowered 8px in ManaBarOverlayMixin): 39 base + 10 hidden food row.
        int y = graphics.guiHeight() - 49 - 2;
        if (player.isEyeInFluid(FluidTags.WATER)
                || Math.min(player.getAirSupply(), player.getMaxAirSupply()) < player.getMaxAirSupply()) {
            y -= 10;
        }
        minecraft.gui.leftHeight += 10;

        int armorX = x;
        int armorY = y + BAR_TOP_INSET - 1 - ARMOR_ICON_HEIGHT;
        graphics.blit(ARMOR_ICON, armorX, armorY, 0f, 0f,
                ARMOR_ICON_WIDTH, ARMOR_ICON_HEIGHT, ARMOR_ICON_WIDTH, ARMOR_ICON_HEIGHT);
        String armorText = Integer.toString(player.getArmorValue());
        int armorTextX = armorX + ARMOR_ICON_WIDTH + ARMOR_ICON_GAP;
        int armorTextY = armorY + 1;
        graphics.drawString(minecraft.font, armorText, armorTextX, armorTextY, ChatFormatting.WHITE.getColor(), true);

        int healthPx = Mth.clamp((int) Math.ceil(BAR_WIDTH * Math.max(0f, health) / capacity), 0, BAR_WIDTH);
        int totalPx = Mth.clamp((int) Math.ceil(BAR_WIDTH * Math.max(0f, health + absorption) / capacity), 0, BAR_WIDTH);

        graphics.blit(TEXTURE, x, y, 0f, 0f, BAR_WIDTH, BAR_HEIGHT, TEX_SIZE, TEX_SIZE);
        if (healthPx > 0) {
            graphics.blit(TEXTURE, x, y, 0f, healthV, healthPx, BAR_HEIGHT, TEX_SIZE, TEX_SIZE);
        }
        int absorptionPx = totalPx - healthPx;
        if (absorptionPx > 0) {
            graphics.blit(TEXTURE, x + healthPx, y, healthPx, absorptionV,
                    absorptionPx, BAR_HEIGHT, TEX_SIZE, TEX_SIZE);
        }

        String text = Mth.ceil(health + absorption) + "/" + Mth.ceil(maxHealth);
        int textColor;
        if (player.hasEffect(MobEffects.POISON)) {
            textColor = TEXT_POISON;
        } else if (player.hasEffect(MobEffects.WITHER)) {
            textColor = TEXT_WITHER;
        } else if (absorption > 0f) {
            textColor = TEXT_YELLOW;
        } else {
            textColor = TEXT_RED;
        }
        int textX = x + BAR_WIDTH / 2 - minecraft.font.width(text) / 2;
        graphics.drawString(minecraft.font, text, textX, y + 11, textColor, true);
    }
}
