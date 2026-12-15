package com.lynhansmp.rpg.client;

/** Global on/off switch for spell guide descriptions in tooltips. */
public final class SpellDescriptionToggle {
    private static boolean enabled = false;

    private SpellDescriptionToggle() {}

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggle() {
        enabled = !enabled;
    }
}
