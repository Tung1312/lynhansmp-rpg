package com.lynhansmp.rpg.tooltip;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.lynhansmp.rpg.LynhanSmpRpg;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Holds tooltip overrides synced from the server datapack, highest priority first. */
public final class TooltipManager {
    private static volatile List<TooltipData> overrides = List.of();

    private TooltipManager() {}

    public static void applySynced(Map<String, String> files) {
        List<TooltipData> loaded = new ArrayList<>();
        for (Map.Entry<String, String> entry : files.entrySet()) {
            ResourceLocation id = ResourceLocation.tryParse(entry.getKey());
            String key = id != null ? id.toString() : entry.getKey();
            try {
                JsonElement root = JsonParser.parseString(entry.getValue());
                loaded.add(TooltipParser.parse(GsonHelper.convertToJsonObject(root, key)));
            } catch (RuntimeException e) {
                LynhanSmpRpg.LOG.error("Skipping invalid tooltip data '{}': {}", key, e.getMessage());
            }
        }
        loaded.sort(Comparator.comparingInt(TooltipData::priority).reversed());
        overrides = List.copyOf(loaded);
        LynhanSmpRpg.LOG.info("Loaded {} tooltip override(s) from server datapack", loaded.size());
    }

    @Nullable
    public static TooltipData find(ItemStack stack) {
        for (TooltipData data : overrides) {
            if (data.matches(stack)) return data;
        }
        return null;
    }
}
