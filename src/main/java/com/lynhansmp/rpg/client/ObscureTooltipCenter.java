package com.lynhansmp.rpg.client;

/** Shares the current tooltip content width from Obscure Tooltips' renderer with the header mixin. */
public final class ObscureTooltipCenter {
    private static int contentWidth;

    private ObscureTooltipCenter() {}

    public static void setContentWidth(int width) {
        contentWidth = width;
    }

    public static int contentWidth() {
        return contentWidth;
    }
}
