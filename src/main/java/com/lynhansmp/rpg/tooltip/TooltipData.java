package com.lynhansmp.rpg.tooltip;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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
        List<PassiveEntry> passive,
        @Nullable String type,
        StatsConfig stats) {
    public static TooltipData common(ResourceLocation item) {
        return new TooltipData(item, 0, true, List.of(), List.of(), null,
                new StatsConfig(StatsMode.AUTO, false, List.of()));
    }

    public boolean matches(ItemStack stack) {
        return item.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    /** One passive bullet; extra lines come from explicit newlines and get no bullet. */
    public record PassiveEntry(List<Component> lines) {}

    public enum StatsMode {
        AUTO,
        MANUAL,
        AUTO_AND_MANUAL
    }

    public record StatsConfig(StatsMode mode, boolean attributeTooltips, List<Stat> manual) {}

    public record Breakdown(double base, double enchant, double upgrade) {}

    public record Stat(Component label, double value, boolean percent, @Nullable TextColor color, boolean flat,
                       @Nullable Breakdown breakdown, @Nullable String suffix) {
        private static final double EPSILON = 1.0E-9;

        public Stat(Component label, double value, boolean percent, @Nullable TextColor color, boolean flat,
                    @Nullable Breakdown breakdown) {
            this(label, value, percent, color, flat, breakdown, null);
        }

        public Stat(Component label, double value, boolean percent, @Nullable TextColor color, boolean flat) {
            this(label, value, percent, color, flat, null, null);
        }

        public Stat(Component label, double value, boolean percent, @Nullable TextColor color) {
            this(label, value, percent, color, false, null, null);
        }

        public Component labelComponent() {
            return label.copy().withStyle(ChatFormatting.GRAY);
        }

        public Component valueComponent() {
            return valueComponent(false);
        }

        public Component valueComponent(boolean expanded) {
            if (expanded && breakdown != null) {
                return expandedValueComponent();
            }
            String text = format(value) + (percent ? "%" : "") + (suffix == null ? "" : suffix);
            TextColor totalColor = color;
            if (totalColor == null && breakdown != null && (Math.abs(breakdown.enchant()) > EPSILON
                    || Math.abs(breakdown.upgrade()) > EPSILON)) {
                totalColor = TextColor.fromLegacyFormat(ChatFormatting.GOLD);
            }
            if (flat) {
                return Component.literal(text).withStyle(Style.EMPTY.withColor(totalColor != null
                        ? totalColor : TextColor.fromLegacyFormat(ChatFormatting.GREEN)));
            }
            ChatFormatting sign = value >= 0 ? ChatFormatting.GREEN : ChatFormatting.RED;
            return Component.literal((value >= 0 ? "+" : "") + text)
                    .withStyle(Style.EMPTY.withColor(totalColor != null ? totalColor : TextColor.fromLegacyFormat(sign)));
        }

        private Component expandedValueComponent() {
            MutableComponent result = Component.empty();
            double base = breakdown.base();
            String baseText = format(base) + (percent ? "%" : "") + (suffix == null ? "" : suffix);
            if (!flat) {
                baseText = (base >= 0 ? "+" : "") + baseText;
            }
            ChatFormatting baseSign = base >= 0 ? ChatFormatting.GREEN : ChatFormatting.RED;
            TextColor baseColor = color != null
                    ? color
                    : TextColor.fromLegacyFormat(flat ? ChatFormatting.GREEN : baseSign);
            result.append(Component.literal(baseText).withStyle(Style.EMPTY.withColor(baseColor)));
            appendBonus(result, breakdown.enchant(), ChatFormatting.BLUE);
            appendBonus(result, breakdown.upgrade(), ChatFormatting.GOLD);
            return result;
        }

        private void appendBonus(MutableComponent result, double bonus, ChatFormatting formatting) {
            if (Math.abs(bonus) <= EPSILON) return;
            String sign = bonus >= 0 ? "+" : "-";
            result.append(Component.literal(" (" + sign + format(Math.abs(bonus)) + (percent ? "%" : "") + ")")
                    .withStyle(Style.EMPTY.withColor(TextColor.fromLegacyFormat(formatting))));
        }
    }

    private static String format(double value) {
        if (value == Math.rint(value) && Math.abs(value) < 1.0E15) {
            return Long.toString((long) value);
        }
        String text = String.format(java.util.Locale.ROOT, "%.2f", value);
        int dot = text.indexOf('.');
        if (dot >= 0) {
            int end = text.length();
            while (end > dot + 1 && text.charAt(end - 1) == '0') {
                end--;
            }
            if (end == dot + 1) {
                end = dot;
            }
            text = text.substring(0, end);
        }
        return "-0".equals(text) ? "0" : text;
    }
}
