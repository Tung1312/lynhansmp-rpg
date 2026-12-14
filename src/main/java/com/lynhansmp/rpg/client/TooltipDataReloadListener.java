package com.lynhansmp.rpg.client;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.lynhansmp.rpg.tooltip.TooltipManager;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/** Reads assets/&lt;namespace&gt;/lynhansmp_rpg/tooltips/*.json from the client resource packs. */
public final class TooltipDataReloadListener extends SimpleJsonResourceReloadListener {
    public TooltipDataReloadListener() {
        super(new Gson(), "lynhansmp_rpg/tooltips");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        TooltipManager.load(files);
    }
}
