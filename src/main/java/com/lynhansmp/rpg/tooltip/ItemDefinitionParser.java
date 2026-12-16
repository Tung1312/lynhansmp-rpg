package com.lynhansmp.rpg.tooltip;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.Nullable;

/** Parses one unified item definition JSON: item id, rarity and optional tooltip block. */
public final class ItemDefinitionParser {
    private ItemDefinitionParser() {}

    public static ItemDefinition parse(JsonObject json) {
        if (!json.has("item")) {
            throw new JsonParseException("Missing required field 'item'");
        }
        String rawItem = GsonHelper.convertToString(json.get("item"), "item");
        ResourceLocation item = ResourceLocation.tryParse(rawItem);
        if (item == null) {
            throw new JsonParseException("Invalid item id '" + rawItem + "'");
        }

        String rarity = null;
        JsonElement rarityElement = json.get("rarity");
        if (rarityElement != null && !rarityElement.isJsonNull()) {
            if (!rarityElement.isJsonPrimitive() || !rarityElement.getAsJsonPrimitive().isString()) {
                throw new JsonParseException("'rarity' must be a string or null");
            }
            rarity = rarityElement.getAsString().trim().toLowerCase(Locale.ROOT);
            if (rarity.isEmpty()) {
                throw new JsonParseException("'rarity' must not be blank");
            }
        }

        TooltipData tooltip = null;
        JsonElement tooltipElement = json.get("tooltip");
        if (tooltipElement != null && !tooltipElement.isJsonNull()) {
            if (!tooltipElement.isJsonObject()) {
                throw new JsonParseException("'tooltip' must be an object or null");
            }
            tooltip = parseTooltip(item, tooltipElement.getAsJsonObject());
        }
        return new ItemDefinition(item, rarity, tooltip);
    }

    private static TooltipData parseTooltip(ResourceLocation item, JsonObject json) {
        int priority = GsonHelper.getAsInt(json, "priority", 0);
        boolean replaceVanilla = GsonHelper.getAsBoolean(json, "replace_vanilla", true);
        String type = GsonHelper.getAsString(json, "type", null);
        if (type != null && type.isBlank()) {
            type = null;
        }
        List<Component> lore = textLines(json, "lore");
        List<Component> passive = textLines(json, "passive");
        TooltipData.StatsConfig stats = parseStats(json);
        return new TooltipData(item, priority, replaceVanilla, lore, passive, type, stats);
    }

    private static TooltipData.StatsConfig parseStats(JsonObject json) {
        JsonElement statsElement = json.get("stats");
        if (statsElement == null || statsElement.isJsonNull()) {
            return new TooltipData.StatsConfig(TooltipData.StatsMode.AUTO, false, List.of());
        }
        if (!statsElement.isJsonObject()) {
            throw new JsonParseException("'stats' must be an object or null");
        }
        JsonObject stats = statsElement.getAsJsonObject();
        String modeRaw = GsonHelper.getAsString(stats, "mode", "auto").toLowerCase(Locale.ROOT);
        TooltipData.StatsMode mode = switch (modeRaw) {
            case "auto" -> TooltipData.StatsMode.AUTO;
            case "manual" -> TooltipData.StatsMode.MANUAL;
            case "auto_and_manual" -> TooltipData.StatsMode.AUTO_AND_MANUAL;
            default -> throw new JsonParseException(
                    "'stats.mode' must be 'auto', 'manual' or 'auto_and_manual'");
        };
        boolean attributeTooltips = GsonHelper.getAsBoolean(stats, "attribute_tooltips", false);

        List<TooltipData.Stat> manual = new ArrayList<>();
        JsonElement manualElement = stats.get("manual");
        if (manualElement != null && !manualElement.isJsonNull()) {
            if (!manualElement.isJsonArray()) {
                throw new JsonParseException("'stats.manual' must be an array");
            }
            for (JsonElement element : manualElement.getAsJsonArray()) {
                if (!element.isJsonObject()) {
                    throw new JsonParseException("'stats.manual' entries must be objects");
                }
                JsonObject entry = element.getAsJsonObject();
                if (!entry.has("label")) {
                    throw new JsonParseException("'stats.manual' entry requires 'label'");
                }
                if (!entry.has("value")) {
                    throw new JsonParseException("'stats.manual' entry requires 'value'");
                }
                Component label = component(entry.get("label"));
                double value = GsonHelper.getAsDouble(entry, "value");
                String format = GsonHelper.getAsString(entry, "format", "number").toLowerCase(Locale.ROOT);
                boolean percent;
                boolean flat;
                switch (format) {
                    case "number" -> {
                        percent = false;
                        flat = false;
                    }
                    case "percent" -> {
                        percent = true;
                        flat = false;
                    }
                    case "flat" -> {
                        percent = false;
                        flat = true;
                    }
                    default -> throw new JsonParseException(
                            "'stats.manual[].format' must be 'number', 'percent' or 'flat'");
                }
                TextColor color = null;
                JsonElement colorElement = entry.get("color");
                if (colorElement != null && !colorElement.isJsonNull()) {
                    String rawColor = GsonHelper.convertToString(colorElement, "color");
                    color = TextColor.parseColor(rawColor).result()
                            .orElseThrow(() -> new JsonParseException("Invalid stat color '" + rawColor + "'"));
                }
                manual.add(new TooltipData.Stat(label, value, percent, color, flat));
            }
        }
        if (mode == TooltipData.StatsMode.AUTO && !manual.isEmpty()) {
            throw new JsonParseException("'stats.manual' requires stats.mode 'manual' or 'auto_and_manual'");
        }
        return new TooltipData.StatsConfig(mode, attributeTooltips, List.copyOf(manual));
    }

    private static List<Component> textLines(JsonObject json, String key) {
        JsonElement element = json.get(key);
        if (element == null || element.isJsonNull()) {
            return List.of();
        }
        if (!element.isJsonArray()) {
            throw new JsonParseException("'" + key + "' must be an array");
        }
        List<Component> out = new ArrayList<>();
        for (JsonElement line : element.getAsJsonArray()) {
            out.add(component(line));
        }
        return List.copyOf(out);
    }

    /** A JSON string is literal text (supporting §/& color codes); a JSON object is a vanilla text component. */
    private static Component component(JsonElement element) {
        if (element.isJsonPrimitive()) {
            return legacy(element.getAsString());
        }
        return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, element).result()
                .orElseThrow(() -> new JsonParseException("Invalid text component: " + element));
    }

    private static Component legacy(String text) {
        if (text.indexOf(ChatFormatting.PREFIX_CODE) < 0 && text.indexOf('&') < 0) {
            return Component.literal(text);
        }
        MutableComponent out = Component.empty();
        Style style = Style.EMPTY;
        StringBuilder buffer = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if ((c == ChatFormatting.PREFIX_CODE || c == '&') && i + 1 < text.length()) {
                ChatFormatting formatting = ChatFormatting.getByCode(text.charAt(i + 1));
                if (formatting != null) {
                    if (!buffer.isEmpty()) {
                        out.append(Component.literal(buffer.toString()).setStyle(style));
                        buffer.setLength(0);
                    }
                    style = style.applyLegacyFormat(formatting);
                    i++;
                    continue;
                }
            }
            buffer.append(c);
        }
        if (!buffer.isEmpty()) {
            out.append(Component.literal(buffer.toString()).setStyle(style));
        }
        return out;
    }
}
