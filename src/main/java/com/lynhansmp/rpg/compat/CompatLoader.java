package com.lynhansmp.rpg.compat;

import com.lynhansmp.rpg.LynhanSmpRpg;
import java.util.List;
import net.neoforged.fml.ModList;

/** Runs the compat modules whose target mod is actually installed. */
public final class CompatLoader {
    private static final List<CompatModule> MODULES = List.of(
            // Add compat modules here.
    );

    private CompatLoader() {}

    public static void load() {
        for (CompatModule module : MODULES) {
            if (!ModList.get().isLoaded(module.targetModId())) {
                LynhanSmpRpg.LOG.debug("Compat for '{}' skipped: mod not installed", module.targetModId());
                continue;
            }
            try {
                module.setup();
                LynhanSmpRpg.LOG.info("Compat for '{}' enabled", module.targetModId());
            } catch (Throwable t) {
                // A broken compat module must not take the rest of the pack down with it.
                LynhanSmpRpg.LOG.error("Compat for '{}' failed to initialise", module.targetModId(), t);
            }
        }
    }
}
