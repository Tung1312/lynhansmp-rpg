package com.lynhansmp.rpg.tooltip;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.data.RarityDefaults;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Parses and stores all synced item definitions; feeds rarity defaults and tooltip overrides. */
public final class ItemDefinitionManager {
    private static volatile Map<ResourceLocation, ItemDefinition> definitions = Map.of();
    private static volatile Set<ResourceLocation> disabledItems = Set.of();

    public static boolean hasDisabledItems() {
        return !disabledItems.isEmpty();
    }

    public static boolean isDisabled(ItemStack stack) {
        return !stack.isEmpty() && isDisabled(stack.getItem());
    }

    public static boolean isDisabled(Item item) {
        return !disabledItems.isEmpty()
                && disabledItems.contains(BuiltInRegistries.ITEM.getKey(item));
    }

    private ItemDefinitionManager() {}

    public static void applySynced(Map<String, String> rawItemFiles, Map<String, String> rawRarityDefinitions) {
        Map<ResourceLocation, ItemDefinition> parsed = parseFiles(rawItemFiles);
        Map<ResourceLocation, ItemDefinition> enabled = new LinkedHashMap<>();
        for (ItemDefinition definition : parsed.values()) {
            if (definition.enabled()) enabled.put(definition.item(), definition);
        }
        Set<ResourceLocation> disabled = new LinkedHashSet<>();
        for (ItemDefinition definition : parsed.values()) {
            if (!definition.enabled()) disabled.add(definition.item());
        }
        definitions = parsed;
        disabledItems = Set.copyOf(disabled);
        RarityDefaults.applySynced(enabled, rawRarityDefinitions);
        TooltipManager.applyDefinitions(enabled.values());
        LynhanSmpRpg.LOG.info("Loaded {} item definition(s) from server datapack ({} disabled)",
                parsed.size(), parsed.size() - enabled.size());
    }

    public static Map<ResourceLocation, ItemDefinition> parseFiles(Map<String, String> rawItemFiles) {
        Map<ResourceLocation, ItemDefinition> parsed = new LinkedHashMap<>();
        List<String> keys = new ArrayList<>(rawItemFiles.keySet());
        Collections.sort(keys);
        for (String key : keys) {
            try {
                JsonElement root = JsonParser.parseString(rawItemFiles.get(key));
                JsonObject json = GsonHelper.convertToJsonObject(root, key);
                ItemDefinition definition = ItemDefinitionParser.parse(json);
                boolean duplicate = parsed.put(definition.item(), definition) != null;
                if (duplicate) {
                    LynhanSmpRpg.LOG.warn("Duplicate item definition for '{}' at '{}'; using the later file",
                            definition.item(), key);
                }
            } catch (RuntimeException e) {
                LynhanSmpRpg.LOG.error("Skipping invalid item definition '{}': {}", key, e.getMessage());
            }
        }
        return Collections.unmodifiableMap(parsed);
    }

    @Nullable
    public static ItemDefinition find(ItemStack stack) {
        return definitions.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static Map<ResourceLocation, ItemDefinition> definitions() {
        return definitions;
    }
}
