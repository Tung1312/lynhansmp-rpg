package com.lynhansmp.rpg.data;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.network.RpgDataSyncPayload;
import com.lynhansmp.rpg.tooltip.ItemDefinitionManager;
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
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/** Server datapack loader for rpg/items and rpg/rarity_definitions JSON directories. */
public final class RpgDataReloadListener extends SimplePreparableReloadListener<RpgDataReloadListener.Snapshot> {
    public static final String ITEM_DIRECTORY = "rpg/items";
    public static final String RARITY_DEFINITION_DIRECTORY = "rpg/rarity_definitions";
    private static final Gson GSON = new Gson();
    private static volatile RpgDataSyncPayload currentPayload =
            new RpgDataSyncPayload(Map.of(), Map.of());

    private RpgDataReloadListener() {}

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new RpgDataReloadListener());
    }

    public static RpgDataSyncPayload currentPayload() {
        return currentPayload;
    }

    @Override
    protected Snapshot prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, JsonElement> items = new HashMap<>();
        SimpleJsonResourceReloadListener.scanDirectory(resourceManager, ITEM_DIRECTORY, GSON, items);
        Map<ResourceLocation, JsonElement> rarityDefinitions = new HashMap<>();
        SimpleJsonResourceReloadListener.scanDirectory(resourceManager, RARITY_DEFINITION_DIRECTORY, GSON, rarityDefinitions);
        return new Snapshot(toRawMap(items), toRawMap(rarityDefinitions));
    }

    @Override
    protected void apply(Snapshot snapshot, ResourceManager resourceManager, ProfilerFiller profiler) {
        ItemDefinitionManager.applySynced(snapshot.itemDefinitions(), snapshot.rarityDefinitions());
        currentPayload = new RpgDataSyncPayload(snapshot.itemDefinitions(), snapshot.rarityDefinitions());
        LynhanSmpRpg.LOG.info("Loaded {} item definition file(s) and {} rarity definition file(s) from server datapack",
                snapshot.itemDefinitions().size(), snapshot.rarityDefinitions().size());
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

    public record Snapshot(Map<String, String> itemDefinitions, Map<String, String> rarityDefinitions) {}
}
