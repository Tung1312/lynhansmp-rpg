package com.lynhansmp.rpg.tooltip;

import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import net.neoforged.neoforge.common.util.AttributeUtil;
import org.jetbrains.annotations.Nullable;

/** One data-driven tooltip override, loaded from assets/&lt;namespace&gt;/lynhansmp_rpg/tooltips/*.json. */
public record TooltipData(
        int priority,
        List<Target> targets,
        Options options,
        List<Component> lore,
        List<Stat> stats,
        List<Ability> skills,
        List<Ability> passives,
        @Nullable String type,
        @Nullable String rarity,
        @Nullable JsonElement style) {

    public boolean matches(ItemStack stack) {
        for (Target target : targets) {
            if (target.matches(stack)) return true;
        }
        return false;
    }

    /** Lines to append after the item name. Client only: attribute tooltips are gathered client-side. */
    public List<Component> build(ItemStack stack, @Nullable Player player, TooltipContext ctx, TooltipFlag flags) {
        List<Component> out = new ArrayList<>();

        if (!lore.isEmpty()) {
            out.add(Component.empty());
            out.addAll(lore);
        }

        if (options.autoStats()) {
            List<Component> attributeLines = new ArrayList<>();
            AttributeUtil.applyModifierTooltips(stack, attributeLines::add, AttributeTooltipContext.of(player, ctx, flags));
            if (!attributeLines.isEmpty()) {
                out.add(Component.empty());
                out.addAll(attributeLines);
            }
        }

        if (!stats.isEmpty()) {
            out.add(Component.empty());
            for (Stat stat : stats) {
                out.add(stat.toComponent());
            }
        }

        addSection(out, "tooltip.lynhansmp_rpg.skills", skills);
        addSection(out, "tooltip.lynhansmp_rpg.passives", passives);
        return out;
    }

    private void addSection(List<Component> out, String titleKey, List<Ability> abilities) {
        if (abilities.isEmpty()) return;
        out.add(Component.empty());
        out.add(Component.translatable(titleKey).withStyle(ChatFormatting.BOLD).withStyle(Style.EMPTY.withColor(accent())));
        for (int i = 0; i < abilities.size(); i++) {
            if (i > 0) out.add(Component.empty());
            out.addAll(abilities.get(i).toComponents(accent()));
        }
    }

    private TextColor accent() {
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

    public record Stat(Component label, double value, boolean percent, @Nullable TextColor color) {
        public Component toComponent() {
            ChatFormatting sign = value >= 0 ? ChatFormatting.GREEN : ChatFormatting.RED;
            MutableComponent number = Component.literal((value >= 0 ? "+" : "") + TooltipParser.format(value) + (percent ? "%" : ""))
                    .withStyle(Style.EMPTY.withColor(color != null ? color : TextColor.fromLegacyFormat(sign)));
            return number.append(Component.literal(" ")).append(label.copy().withStyle(ChatFormatting.GRAY));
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
