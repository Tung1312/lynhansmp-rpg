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
        if (width < 0) throw new JsonParseException("'width' must be >= 0");
        return new TooltipData(
                GsonHelper.getAsInt(json, "priority", 0),
                List.copyOf(targets),
                options,
                lore(json),
                abilities(json, "skills"),
                abilities(json, "passives"),
                GsonHelper.getAsString(json, "type", null),
                passive(json),
                width,
                style(json));
    }

    @Nullable
    private static JsonElement style(JsonObject json) {
        JsonElement element = json.get("style");
        if (element == null || element.isJsonNull()) return null;
        if (element.isJsonPrimitive() || element.isJsonObject()) return element;
        throw new JsonParseException("'style' must be a style id or style object");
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

    private static List<Component> passive(JsonObject json) {
        JsonElement element = json.get("passive");
        if (element == null) return List.of();
        List<Component> out = new ArrayList<>();
        for (JsonElement line : element.isJsonArray() ? element.getAsJsonArray() : List.of(element)) {
            if (line.isJsonObject()) {
                JsonObject obj = line.getAsJsonObject();
                if (obj.has("name") && obj.has("description")) {
                    MutableComponent text = Component.empty().append(component(obj.get("name")));
                    List<Component> desc = components(obj, "description");
                    if (!desc.isEmpty()) {
                        text.append(Component.literal(": ").withStyle(ChatFormatting.GRAY));
                        for (int i = 0; i < desc.size(); i++) {
                            if (i > 0) text.append(" ");
                            text.append(desc.get(i));
                        }
                    }
                    out.add(text);
                    continue;
                }
            }
            out.add(component(line));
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

    /** A JSON string is literal text (supporting § color codes); a JSON object is a vanilla text component. */
    private static Component component(JsonElement element) {
        if (element.isJsonPrimitive()) {
            return legacy(element.getAsString());
        }
        return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, element).result()
                .orElseThrow(() -> new JsonParseException("Invalid text component: " + element));
    }

    private static Component legacy(String text) {
        if (text.indexOf(ChatFormatting.PREFIX_CODE) < 0 && text.indexOf('&') < 0) return Component.literal(text);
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
