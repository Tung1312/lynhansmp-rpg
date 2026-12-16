package com.lynhansmp.rpg.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lynhansmp.rpg.LynhanSmpRpg;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Default item rarities, rarity accents and rarity progression synced from server datapack
 * rpg/rarities + rpg/rarity_definitions.
 */
public final class RarityDefaults {
    private static final String UPGRADE_CAP_RARITY = "mythic";
    private static volatile Map<ResourceLocation, String> defaults = Map.of();
    private static volatile Map<String, Definition> definitions = Map.of();
    private static volatile Map<Integer, String> progressionByOrder = Map.of();
    private static volatile int upgradeCapOrder = -1;

    private RarityDefaults() {}

    public static Map<ResourceLocation, String> parseRaw(Map<String, String> rawFiles) {
        Map<ResourceLocation, String> loaded = new LinkedHashMap<>();
        for (Map.Entry<String, String> file : rawFiles.entrySet()) {
            try {
                JsonElement root = JsonParser.parseString(file.getValue());
                if (!root.isJsonObject()) {
                    LynhanSmpRpg.LOG.warn("Rarity data '{}' must be a JSON object", file.getKey());
                    continue;
                }
                for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject().entrySet()) {
                    if (!entry.getValue().isJsonPrimitive() || !entry.getValue().getAsJsonPrimitive().isString()) {
                        continue;
                    }
                    ResourceLocation itemId = ResourceLocation.tryParse(entry.getKey());
                    if (itemId == null) {
                        LynhanSmpRpg.LOG.warn("Invalid rarity item id '{}' in '{}'", entry.getKey(), file.getKey());
                        continue;
                    }
                    String rarity = entry.getValue().getAsString();
                    if (!rarity.isBlank()) {
                        loaded.put(itemId, rarity);
                    }
                }
            } catch (RuntimeException e) {
                LynhanSmpRpg.LOG.warn("Failed to parse rarity data '{}'", file.getKey(), e);
            }
        }
        return Collections.unmodifiableMap(loaded);
    }

    public static Map<String, Definition> parseDefinitions(Map<String, String> rawFiles) {
        Map<String, Definition> loaded = new LinkedHashMap<>();
        Map<Integer, String> usedOrders = new LinkedHashMap<>();
        for (Map.Entry<String, String> file : rawFiles.entrySet()) {
            ResourceLocation fileId = ResourceLocation.tryParse(file.getKey());
            if (fileId == null || fileId.getPath().isBlank()) {
                LynhanSmpRpg.LOG.warn("Invalid rarity definition file id '{}'", file.getKey());
                continue;
            }
            String rarity = fileId.getPath().toLowerCase(Locale.ROOT);
            try {
                JsonElement root = JsonParser.parseString(file.getValue());
                if (!root.isJsonObject()) {
                    LynhanSmpRpg.LOG.warn("Rarity definition '{}' must be a JSON object", file.getKey());
                    continue;
                }
                JsonObject json = root.getAsJsonObject();
                JsonElement accentElement = json.get("accent");
                if (accentElement == null || !accentElement.isJsonPrimitive()
                        || !accentElement.getAsJsonPrimitive().isString()) {
                    LynhanSmpRpg.LOG.warn("Rarity definition '{}' requires a string 'accent'", file.getKey());
                    continue;
                }
                TextColor accent = TextColor.parseColor(accentElement.getAsString()).result().orElse(null);
                if (accent == null) {
                    LynhanSmpRpg.LOG.warn("Invalid accent color in rarity definition '{}'", file.getKey());
                    continue;
                }
                Integer progression = null;
                JsonElement progressionElement = json.get("progression");
                if (progressionElement != null && !progressionElement.isJsonNull()) {
                    if (progressionElement.isJsonPrimitive() && progressionElement.getAsJsonPrimitive().isNumber()) {
                        int order = progressionElement.getAsInt();
                        if (order < 0) {
                            LynhanSmpRpg.LOG.warn("Negative progression order in rarity definition '{}'; treating as outside progression",
                                    file.getKey());
                        } else if (usedOrders.containsKey(order)) {
                            LynhanSmpRpg.LOG.warn("Duplicate progression order {} in rarity definition '{}'; treating as outside progression",
                                    order, file.getKey());
                        } else {
                            progression = order;
                            usedOrders.put(order, rarity);
                        }
                    } else {
                        LynhanSmpRpg.LOG.warn("Invalid progression value in rarity definition '{}'; expected integer or null",
                                file.getKey());
                    }
                }
                loaded.put(rarity, new Definition(accent, progression));
            } catch (RuntimeException e) {
                LynhanSmpRpg.LOG.warn("Failed to parse rarity definition '{}'", file.getKey(), e);
            }
        }
        return Collections.unmodifiableMap(loaded);
    }

    public static void applySynced(Map<String, String> rawRarityFiles, Map<String, String> rawDefinitionFiles) {
        defaults = parseRaw(rawRarityFiles);
        Map<String, Definition> parsedDefinitions = parseDefinitions(rawDefinitionFiles);
        Map<Integer, String> orderMap = new LinkedHashMap<>();
        for (Map.Entry<String, Definition> entry : parsedDefinitions.entrySet()) {
            Integer order = entry.getValue().progression();
            if (order != null) {
                orderMap.put(order, entry.getKey());
            }
        }
        Definition capDefinition = parsedDefinitions.get(UPGRADE_CAP_RARITY);
        upgradeCapOrder = capDefinition != null && capDefinition.progression() != null
                ? capDefinition.progression() : -1;
        definitions = parsedDefinitions;
        progressionByOrder = Collections.unmodifiableMap(orderMap);
        LynhanSmpRpg.LOG.info(
                "Loaded {} default item rarity entry/entries and {} rarity definition(s) (upgrade cap: {}) from server datapack",
                defaults.size(), parsedDefinitions.size(),
                upgradeCapOrder >= 0 ? UPGRADE_CAP_RARITY + " #" + upgradeCapOrder : "none");
    }

    @Nullable
    public static String effectiveRarity(ItemStack stack) {
        String explicit = stack.get(ModDataComponents.RARITY.get());
        if (explicit != null && !explicit.isBlank()) {
            return explicit;
        }
        return defaults.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    @Nullable
    public static TextColor accentFor(@Nullable String rarity) {
        Definition definition = definitionFor(rarity);
        return definition != null ? definition.accent() : null;
    }

    public static boolean isProgressionRarity(@Nullable String rarity) {
        Definition definition = definitionFor(rarity);
        return definition != null && definition.progression() != null;
    }

    public static int progressionOrder(@Nullable String rarity) {
        Definition definition = definitionFor(rarity);
        return definition != null && definition.progression() != null ? definition.progression() : -1;
    }

    /** Returns the next progression rarity, or null for outside-progression rarities and for mythic/the cap. */
    @Nullable
    public static String nextRarity(@Nullable String currentRarity) {
        Definition definition = definitionFor(currentRarity);
        if (definition == null || definition.progression() == null) {
            return null;
        }
        int order = definition.progression();
        if (order < 0 || order >= upgradeCapOrder) {
            return null;
        }
        return progressionByOrder.get(order + 1);
    }

    /** Applies one rarity step to the stack's explicit component; no-op outside progression or at the mythic cap. */
    public static boolean upgradeStackRarity(ItemStack stack) {
        String next = nextRarity(effectiveRarity(stack));
        if (next == null) {
            return false;
        }
        stack.set(ModDataComponents.RARITY.get(), next);
        return true;
    }

    @Nullable
    private static Definition definitionFor(@Nullable String rarity) {
        if (rarity == null || rarity.isBlank()) {
            return null;
        }
        return definitions.get(rarity.toLowerCase(Locale.ROOT));
    }

    @Nullable
    public static String defaultRarity(Item item) {
        return defaults.get(BuiltInRegistries.ITEM.getKey(item));
    }

    public record Definition(TextColor accent, @Nullable Integer progression) {}
}
