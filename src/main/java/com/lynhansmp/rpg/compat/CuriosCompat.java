package com.lynhansmp.rpg.compat;

import com.google.common.collect.Multimap;
import com.lynhansmp.rpg.client.ItemStatsReader;
import com.lynhansmp.rpg.tooltip.TooltipData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotAttribute;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Reads attribute stats from Curios items across their tagged slots. Caller guards with ModList. */
public final class CuriosCompat {
    private CuriosCompat() {}

    public static List<TooltipData.Stat> collectStats(ItemStack stack, LocalPlayer player) {
        if (player == null || !(stack.getItem() instanceof ICurioItem curio)) return List.of();
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("lynhansmp_rpg", "stats");
        for (String tag : CuriosApi.getItemStackSlots(stack, player).keySet()) {
            SlotContext context = new SlotContext(tag, player, 0, false, true);
            Multimap<Holder<Attribute>, AttributeModifier> modifiers = curio.getAttributeModifiers(context, id, stack);
            if (modifiers.isEmpty()) continue;
            List<TooltipData.Stat> stats = new ArrayList<>();
            for (Map.Entry<Holder<Attribute>, AttributeModifier> entry : modifiers.entries()) {
                if (entry.getValue().amount() == 0) continue;
                Attribute attribute = entry.getKey().value();
                if (attribute instanceof SlotAttribute slotAttribute) {
                    Component label = Component.translatable("curios.identifier." + slotAttribute.getIdentifier())
                            .append(" Slots");
                    stats.add(new TooltipData.Stat(label, entry.getValue().amount(), false, null));
                } else {
                    stats.add(ItemStatsReader.stat(entry.getKey(), entry.getValue()));
                }
            }
            if (!stats.isEmpty()) return List.copyOf(stats);
        }
        return List.of();
    }

    public static List<Component> collectSlotLines(ItemStack stack, LocalPlayer player) {
        if (player == null) return List.of();
        Set<String> slots = new TreeSet<>(CuriosApi.getItemStackSlots(stack, player).keySet());
        if (slots.isEmpty()) return List.of();
        MutableComponent names = Component.empty();
        boolean first = true;
        for (String slot : slots) {
            if (!first) names.append(Component.literal(", ").withStyle(ChatFormatting.YELLOW));
            names.append(Component.translatable("curios.identifier." + slot).withStyle(ChatFormatting.YELLOW));
            first = false;
        }
        MutableComponent line = Component.translatable("curios.tooltip.slot").withStyle(ChatFormatting.GOLD)
                .append(" ")
                .append(names);
        return List.of(line);
    }
}
