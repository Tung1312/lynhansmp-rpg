package com.lynhansmp.rpg.compat;

/**
 * One extension for one other mod. Only ever runs when that mod is installed,
 * so implementation code may reference its classes directly.
 */
public interface CompatModule {
    /** Mod id of the mod this module extends. */
    String targetModId();

    /** Runs on the main thread during common setup, after registries are frozen. */
    void setup();
}
