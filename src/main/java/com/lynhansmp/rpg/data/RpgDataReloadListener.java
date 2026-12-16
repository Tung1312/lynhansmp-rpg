package com.lynhansmp.rpg.data;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.network.TooltipSyncPayload;
import com.lynhansmp.rpg.tooltip.TooltipParser;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Server datapack loader for rpg/tooltips and rpg/rarities JSON directories. */
public final class RpgDataReloadListener extends SimplePreparableReloadListener<RpgDataReloadListener.Snapshot> {
    public static final String TOOLTIP_DIRECTORY = "rpg/tooltips";
    public static final String RARITY_DIRECTORY = "rpg/rarities";
    public static final String RARITY_DEFINITION_DIRECTORY = "rpg/rarity_definitions";
    private static final Gson GSON = new Gson();
    private static final Logger LOGGER = LoggerFactory.getLogger("lynhansmp_rpg/datapack");
    private static volatile TooltipSyncPayload currentPayload =
            new TooltipSyncPayload(Map.of(), Map.of(), Map.of());

    private RpgDataReloadListener() {}

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new RpgDataReloadListener());
    }

    public static TooltipSyncPayload currentPayload() {
        return currentPayload;
    }

    @Override
    protected Snapshot prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, JsonElement> tooltips = new HashMap<>();
        SimpleJsonResourceReloadListener.scanDirectory(resourceManager, TOOLTIP_DIRECTORY, GSON, tooltips);
        Map<ResourceLocation, JsonElement> rarities = new HashMap<>();
        SimpleJsonResourceReloadListener.scanDirectory(resourceManager, RARITY_DIRECTORY, GSON, rarities);
        Map<ResourceLocation, JsonElement> rarityDefinitions = new HashMap<>();
        SimpleJsonResourceReloadListener.scanDirectory(resourceManager, RARITY_DEFINITION_DIRECTORY, GSON, rarityDefinitions);
        return new Snapshot(toRawMap(tooltips), toRawMap(rarities), toRawMap(rarityDefinitions));
    }

    @Override
    protected void apply(Snapshot snapshot, ResourceManager resourceManager, ProfilerFiller profiler) {
        validateTooltips(snapshot.tooltips());
        RarityDefaults.applySynced(snapshot.rarities(), snapshot.rarityDefinitions());
        currentPayload = new TooltipSyncPayload(snapshot.tooltips(), snapshot.rarities(),
                snapshot.rarityDefinitions());
        LynhanSmpRpg.LOG.info("Loaded {} tooltip file(s), {} rarity file(s), {} rarity definition file(s) from server datapack",
                snapshot.tooltips().size(), snapshot.rarities().size(), snapshot.rarityDefinitions().size());
    }

    private static Map<String, String> toRawMap(Map<ResourceLocation, JsonElement> files) {
        List<ResourceLocation> keys = new ArrayList<>(files.keySet());
        keys.sort(Comparator.comparing(ResourceLocation::toString));
        Map<String, String> result = new LinkedHashMap<>();
        for (ResourceLocation key : keys) {
            result.put(key.toString(), files.get(key).toString());
        }
        return Collections.unmodifiableMap(result);
    }

    private static void validateTooltips(Map<String, String> files) {
        for (Map.Entry<String, String> entry : files.entrySet()) {
            try {
                JsonElement root = JsonParser.parseString(entry.getValue());
                TooltipParser.parse(GsonHelper.convertToJsonObject(root, entry.getKey()));
            } catch (RuntimeException e) {
                LOGGER.error("Skipping invalid tooltip data '{}': {}", entry.getKey(), e.getMessage());
            }
        }
    }

    public record Snapshot(Map<String, String> tooltips, Map<String, String> rarities,
                           Map<String, String> rarityDefinitions) {}
}
