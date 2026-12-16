package com.lynhansmp.rpg.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.data.ModDataComponents;
import com.lynhansmp.rpg.tooltip.TooltipData;
import com.lynhansmp.rpg.tooltip.TooltipManager;
import com.mojang.serialization.JsonOps;
import dev.obscuria.tooltips.client.tooltip.TooltipStyle;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/** Resolves tooltip JSON styles to Obscure Tooltips styles, adapting to item school/rarity. */
public final class ObscureTooltipsCompat {
    private static final List<String> RARITIES =
            List.of("common", "uncommon", "rare", "epic", "legendary", "mythic", "unique");
    private static final Map<String, String> SCROLL_THEMES = Map.of(
            "fire", "flame",
            "ice", "frost",
            "lightning", "lightning",
            "holy", "holy",
            "ender", "void",
            "blood", "blood",
            "evocation", "arcane",
            "nature", "nature",
            "eldritch", "eldritch");
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private ObscureTooltipsCompat() {}

    @Nullable
    public static TooltipStyle styleFor(ItemStack stack) {
        TooltipData data = TooltipManager.find(stack);
        if (data == null || data.style() == null) return null;
        if (ModList.get().isLoaded("irons_spellbooks")
                && IronsSpellbooksCompat.hasUnlearnedSpell(stack, Minecraft.getInstance().player)) {
            TooltipStyle locked = TooltipStyle.CODEC
                    .parse(JsonOps.INSTANCE, new JsonPrimitive(LynhanSmpRpg.MOD_ID + ":locked"))
                    .result().orElse(null);
            if (locked != null) return locked;
        }
        JsonElement configured = data.style();
        JsonElement effective = configured;
        if (configured.isJsonPrimitive()) {
            ResourceLocation id = ResourceLocation.tryParse(configured.getAsString());
            if (id != null && LynhanSmpRpg.MOD_ID.equals(id.getNamespace())) {
                String[] theme = splitTheme(id.getPath());
                if (theme != null) {
                    String actualRarity = actualRarity(stack);
                    String resolvedTheme = actualTheme(stack, theme[0]);
                    String rarity = actualRarity != null ? actualRarity : theme[1];
                    ResourceLocation resolved = ResourceLocation.fromNamespaceAndPath(
                            LynhanSmpRpg.MOD_ID, resolvedTheme + "_" + rarity);
                    effective = new JsonPrimitive(resolved.toString());
                }
            }
        }

        TooltipStyle style = (effective.isJsonObject()
                        ? TooltipStyle.DIRECT_CODEC
                        : TooltipStyle.CODEC)
                .parse(JsonOps.INSTANCE, effective)
                .result()
                .orElse(null);
        if (style == null) {
            if (WARNED.add(effective.toString())) {
                LynhanSmpRpg.LOG.warn("Skipping unresolved Obscure tooltip style: {}", effective);
            }
        }
        return style;
    }

    private static String[] splitTheme(String path) {
        for (String rarity : RARITIES) {
            String suffix = "_" + rarity;
            if (path.endsWith(suffix) && path.length() > suffix.length()) {
                return new String[] {path.substring(0, path.length() - suffix.length()), rarity};
            }
        }
        return null;
    }

    private static String actualTheme(ItemStack stack, String fallback) {
        if (ModList.get().isLoaded("irons_spellbooks")) {
            String school = IronsSpellbooksCompat.scrollSchool(stack);
            if (school != null) return SCROLL_THEMES.getOrDefault(school, fallback);
        }
        return fallback;
    }

    private static String actualRarity(ItemStack stack) {
        if (ModList.get().isLoaded("irons_spellbooks")) {
            String scrollRarity = IronsSpellbooksCompat.scrollRarity(stack);
            if (scrollRarity != null) return scrollRarity.toLowerCase();
        }
        String rarity = stack.get(ModDataComponents.RARITY.get());
        return rarity == null || rarity.isBlank() ? null : rarity.toLowerCase();
    }
}
