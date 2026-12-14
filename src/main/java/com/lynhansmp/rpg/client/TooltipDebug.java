package com.lynhansmp.rpg.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Hold SHIFT while hovering to see the unmodified tooltip. */
public final class TooltipDebug {
    private TooltipDebug() {}

    public static boolean showVanilla() {
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.getWindow() != null && Screen.hasShiftDown();
    }
}
