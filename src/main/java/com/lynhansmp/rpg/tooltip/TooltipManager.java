package com.lynhansmp.rpg.tooltip;

import com.google.gson.JsonElement;
import com.lynhansmp.rpg.LynhanSmpRpg;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Holds the loaded tooltip overrides, highest priority first. */
public final class TooltipManager {
    private static volatile List<TooltipData> overrides = List.of();

    private TooltipManager() {}

    public static void load(Map<ResourceLocation, JsonElement> files) {
        List<TooltipData> loaded = new ArrayList<>();
        for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
            try {
                loaded.add(TooltipParser.parse(GsonHelper.convertToJsonObject(entry.getValue(), entry.getKey().toString())));
            } catch (RuntimeException e) {
                LynhanSmpRpg.LOG.error("Skipping invalid tooltip data '{}': {}", entry.getKey(), e.getMessage());
            }
        }
        loaded.sort(Comparator.comparingInt(TooltipData::priority).reversed());
        overrides = List.copyOf(loaded);
        LynhanSmpRpg.LOG.info("Loaded {} tooltip override(s)", loaded.size());
    }

    @Nullable
    public static TooltipData find(ItemStack stack) {
        for (TooltipData data : overrides) {
            if (data.matches(stack)) return data;
        }
        return null;
    }
}
