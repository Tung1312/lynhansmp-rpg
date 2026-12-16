package com.lynhansmp.rpg.tooltip;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Display section of a synced item definition. */
public record TooltipData(
        ResourceLocation item,
        int priority,
        boolean replaceVanilla,
        List<Component> lore,
        List<Component> passive,
        @Nullable String type,
        StatsConfig stats) {
    public boolean matches(ItemStack stack) {
        return item.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public enum StatsMode {
        AUTO,
        MANUAL,
        AUTO_AND_MANUAL
    }

    public record StatsConfig(StatsMode mode, boolean attributeTooltips, List<Stat> manual) {}

    public record Stat(Component label, double value, boolean percent, @Nullable TextColor color, boolean flat) {
        public Stat(Component label, double value, boolean percent, @Nullable TextColor color) {
            this(label, value, percent, color, false);
        }

        public Component labelComponent() {
            return label.copy().withStyle(ChatFormatting.GRAY);
        }

        public Component valueComponent() {
            String text = format(value) + (percent ? "%" : "");
            if (flat) {
                return Component.literal(text).withStyle(Style.EMPTY.withColor(
                        color != null ? color : TextColor.fromLegacyFormat(ChatFormatting.GREEN)));
            }
            ChatFormatting sign = value >= 0 ? ChatFormatting.GREEN : ChatFormatting.RED;
            return Component.literal((value >= 0 ? "+" : "") + text)
                    .withStyle(Style.EMPTY.withColor(color != null ? color : TextColor.fromLegacyFormat(sign)));
        }
    }

    private static String format(double value) {
        if (value == Math.rint(value) && Math.abs(value) < 1.0E15) {
            return Long.toString((long) value);
        }
        String text = String.format(java.util.Locale.ROOT, "%.2f", value);
        return text.endsWith("0") ? text.substring(0, text.length() - 1) : text;
    }
}
