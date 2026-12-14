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
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.jetbrains.annotations.Nullable;

/** Parses one tooltip JSON file. A malformed entry is skipped, never fatal. */
public final class TooltipParser {
    private TooltipParser() {}

    public static TooltipData parse(JsonObject json) {
        List<TooltipData.Target> targets = new ArrayList<>();
        for (JsonElement element : GsonHelper.getAsJsonArray(json, "items")) {
            targets.add(TooltipData.Target.parse(GsonHelper.convertToString(element, "items")));
        }
        if (targets.isEmpty()) {
            throw new JsonParseException("'items' must not be empty");
        }

        TooltipData.Options options = new TooltipData.Options(
                GsonHelper.getAsBoolean(json, "replace", true),
                GsonHelper.getAsBoolean(json, "auto_stats", false),
                color(json, "accent"));
        int width = GsonHelper.getAsInt(json, "width", 0);
        if (width < 0) {
            throw new JsonParseException("'width' must be >= 0");
        }

        return new TooltipData(
                GsonHelper.getAsInt(json, "priority", 0),
                List.copyOf(targets),
                options,
                lore(json),
                stats(json),
                abilities(json, "skills"),
                abilities(json, "passives"),
                GsonHelper.getAsString(json, "type", null),
                GsonHelper.getAsString(json, "rarity", null),
                style(json),
                width);
    }

    @Nullable
    private static JsonElement style(JsonObject json) {
        JsonElement element = json.get("style");
        if (element == null || element.isJsonNull()) return null;
        if (!element.isJsonPrimitive() && !element.isJsonObject()) {
            throw new JsonParseException("'style' must be a style id or object");
        }
        return element;
    }

    static String format(double value) {
        if (value == Math.rint(value) && Math.abs(value) < 1.0E15) {
            return Long.toString((long) value);
        }
        String text = String.format(Locale.ROOT, "%.2f", value);
        return text.endsWith("0") ? text.substring(0, text.length() - 1) : text;
    }

    private static List<Component> lore(JsonObject json) {
        JsonElement element = json.get("lore");
        if (element == null) return List.of();
        List<Component> out = new ArrayList<>();
        for (JsonElement line : asArray(element, "lore")) {
            out.add(line.isJsonPrimitive()
                    ? Component.literal(line.getAsString()).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
                    : component(line));
        }
        return List.copyOf(out);
    }

    private static List<TooltipData.Stat> stats(JsonObject json) {
        JsonElement element = json.get("stats");
        if (element == null) return List.of();
        List<TooltipData.Stat> out = new ArrayList<>();
        for (JsonElement line : asArray(element, "stats")) {
            JsonObject obj = GsonHelper.convertToJsonObject(line, "stats");
            String attributeId = GsonHelper.getAsString(obj, "attribute", null);
            Component label;
            if (attributeId != null) {
                Holder<Attribute> attribute = BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(attributeId))
                        .orElseThrow(() -> new JsonParseException("Unknown attribute '" + attributeId + "'"));
                label = Component.translatable(attribute.value().getDescriptionId());
            } else {
                label = component(GsonHelper.getNonNull(obj, "label"));
            }
            out.add(new TooltipData.Stat(label, GsonHelper.getAsDouble(obj, "value"),
                    GsonHelper.getAsBoolean(obj, "percent", false), color(obj, "color")));
        }
        return List.copyOf(out);
    }

    private static List<TooltipData.Ability> abilities(JsonObject json, String key) {
        JsonElement element = json.get(key);
        if (element == null) return List.of();
        List<TooltipData.Ability> out = new ArrayList<>();
        for (JsonElement line : asArray(element, key)) {
            JsonObject obj = GsonHelper.convertToJsonObject(line, key);
            out.add(new TooltipData.Ability(component(GsonHelper.getNonNull(obj, "name")), components(obj, "description"), meta(obj)));
        }
        return List.copyOf(out);
    }

    /** "Right Click · 8s cooldown · 20 Mana" — only the parts the entry defines. */
    @Nullable
    private static Component meta(JsonObject obj) {
        MutableComponent meta = Component.empty();
        boolean empty = true;
        if (obj.has("trigger")) {
            meta.append(Component.translatable("tooltip.lynhansmp_rpg.trigger", component(obj.get("trigger"))));
            empty = false;
        }
        if (obj.has("cooldown")) {
            if (!empty) meta.append(Component.literal(" · "));
            meta.append(Component.translatable("tooltip.lynhansmp_rpg.cooldown", format(GsonHelper.getAsDouble(obj, "cooldown")) + "s"));
            empty = false;
        }
        if (obj.has("cost")) {
            if (!empty) meta.append(Component.literal(" · "));
            meta.append(Component.translatable("tooltip.lynhansmp_rpg.cost", component(obj.get("cost"))));
        }
        return empty ? null : meta;
    }

    private static List<Component> components(JsonObject json, String key) {
        JsonElement element = json.get(key);
        if (element == null) return List.of();
        if (!element.isJsonArray()) return List.of(component(element));
        List<Component> out = new ArrayList<>();
        for (JsonElement line : element.getAsJsonArray()) {
            out.add(component(line));
        }
        return List.copyOf(out);
    }

    /** A JSON string is literal text; a JSON object is a vanilla text component. */
    private static Component component(JsonElement element) {
        if (element.isJsonPrimitive()) {
            return Component.literal(element.getAsString());
        }
        return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, element).result()
                .orElseThrow(() -> new JsonParseException("Invalid text component: " + element));
    }

    @Nullable
    private static TextColor color(JsonObject json, String key) {
        String raw = GsonHelper.getAsString(json, key, null);
        if (raw == null) return null;
        return TextColor.parseColor(raw).result()
                .orElseThrow(() -> new JsonParseException("Invalid color '" + raw + "'"));
    }

    private static JsonArray asArray(JsonElement element, String key) {
        if (!element.isJsonArray()) {
            throw new JsonParseException("'" + key + "' must be an array");
        }
        return element.getAsJsonArray();
    }
}
