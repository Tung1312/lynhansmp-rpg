package com.lynhansmp.rpg.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lynhansmp.rpg.LynhanSmpRpg;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/** Reads default item rarities from assets/lynhansmp_rpg/lynhansmp_rpg/rarities.json. */
public final class DefaultRarities {
    private static final String RESOURCE = "/assets/lynhansmp_rpg/lynhansmp_rpg/rarities.json";

    private DefaultRarities() {}

    public static void register(ModifyDefaultComponentsEvent event) {
        for (Map.Entry<String, String> entry : load().entrySet()) {
            ResourceLocation itemId;
            try {
                itemId = ResourceLocation.parse(entry.getKey());
            } catch (RuntimeException e) {
                LynhanSmpRpg.LOG.warn("Invalid rarity item id '{}'", entry.getKey());
                continue;
            }
            if (entry.getValue().isBlank()) continue;
            BuiltInRegistries.ITEM.getHolder(itemId).ifPresent(item -> event.modify(item.value(),
                    builder -> builder.set(ModDataComponents.RARITY.get(), entry.getValue())));
        }
    }

    private static Map<String, String> load() {
        Map<String, String> result = new LinkedHashMap<>();
        try (InputStream in = DefaultRarities.class.getResourceAsStream(RESOURCE)) {
            if (in == null) return result;
            JsonElement root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            if (!root.isJsonObject()) {
                LynhanSmpRpg.LOG.warn("Rarity file must be a JSON object");
                return result;
            }
            JsonObject json = root.getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isString()) {
                    result.put(entry.getKey(), entry.getValue().getAsString());
                }
            }
        } catch (Exception e) {
            LynhanSmpRpg.LOG.warn("Failed to read default item rarities", e);
        }
        return result;
    }
}
