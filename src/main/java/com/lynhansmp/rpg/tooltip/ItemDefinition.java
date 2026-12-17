package com.lynhansmp.rpg.tooltip;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** One merged item definition file: item id, default rarity and optional tooltip presentation. */
public record ItemDefinition(
        ResourceLocation item,
        @Nullable String rarity,
        @Nullable TooltipData tooltip,
        boolean enabled) {}
