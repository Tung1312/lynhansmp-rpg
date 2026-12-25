package com.lynhansmp.rpg.tooltip;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.lynhansmp.rpg.data.RpgClasses;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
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
        boolean enabled = GsonHelper.getAsBoolean(json, "enabled", true);
        Set<String> allowedClasses = parseClasses(json.get("class"));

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
        return new ItemDefinition(item, rarity, tooltip, enabled, allowedClasses);
    }

    private static Set<String> parseClasses(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) return Set.of();
        List<String> tokens = new ArrayList<>();
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            addClassTokens(element.getAsString(), tokens);
        } else if (element.isJsonArray()) {
            for (JsonElement entry : element.getAsJsonArray()) {
                if (!entry.isJsonPrimitive() || !entry.getAsJsonPrimitive().isString()) {
                    throw new JsonParseException("'class' entries must be strings");
                }
                addClassTokens(entry.getAsString(), tokens);
            }
        } else {
            throw new JsonParseException("'class' must be a string or array of strings");
        }
        Set<String> ids = new LinkedHashSet<>();
        for (String token : tokens) {
            RpgClasses.ClassDef clazz = RpgClasses.find(token);
            if (clazz == null) {
                throw new JsonParseException("Unknown class '" + token + "'");
            }
            ids.add(clazz.id());
        }
        return Set.copyOf(ids);
    }

    private static void addClassTokens(String raw, List<String> out) {
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) out.add(trimmed);
        }
    }

    private static TooltipData parseTooltip(ResourceLocation item, JsonObject json) {
        int priority = GsonHelper.getAsInt(json, "priority", 0);
        boolean replaceVanilla = GsonHelper.getAsBoolean(json, "replace_vanilla", true);
        String type = GsonHelper.getAsString(json, "type", null);
        if (type != null && type.isBlank()) {
            type = null;
        }
        List<Component> lore = italic(componentLines(json, "lore"));
        List<TooltipData.PassiveEntry> passive = passiveEntries(json);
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

    private static List<Component> componentLines(JsonObject json, String key) {
        JsonElement element = json.get(key);
        if (element == null || element.isJsonNull()) {
            return List.of();
        }
        List<Component> out = new ArrayList<>();
        if (element.isJsonArray()) {
            for (JsonElement line : element.getAsJsonArray()) {
                out.addAll(componentLines(line));
            }
        } else {
            out.addAll(componentLines(element));
        }
        return out;
    }

    private static List<Component> italic(List<Component> lines) {
        List<Component> out = new ArrayList<>(lines.size());
        for (Component line : lines) {
            out.add(line.copy().withStyle(ChatFormatting.ITALIC));
        }
        return List.copyOf(out);
    }

    private static List<TooltipData.PassiveEntry> passiveEntries(JsonObject json) {
        JsonElement element = json.get("passive");
        if (element == null || element.isJsonNull()) {
            return List.of();
        }
        List<TooltipData.PassiveEntry> out = new ArrayList<>();
        if (element.isJsonArray()) {
            for (JsonElement entry : element.getAsJsonArray()) {
                addPassive(out, entry);
            }
        } else {
            addPassive(out, element);
        }
        return List.copyOf(out);
    }

    private static void addPassive(List<TooltipData.PassiveEntry> out, JsonElement element) {
        List<Component> lines = componentLines(element);
        if (!lines.isEmpty()) {
            out.add(new TooltipData.PassiveEntry(List.copyOf(lines)));
        }
    }

    /**
     * A string is literal text (supporting §/& color codes and newline line breaks); an object is a
     * vanilla text component. Arrays are accepted as well, and each entry may itself contain newlines.
     */
    private static List<Component> componentLines(JsonElement element) {
        if (element.isJsonPrimitive()) {
            if (!element.getAsJsonPrimitive().isString()) {
                throw new JsonParseException("Tooltip text entries must be strings or text components");
            }
            return legacyLines(element.getAsString());
        }
        if (!element.isJsonObject()) {
            throw new JsonParseException("Tooltip text entries must be strings or text components");
        }
        Component parsed = ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, element).result()
                .orElseThrow(() -> new JsonParseException("Invalid text component: " + element));
        return List.of(parsed);
    }

    private static List<Component> legacyLines(String text) {
        List<Component> lines = new ArrayList<>();
        Style style = Style.EMPTY;
        StringBuilder buffer = new StringBuilder();
        MutableComponent line = Component.empty();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\r') continue;
            if (c == '\n') {
                flush(buffer, style, line);
                lines.add(line);
                line = Component.empty();
                continue;
            }
            if ((c == ChatFormatting.PREFIX_CODE || c == '&') && i + 1 < text.length()) {
                ChatFormatting formatting = ChatFormatting.getByCode(text.charAt(i + 1));
                if (formatting != null) {
                    flush(buffer, style, line);
                    style = style.applyLegacyFormat(formatting);
                    i++;
                    continue;
                }
            }
            buffer.append(c);
        }
        flush(buffer, style, line);
        lines.add(line);
        return lines;
    }

    private static void flush(StringBuilder buffer, Style style, MutableComponent line) {
        if (!buffer.isEmpty()) {
            line.append(Component.literal(buffer.toString()).setStyle(style));
            buffer.setLength(0);
        }
    }

    /** Single-line component for labels: a string uses legacy codes, an object is a vanilla text component. */
    private static Component component(JsonElement element) {
        if (element.isJsonPrimitive()) {
            if (!element.getAsJsonPrimitive().isString()) {
                throw new JsonParseException("Text must be a string or text component");
            }
            List<Component> lines = legacyLines(element.getAsString());
            if (lines.size() == 1) return lines.get(0);
            MutableComponent joined = Component.empty();
            for (int i = 0; i < lines.size(); i++) {
                if (i > 0) joined.append(Component.literal(" "));
                joined.append(lines.get(i));
            }
            return joined;
        }
        if (!element.isJsonObject()) {
            throw new JsonParseException("Text must be a string or text component");
        }
        return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, element).result()
                .orElseThrow(() -> new JsonParseException("Invalid text component: " + element));
    }
}
