package com.lynhansmp.rpg.tooltip;

import net.minecraft.core.registries.BuiltInRegistries;
import com.lynhansmp.rpg.LynhanSmpRpg;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Holds tooltip sections from synced item definitions, highest priority first. */
public final class TooltipManager {
    private static volatile List<TooltipData> overrides = List.of();

    private TooltipManager() {}

    public static void applyDefinitions(Collection<ItemDefinition> definitions) {
        List<TooltipData> loaded = new ArrayList<>();
        for (ItemDefinition definition : definitions) {
            if (definition.tooltip() != null) {
                loaded.add(definition.tooltip());
            }
        }
        loaded.sort(Comparator.comparingInt(TooltipData::priority).reversed());
        overrides = List.copyOf(loaded);
        LynhanSmpRpg.LOG.info("Loaded {} tooltip definition(s) from server datapack", loaded.size());
    }

    @Nullable
    public static TooltipData find(ItemStack stack) {
        for (TooltipData data : overrides) {
            if (data.matches(stack)) return data;
        }
        return null;
    }

    public static TooltipData findOrDefault(ItemStack stack) {
        TooltipData data = find(stack);
        if (data != null) return data;
        return TooltipData.common(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }
}
