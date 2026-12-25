package com.lynhansmp.rpg.tooltip;

import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** One merged item definition file: item id, default rarity and optional tooltip presentation. */
public record ItemDefinition(
        ResourceLocation item,
        @Nullable String rarity,
        @Nullable TooltipData tooltip,
        boolean enabled,
        Set<String> allowedClasses) {
    public ItemDefinition {
        allowedClasses = allowedClasses == null ? Set.of() : Set.copyOf(allowedClasses);
    }

    /** Empty means every class can use the item. */
    public boolean allowsClass(@Nullable String classId) {
        return allowedClasses.isEmpty() || (classId != null && allowedClasses.contains(classId));
    }

    public boolean restricted() {
        return !allowedClasses.isEmpty();
    }
}
