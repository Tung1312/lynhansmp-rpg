package com.lynhansmp.rpg.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;

/** Red message under the crosshair when a restricted item cannot be used. */
public final class ClassRestrictedOverlay implements LayeredDraw.Layer {
    public static final ClassRestrictedOverlay instance = new ClassRestrictedOverlay();
    private static final long DISPLAY_MS = 1500L;
    private static long expiresAt;

    private ClassRestrictedOverlay() {}

    public static void show() {
        expiresAt = System.currentTimeMillis() + DISPLAY_MS;
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (System.currentTimeMillis() >= expiresAt) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) return;
        graphics.drawCenteredString(minecraft.font,
                Component.translatable("message.lynhansmp_rpg.class_restricted").withStyle(ChatFormatting.RED),
                graphics.guiWidth() / 2, graphics.guiHeight() / 2 + 8, 0xFFFF5555);
    }
}
