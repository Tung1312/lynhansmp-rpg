package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.tooltip.TooltipData;
import com.lynhansmp.rpg.tooltip.TooltipParser;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import org.jetbrains.annotations.Nullable;

/** Reads stat lines from the item's own attribute modifiers instead of declaring them in tooltip data. */
public final class ItemStatsReader {
    private ItemStatsReader() {}

    public static List<TooltipData.Stat> read(ItemStack stack) {
        ItemAttributeModifiers modifiers = stack.getAttributeModifiers();
        if (modifiers.modifiers().isEmpty()) return List.of();
        Map<Holder<Attribute>, Double> enchantBonuses = enchantFlatBonuses(stack);
        List<ItemAttributeModifiers.Entry> entries = modifiers.modifiers();
        boolean[] handled = new boolean[entries.size()];
        List<TooltipData.Stat> stats = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            ItemAttributeModifiers.Entry entry = entries.get(i);
            if (handled[i] || entry.modifier().amount() == 0) continue;
            Holder<Attribute> attribute = entry.attribute();
            double enchantBonus = enchantBonuses.getOrDefault(attribute, 0.0);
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
                stats.add(new TooltipData.Stat(Component.translatable(attribute.value().getDescriptionId()),
                        total, false, null, true, enchantBonus(enchantBonus)));
            } else {
                handled[i] = true;
                TooltipData.Stat stat = stat(entry.attribute(), entry.modifier());
                Component bonus = enchantBonus(enchantBonus);
                if (bonus != null) {
                    stat = new TooltipData.Stat(stat.label(), stat.value(), stat.percent(), stat.color(),
                            stat.flat(), bonus);
                }
                stats.add(stat);
            }
        }
        return List.copyOf(stats);
    }

    private static Map<Holder<Attribute>, Double> enchantFlatBonuses(ItemStack stack) {
        if (stack.getEnchantments().isEmpty()) return Map.of();
        Map<Holder<Attribute>, Double> bonuses = new HashMap<>();
        for (var entry : stack.getEnchantments().entrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            int level = entry.getIntValue();
            Enchantment enchantment = holder.value();
            List<ConditionalEffect<EnchantmentValueEffect>> damageEffects =
                    enchantment.getEffects(EnchantmentEffectComponents.DAMAGE);
            for (ConditionalEffect<EnchantmentValueEffect> conditional : damageEffects) {
                float value = conditional.effect().process(level, RandomSource.create(), 0.0F);
                if (value != 0.0F) {
                    bonuses.merge(Attributes.ATTACK_DAMAGE, (double) value, Double::sum);
                }
            }
            for (EnchantmentAttributeEffect effect : enchantment.getEffects(EnchantmentEffectComponents.ATTRIBUTES)) {
                if (effect.operation() != AttributeModifier.Operation.ADD_VALUE) continue;
                double amount = effect.amount().calculate(level);
                if (amount != 0.0) {
                    bonuses.merge(effect.attribute(), amount, Double::sum);
                }
            }
        }
        return bonuses;
    }

    @Nullable
    private static Component enchantBonus(double bonus) {
        if (bonus == 0.0) return null;
        String sign = bonus > 0.0 ? "+" : "";
        return Component.literal(" (" + sign + TooltipParser.format(bonus) + ")")
                .withStyle(ChatFormatting.BLUE);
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
            return new TooltipData.Stat(Component.translatable(attribute.value().getDescriptionId()),
                    total, false, null, true);
        }
        boolean percent = modifier.operation() != AttributeModifier.Operation.ADD_VALUE;
        double value = percent ? modifier.amount() * 100.0 : modifier.amount();
        return new TooltipData.Stat(Component.translatable(attribute.value().getDescriptionId()), value, percent, null);
    }

    private static boolean isFlat(Holder<Attribute> attribute) {
        return attribute.is(Attributes.ATTACK_DAMAGE) || attribute.is(Attributes.ATTACK_SPEED);
    }

    private static double flatBase(Holder<Attribute> attribute) {
        return attribute.is(Attributes.ATTACK_DAMAGE) ? 1.0 : attribute.value().getDefaultValue();
    }
}
