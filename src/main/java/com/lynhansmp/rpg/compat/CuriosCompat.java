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
import net.neoforged.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotAttribute;
import top.theillusivec4.curios.api.SlotContext;

/** Reads attribute stats from Curios items across their tagged slots. Caller guards with ModList. */
public final class CuriosCompat {
    private CuriosCompat() {}

    public static List<TooltipData.Stat> collectStats(ItemStack stack, LocalPlayer player) {
        if (player == null) return List.of();
        boolean ironsLoaded = ModList.get().isLoaded("irons_spellbooks");
        String upgradedSlot = ironsLoaded ? IronsSpellbooksCompat.upgradedSlot(stack) : null;
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("lynhansmp_rpg", "stats");
        for (String tag : CuriosApi.getItemStackSlots(stack, player).keySet()) {
            SlotContext context = new SlotContext(tag, player, 0, false, true);
            Multimap<Holder<Attribute>, AttributeModifier> modifiers =
                    CuriosApi.getAttributeModifiers(context, id, stack);
            boolean slotUpgrade = tag.equals(upgradedSlot);
            if (modifiers.isEmpty() && !slotUpgrade) continue;

            List<TooltipData.Stat> stats = new ArrayList<>();
            List<ItemStatsReader.TooltipModifier> attributeModifiers = new ArrayList<>();
            List<IronsSpellbooksCompat.UpgradeBonus> pending = new ArrayList<>();
            if (slotUpgrade && ironsLoaded) {
                pending.addAll(IronsSpellbooksCompat.collectUpgradeBonuses(stack));
            }
            for (Map.Entry<Holder<Attribute>, AttributeModifier> entry : modifiers.entries()) {
                AttributeModifier modifier = entry.getValue();
                if (modifier.amount() == 0) continue;
                Attribute attribute = entry.getKey().value();
                if (attribute instanceof SlotAttribute slotAttribute) {
                    Component label = Component.translatable("curios.identifier." + slotAttribute.getIdentifier())
                            .append(" Slots");
                    stats.add(new TooltipData.Stat(label, modifier.amount(), false, null));
                    continue;
                }
                int match = -1;
                for (int i = 0; i < pending.size(); i++) {
                    IronsSpellbooksCompat.UpgradeBonus bonus = pending.get(i);
                    if (entry.getKey().equals(bonus.attribute())
                            && modifier.operation() == bonus.operation()) {
                        match = i;
                        break;
                    }
                }
                if (match >= 0) {
                    IronsSpellbooksCompat.UpgradeBonus bonus = pending.remove(match);
                    double baseAmount = modifier.amount() - bonus.amount();
                    if (Math.abs(baseAmount) > 1e-9) {
                        attributeModifiers.add(new ItemStatsReader.TooltipModifier(
                                entry.getKey(), baseAmount, modifier.operation(),
                                ItemStatsReader.ModifierSource.BASE));
                    }
                    attributeModifiers.add(new ItemStatsReader.TooltipModifier(
                            entry.getKey(), bonus.amount(), modifier.operation(),
                            ItemStatsReader.ModifierSource.UPGRADE));
                } else {
                    attributeModifiers.add(new ItemStatsReader.TooltipModifier(
                            entry.getKey(), modifier.amount(), modifier.operation(),
                            ItemStatsReader.ModifierSource.BASE));
                }
            }
            for (IronsSpellbooksCompat.UpgradeBonus bonus : pending) {
                attributeModifiers.add(new ItemStatsReader.TooltipModifier(
                        bonus.attribute(), bonus.amount(), bonus.operation(),
                        ItemStatsReader.ModifierSource.UPGRADE));
            }
            stats.addAll(ItemStatsReader.statsFromModifiers(attributeModifiers));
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
