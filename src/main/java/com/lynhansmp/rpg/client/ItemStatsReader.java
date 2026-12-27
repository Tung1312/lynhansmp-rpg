package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.compat.IronsArtificeCompat;
import com.lynhansmp.rpg.compat.IronsSpellbooksCompat;
import com.lynhansmp.rpg.tooltip.TooltipData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.neoforged.fml.ModList;

/** Reads stat lines from the item's attribute modifiers and enchantments. */
public final class ItemStatsReader {
    private static final double EPSILON = 1.0E-9;

    private ItemStatsReader() {}

    public enum ModifierSource { BASE, ENCHANT, UPGRADE }

    public record TooltipModifier(Holder<Attribute> attribute, double amount,
                                  AttributeModifier.Operation operation, ModifierSource source) {
        public boolean upgraded() {
            return source == ModifierSource.UPGRADE;
        }
    }

    public static List<TooltipData.Stat> read(ItemStack stack) {
        List<TooltipModifier> modifiers = new ArrayList<>();
        List<IronsSpellbooksCompat.UpgradeBonus> pending = new ArrayList<>();
        if (ModList.get().isLoaded("irons_spellbooks") && IronsSpellbooksCompat.isEquipmentUpgrade(stack)) {
            pending.addAll(IronsSpellbooksCompat.collectUpgradeBonuses(stack));
        }
        for (ItemAttributeModifiers.Entry entry : stack.getAttributeModifiers().modifiers()) {
            double amount = entry.modifier().amount();
            AttributeModifier.Operation operation = entry.modifier().operation();
            int match = -1;
            for (int i = 0; i < pending.size(); i++) {
                IronsSpellbooksCompat.UpgradeBonus bonus = pending.get(i);
                if (entry.attribute().equals(bonus.attribute()) && operation == bonus.operation()) {
                    match = i;
                    break;
                }
            }
            if (match >= 0) {
                IronsSpellbooksCompat.UpgradeBonus bonus = pending.remove(match);
                double baseAmount = amount - bonus.amount();
                if (Math.abs(baseAmount) > EPSILON) {
                    modifiers.add(new TooltipModifier(entry.attribute(), baseAmount, operation, ModifierSource.BASE));
                }
                modifiers.add(new TooltipModifier(entry.attribute(), bonus.amount(), operation, ModifierSource.UPGRADE));
            } else {
                modifiers.add(new TooltipModifier(entry.attribute(), amount, operation, ModifierSource.BASE));
            }
        }
        for (IronsSpellbooksCompat.UpgradeBonus bonus : pending) {
            modifiers.add(new TooltipModifier(bonus.attribute(), bonus.amount(), bonus.operation(), ModifierSource.UPGRADE));
        }

        boolean hasAttackDamage = modifiers.stream().anyMatch(m -> m.attribute().is(Attributes.ATTACK_DAMAGE));
        float[] damageBonus = {0.0F};
        RandomSource random = RandomSource.create(0L);
        EnchantmentHelper.runIterationOnItem(stack, (holder, level) -> {
            for (EnchantmentAttributeEffect effect : holder.value().getEffects(EnchantmentEffectComponents.ATTRIBUTES)) {
                double amount = effect.amount().calculate(level);
                if (Math.abs(amount) > EPSILON) {
                    modifiers.add(new TooltipModifier(effect.attribute(), amount, effect.operation(), ModifierSource.ENCHANT));
                }
            }
            for (ConditionalEffect<EnchantmentValueEffect> effect
                    : holder.value().getEffects(EnchantmentEffectComponents.DAMAGE)) {
                if (effect.requirements().isEmpty()) {
                    damageBonus[0] = effect.effect().process(level, random, damageBonus[0]);
                }
            }
        });
        if (hasAttackDamage && Math.abs(damageBonus[0]) > EPSILON) {
            modifiers.add(new TooltipModifier(Attributes.ATTACK_DAMAGE, damageBonus[0],
                    AttributeModifier.Operation.ADD_VALUE, ModifierSource.ENCHANT));
        }
        List<TooltipData.Stat> stats = new ArrayList<>(statsFromModifiers(modifiers));
        if (ModList.get().isLoaded("irons_artifice")) {
            stats.addAll(IronsArtificeCompat.collectGunStats(stack, Minecraft.getInstance().player));
        }
        return List.copyOf(stats);
    }

    public static List<TooltipModifier> applyItemUpgrades(ItemStack stack, List<TooltipModifier> base) {
        if (!ModList.get().isLoaded("irons_spellbooks")) return base;
        List<TooltipModifier> result = new ArrayList<>(base);
        for (IronsSpellbooksCompat.UpgradeBonus bonus : IronsSpellbooksCompat.collectUpgradeBonuses(stack)) {
            result.add(new TooltipModifier(bonus.attribute(), bonus.amount(), bonus.operation(), ModifierSource.UPGRADE));
        }
        return result;
    }

    public static List<TooltipData.Stat> statsFromModifiers(List<TooltipModifier> modifiers) {
        if (modifiers.isEmpty()) return List.of();
        boolean[] handled = new boolean[modifiers.size()];
        List<TooltipData.Stat> stats = new ArrayList<>();
        for (int i = 0; i < modifiers.size(); i++) {
            TooltipModifier entry = modifiers.get(i);
            if (handled[i] || Math.abs(entry.amount()) <= EPSILON) continue;
            Holder<Attribute> attribute = entry.attribute();
            if (isFlat(attribute)) {
                for (int j = 0; j < modifiers.size(); j++) {
                    if (modifiers.get(j).attribute().is(attribute)) handled[j] = true;
                }
                double baseValue = aggregateFlat(attribute, modifiers, true, false, false);
                double withEnchant = aggregateFlat(attribute, modifiers, true, true, false);
                double total = aggregateFlat(attribute, modifiers, true, true, true);
                TooltipData.Breakdown breakdown = new TooltipData.Breakdown(
                        baseValue, withEnchant - baseValue, total - withEnchant);
                stats.add(new TooltipData.Stat(attributeLabel(attribute).label(), total, false, null, true, breakdown));
            } else {
                AttributeModifier.Operation operation = entry.operation();
                double base = 0.0;
                double enchant = 0.0;
                double upgrade = 0.0;
                for (int j = 0; j < modifiers.size(); j++) {
                    TooltipModifier other = modifiers.get(j);
                    if (handled[j] || !other.attribute().equals(attribute) || other.operation() != operation) continue;
                    handled[j] = true;
                    switch (other.source()) {
                        case BASE -> base += other.amount();
                        case ENCHANT -> enchant += other.amount();
                        case UPGRADE -> upgrade += other.amount();
                    }
                }
                double totalAmount = base + enchant + upgrade;
                AttributeLabel attrLabel = attributeLabel(attribute);
                boolean scalingPercent = operation != AttributeModifier.Operation.ADD_VALUE;
                boolean percent = attrLabel.percent() || scalingPercent;
                double scale = scalingPercent ? 100.0 : 1.0;
                TooltipData.Breakdown breakdown = new TooltipData.Breakdown(
                        base * scale, enchant * scale, upgrade * scale);
                stats.add(new TooltipData.Stat(attrLabel.label(), totalAmount * scale, percent, null, false, breakdown));
            }
        }
        return List.copyOf(stats);
    }

    private static double aggregateFlat(Holder<Attribute> attribute, List<TooltipModifier> modifiers,
                                        boolean includeBase, boolean includeEnchant, boolean includeUpgrade) {
        double base = flatBase(attribute);
        double total = base;
        for (TooltipModifier modifier : modifiers) {
            if (!modifier.attribute().is(attribute)) continue;
            boolean included = switch (modifier.source()) {
                case BASE -> includeBase;
                case ENCHANT -> includeEnchant;
                case UPGRADE -> includeUpgrade;
            };
            if (!included) continue;
            double amount = modifier.amount();
            total += switch (modifier.operation()) {
                case ADD_VALUE -> amount;
                case ADD_MULTIPLIED_BASE -> amount * base;
                case ADD_MULTIPLIED_TOTAL -> amount * total;
            };
        }
        return total;
    }

    public static TooltipData.Stat stat(Holder<Attribute> attribute, AttributeModifier modifier) {
        List<TooltipData.Stat> stats = statsFromModifiers(List.of(
                new TooltipModifier(attribute, modifier.amount(), modifier.operation(), ModifierSource.BASE)));
        if (!stats.isEmpty()) return stats.get(0);
        AttributeLabel attrLabel = attributeLabel(attribute);
        return new TooltipData.Stat(attrLabel.label(), 0.0, attrLabel.percent(), null);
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
