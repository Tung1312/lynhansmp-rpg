package com.lynhansmp.rpg.compat;

import com.google.common.collect.Multimap;
import com.lynhansmp.rpg.client.ItemStatsReader;
import com.lynhansmp.rpg.tooltip.TooltipData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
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
}
