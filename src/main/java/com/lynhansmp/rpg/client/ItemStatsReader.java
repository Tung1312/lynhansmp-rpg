package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.tooltip.TooltipData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Reads stat lines from the item's own attribute modifiers instead of declaring them in tooltip data. */
public final class ItemStatsReader {
    private ItemStatsReader() {}

    public static List<TooltipData.Stat> read(ItemStack stack) {
        ItemAttributeModifiers modifiers = stack.get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS);
        if (modifiers == null || modifiers.modifiers().isEmpty()) return List.of();
        List<TooltipData.Stat> stats = new ArrayList<>();
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.modifier().amount() == 0) continue;
            stats.add(stat(entry.attribute(), entry.modifier()));
        }
        return List.copyOf(stats);
    }

    public static TooltipData.Stat stat(Holder<Attribute> attribute, AttributeModifier modifier) {
        boolean percent = modifier.operation() != AttributeModifier.Operation.ADD_VALUE;
        double value = percent ? modifier.amount() * 100.0 : modifier.amount();
        return new TooltipData.Stat(Component.translatable(attribute.value().getDescriptionId()), value, percent, null);
    }
}
