package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.tooltip.TooltipData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Reads stat lines from the item's own attribute modifiers instead of declaring them in tooltip data. */
public final class ItemStatsReader {
    private ItemStatsReader() {}

    public static List<TooltipData.Stat> read(ItemStack stack) {
        ItemAttributeModifiers modifiers = stack.getAttributeModifiers();
        if (modifiers.modifiers().isEmpty()) return List.of();
        List<ItemAttributeModifiers.Entry> entries = modifiers.modifiers();
        boolean[] handled = new boolean[entries.size()];
        List<TooltipData.Stat> stats = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            ItemAttributeModifiers.Entry entry = entries.get(i);
            if (handled[i] || entry.modifier().amount() == 0) continue;
            Holder<Attribute> attribute = entry.attribute();
            if (isFlat(attribute)) {
                double base = flatBase(attribute);
                double total = base;
                for (int j = 0; j < entries.size(); j++) {
                    ItemAttributeModifiers.Entry other = entries.get(j);
                    if (!other.attribute().is(attribute)) continue;
                    handled[j] = true;
                    double amount = other.modifier().amount();
                    total += switch (other.modifier().operation()) {
                        case ADD_VALUE -> amount;
                        case ADD_MULTIPLIED_BASE -> amount * base;
                        case ADD_MULTIPLIED_TOTAL -> amount * total;
                    };
                }
                stats.add(new TooltipData.Stat(attributeLabel(attribute).label(),
                        total, false, null, true));
            } else {
                handled[i] = true;
                stats.add(stat(entry.attribute(), entry.modifier()));
            }
        }
        return List.copyOf(stats);
    }

    public static TooltipData.Stat stat(Holder<Attribute> attribute, AttributeModifier modifier) {
        if (isFlat(attribute)) {
            double base = flatBase(attribute);
            double amount = modifier.amount();
            double total = switch (modifier.operation()) {
                case ADD_VALUE -> base + amount;
                case ADD_MULTIPLIED_BASE -> base + amount * base;
                case ADD_MULTIPLIED_TOTAL -> base + amount * base;
            };
            return new TooltipData.Stat(attributeLabel(attribute).label(),
                    total, false, null, true);
        }
        AttributeLabel attrLabel = attributeLabel(attribute);
        boolean scalingPercent = modifier.operation() != AttributeModifier.Operation.ADD_VALUE;
        boolean percent = attrLabel.percent() || scalingPercent;
        double value = scalingPercent ? modifier.amount() * 100.0 : modifier.amount();
        return new TooltipData.Stat(attrLabel.label(), value, percent, null);
    }

    private record AttributeLabel(Component label, boolean percent) {}

    private static AttributeLabel attributeLabel(Holder<Attribute> attribute) {
        if (attribute.is(Attributes.ENTITY_INTERACTION_RANGE)) {
            return new AttributeLabel(Component.literal("Attack Range"), false);
        }
        Component label = Component.translatable(attribute.value().getDescriptionId());
        String text = label.getString();
        if (text.startsWith("% ")) {
            return new AttributeLabel(Component.literal(text.substring(2)), true);
        }
        return new AttributeLabel(label, false);
    }

    private static boolean isFlat(Holder<Attribute> attribute) {
        return attribute.is(Attributes.ATTACK_DAMAGE) || attribute.is(Attributes.ATTACK_SPEED);
    }

    private static double flatBase(Holder<Attribute> attribute) {
        return attribute.is(Attributes.ATTACK_DAMAGE) ? 1.0 : attribute.value().getDefaultValue();
    }
}
