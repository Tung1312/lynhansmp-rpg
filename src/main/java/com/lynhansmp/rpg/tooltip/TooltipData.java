package com.lynhansmp.rpg.tooltip;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** One data-driven tooltip override, loaded from assets/&lt;namespace&gt;/lynhansmp_rpg/tooltips/*.json. */
public record TooltipData(
        int priority,
        List<Target> targets,
        Options options,
        List<Component> lore,
        List<Ability> skills,
        List<Ability> passives,
        @Nullable String type,
        List<Component> passive) {
    public boolean matches(ItemStack stack) {
        for (Target target : targets) {
            if (target.matches(stack)) return true;
        }
        return false;
    }

    public TextColor accent() {
        return options.accent() != null ? options.accent() : TextColor.fromLegacyFormat(ChatFormatting.AQUA);
    }

    public record Target(ResourceLocation id, @Nullable TagKey<Item> tag) {
        static Target parse(String value) {
            if (value.startsWith("#")) {
                ResourceLocation id = ResourceLocation.parse(value.substring(1));
                return new Target(id, TagKey.create(Registries.ITEM, id));
            }
            return new Target(ResourceLocation.parse(value), null);
        }

        public boolean matches(ItemStack stack) {
            return tag != null ? stack.is(tag) : id.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        }
    }

    public record Options(boolean replace, boolean autoStats, @Nullable TextColor accent) {}

    public record Stat(Component label, double value, boolean percent, @Nullable TextColor color, boolean flat,
                       @Nullable Component bonus) {
        public Stat(Component label, double value, boolean percent, @Nullable TextColor color) {
            this(label, value, percent, color, false, null);
        }

        public Stat(Component label, double value, boolean percent, @Nullable TextColor color, boolean flat) {
            this(label, value, percent, color, flat, null);
        }

        public Component labelComponent() {
            return label.copy().withStyle(ChatFormatting.GRAY);
        }

        public Component valueComponent() {
            String text = TooltipParser.format(value) + (percent ? "%" : "");
            Component base;
            if (flat) {
                base = Component.literal(text).withStyle(Style.EMPTY.withColor(
                        color != null ? color : TextColor.fromLegacyFormat(ChatFormatting.GREEN)));
            } else {
                ChatFormatting sign = value >= 0 ? ChatFormatting.GREEN : ChatFormatting.RED;
                base = Component.literal((value >= 0 ? "+" : "") + text)
                        .withStyle(Style.EMPTY.withColor(color != null ? color : TextColor.fromLegacyFormat(sign)));
            }
            return bonus == null ? base : base.copy().append(bonus);
        }
    }

    public record Ability(Component name, List<Component> description, @Nullable Component meta) {
        public List<Component> toComponents(TextColor accent) {
            List<Component> out = new ArrayList<>();
            out.add(Component.literal("» ").withStyle(ChatFormatting.DARK_GRAY).append(name.copy().withStyle(Style.EMPTY.withColor(accent))));
            for (Component line : description) {
                out.add(Component.literal("  ").append(line.getStyle().getColor() == null ? line.copy().withStyle(ChatFormatting.GRAY) : line));
            }
            if (meta != null) {
                out.add(Component.literal("  ").append(meta.copy().withStyle(ChatFormatting.DARK_GRAY)));
            }
            return out;
        }
    }
}
