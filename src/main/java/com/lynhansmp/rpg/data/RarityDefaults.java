package com.lynhansmp.rpg.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.tooltip.ItemDefinition;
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
 * Default item rarities (from synced item definitions), rarity accents, style themes and
 * rarity progression (from synced rarity definitions).
 */
public final class RarityDefaults {
    public static final String DEFAULT_RARITY = "common";
    private static final String UPGRADE_CAP_RARITY = "mythic";
    private static final String DEFAULT_STYLE_THEME = "arcane";
    private static volatile Map<ResourceLocation, String> defaults = Map.of();
    private static volatile Map<String, Definition> definitions = Map.of();
    private static volatile Map<Integer, String> progressionByOrder = Map.of();
    private static volatile int upgradeCapOrder = -1;

    private RarityDefaults() {}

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
                String styleTheme = DEFAULT_STYLE_THEME;
                JsonElement styleThemeElement = json.get("style_theme");
                if (styleThemeElement != null && !styleThemeElement.isJsonNull()) {
                    if (styleThemeElement.isJsonPrimitive()
                            && styleThemeElement.getAsJsonPrimitive().isString()
                            && !styleThemeElement.getAsString().isBlank()) {
                        styleTheme = styleThemeElement.getAsString().trim().toLowerCase(Locale.ROOT);
                    } else {
                        LynhanSmpRpg.LOG.warn("Invalid style_theme in rarity definition '{}'; using '{}'",
                                file.getKey(), DEFAULT_STYLE_THEME);
                    }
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
                loaded.put(rarity, new Definition(accent, progression, styleTheme));
            } catch (RuntimeException e) {
                LynhanSmpRpg.LOG.warn("Failed to parse rarity definition '{}'", file.getKey(), e);
            }
        }
        return Collections.unmodifiableMap(loaded);
    }

    public static void applySynced(Map<ResourceLocation, ItemDefinition> itemDefinitions,
                                   Map<String, String> rawDefinitionFiles) {
        Map<ResourceLocation, String> loadedDefaults = new LinkedHashMap<>();
        for (ItemDefinition itemDefinition : itemDefinitions.values()) {
            String rarity = itemDefinition.rarity();
            if (rarity != null && !rarity.isBlank()) {
                loadedDefaults.put(itemDefinition.item(), rarity.toLowerCase(Locale.ROOT));
            }
        }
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
        defaults = Collections.unmodifiableMap(loadedDefaults);
        definitions = parsedDefinitions;
        progressionByOrder = Collections.unmodifiableMap(orderMap);
        for (Map.Entry<ResourceLocation, String> entry : defaults.entrySet()) {
            if (!parsedDefinitions.containsKey(entry.getValue())) {
                LynhanSmpRpg.LOG.warn("Item '{}' uses unknown rarity '{}'", entry.getKey(), entry.getValue());
            }
        }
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
        String rarity = defaults.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        return rarity == null || rarity.isBlank() ? DEFAULT_RARITY : rarity;
    }

    @Nullable
    public static TextColor accentFor(@Nullable String rarity) {
        Definition definition = definitionFor(rarity);
        return definition != null ? definition.accent() : null;
    }

    public static String styleThemeFor(@Nullable String rarity) {
        Definition definition = definitionFor(rarity);
        return definition != null ? definition.styleTheme() : DEFAULT_STYLE_THEME;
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

    public static boolean isRarityUpgraded(ItemStack stack) {
        return Boolean.TRUE.equals(stack.get(ModDataComponents.RARITY_UPGRADED.get()));
    }

    public static boolean canUpgradeRarity(ItemStack stack) {
        return !isRarityUpgraded(stack) && nextRarity(effectiveRarity(stack)) != null;
    }

    /** Applies one rarity step to the stack's explicit component; no-op if already upgraded, outside progression or at mythic. */
    public static boolean upgradeStackRarity(ItemStack stack) {
        if (isRarityUpgraded(stack)) {
            return false;
        }
        String next = nextRarity(effectiveRarity(stack));
        if (next == null) {
            return false;
        }
        stack.set(ModDataComponents.RARITY.get(), next);
        stack.set(ModDataComponents.RARITY_UPGRADED.get(), true);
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

    public record Definition(TextColor accent, @Nullable Integer progression, String styleTheme) {}
}
