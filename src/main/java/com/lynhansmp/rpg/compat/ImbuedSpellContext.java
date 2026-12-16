package com.lynhansmp.rpg.compat;

/** Per-cast flag: true while Iron's Spellbooks is initiating a cast from an imbued item (cast source SWORD). */
public final class ImbuedSpellContext {
    private static final ThreadLocal<Boolean> ACTIVE = new ThreadLocal<>();

    private ImbuedSpellContext() {}

    public static void begin(boolean imbued) {
        if (imbued) {
            ACTIVE.set(Boolean.TRUE);
        } else {
            ACTIVE.remove();
        }
    }

    public static void end() {
        ACTIVE.remove();
    }

    public static boolean isActive() {
        return Boolean.TRUE.equals(ACTIVE.get());
    }
}
