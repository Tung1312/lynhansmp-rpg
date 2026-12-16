package com.lynhansmp.rpg.compat;

import com.google.gson.JsonPrimitive;
import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.client.TooltipRarity;
import com.lynhansmp.rpg.data.RarityDefaults;
import com.mojang.serialization.JsonOps;
import dev.obscuria.fragmentum.api.common.color.ARGB;
import dev.obscuria.tooltips.client.tooltip.TooltipStyle;
import dev.obscuria.tooltips.client.tooltip.element.QuadPalette;
import dev.obscuria.tooltips.client.tooltip.element.panel.ColorRectPanel;
import dev.obscuria.tooltips.client.tooltip.element.panel.TooltipPanel;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/** Resolves Obscure Tooltips styles from effective rarity/theme, tinting the panel border with rarity accent. */
public final class ObscureTooltipsCompat {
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
        String rarity = TooltipRarity.effectiveRarity(stack);
        if (rarity == null || rarity.isBlank()) {
            return null;
        }
        rarity = rarity.toLowerCase(Locale.ROOT);
        String theme = RarityDefaults.styleThemeFor(rarity);
        if (ModList.get().isLoaded("irons_spellbooks")) {
            String school = IronsSpellbooksCompat.scrollSchool(stack);
            if (school != null) {
                theme = SCROLL_THEMES.getOrDefault(school, theme);
            }
        }
        ResourceLocation resolved = ResourceLocation.fromNamespaceAndPath(
                LynhanSmpRpg.MOD_ID, theme + "_" + rarity);
        TooltipStyle style = TooltipStyle.CODEC
                .parse(JsonOps.INSTANCE, new JsonPrimitive(resolved.toString()))
                .result().orElse(null);
        if (style == null && WARNED.add(resolved.toString())) {
            LynhanSmpRpg.LOG.warn("Skipping unresolved Obscure tooltip style: {}", resolved);
        }
        return style != null && style.panel().orElse(null) instanceof ColorRectPanel rect
                ? withRarityAccent(style, rect, RarityDefaults.accentFor(rarity))
                : style;
    }

    private static TooltipStyle withRarityAccent(TooltipStyle style, ColorRectPanel panel, @Nullable TextColor accent) {
        if (accent == null) {
            return style;
        }
        QuadPalette border = panel.border();
        QuadPalette tinted = new QuadPalette(
                tint(border.topLeft(), accent),
                tint(border.topRight(), accent),
                tint(border.bottomLeft(), accent),
                tint(border.bottomRight(), accent));
        TooltipPanel recolored = new ColorRectPanel(panel.background(), tinted);
        return new TooltipStyle(Optional.of(recolored), style.frame(), style.slot(), style.icon(), style.effects());
    }

    private static ARGB tint(ARGB alphaSource, TextColor accent) {
        int rgb = accent.getValue();
        return new ARGB(
                alphaSource.getAlpha(),
                ((rgb >> 16) & 0xFF) / 255f,
                ((rgb >> 8) & 0xFF) / 255f,
                (rgb & 0xFF) / 255f);
    }
}
