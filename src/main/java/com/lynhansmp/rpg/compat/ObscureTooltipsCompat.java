package com.lynhansmp.rpg.compat;

import com.google.gson.JsonElement;
import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.tooltip.TooltipData;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import dev.obscuria.tooltips.client.registry.TooltipRegistries;
import dev.obscuria.tooltips.client.tooltip.TooltipDefinition;
import dev.obscuria.tooltips.client.tooltip.TooltipStyle;
import dev.obscuria.tooltips.client.tooltip.filter.AlwaysFilter;
import dev.obscuria.tooltips.client.tooltip.filter.ItemFilter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Bridges our style JSON field into Obscure Tooltips' definition registry. */
public final class ObscureTooltipsCompat {
    private ObscureTooltipsCompat() {}

    public static void applyStyle(TooltipData data) {
        JsonElement json = data.style();
        if (json == null) return;

        Codec<TooltipStyle> codec = json.isJsonPrimitive() ? TooltipStyle.CODEC : TooltipStyle.DIRECT_CODEC;
        TooltipStyle style = codec.parse(JsonOps.INSTANCE, json).result().orElse(null);
        if (style == null) {
            LynhanSmpRpg.LOG.warn("Skipping unresolved Obscure tooltip style: {}", json);
            return;
        }

        ItemFilter filter = new ItemFilter() {
            @Override
            public MapCodec<? extends ItemFilter> codec() {
                return AlwaysFilter.CODEC;
            }

            @Override
            public boolean test(ItemStack stack) {
                return data.matches(stack);
            }
        };
        ResourceLocation key = ResourceLocation.fromNamespaceAndPath(
                LynhanSmpRpg.MOD_ID, "data_" + Integer.toHexString(System.identityHashCode(data)));
        TooltipRegistries.Resource.TOOLTIP_DEFINITION.register(
                key, new TooltipDefinition(1000 + data.priority(), style, filter));
        TooltipRegistries.Resource.TOOLTIP_DEFINITION.onReloadEnd();
    }
}
