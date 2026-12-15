package com.lynhansmp.rpg.compat;

import com.lynhansmp.rpg.client.ItemStatsReader;
import com.lynhansmp.rpg.client.SpellEntry;
import com.lynhansmp.rpg.tooltip.TooltipData;
import com.google.common.collect.Multimap;
import io.redspace.ironsspellbooks.api.item.curios.AffinityData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.api.spells.SpellSlot;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.item.UniqueSpellBook;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.util.TooltipsUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Reads spells from any Iron's Spellbooks spellbook (including addons). Caller guards with ModList. */
public final class IronsSpellbooksCompat {
    private IronsSpellbooksCompat() {}

    public static List<SpellEntry> collectSpells(ItemStack stack, LocalPlayer player) {
        if (player == null) return List.of();

        List<SpellData> dataList = new ArrayList<>();
        if (ISpellContainer.isSpellContainer(stack)) {
            ISpellContainer container = ISpellContainer.get(stack);
            if (container != null) {
                for (SpellSlot slot : container.getActiveSpells()) {
                    if (slot != null && isValid(slot.spellData())) dataList.add(slot.spellData());
                }
                if (dataList.isEmpty()) {
                    SpellSlot[] slots = container.getAllSpells();
                    if (slots != null) {
                        for (SpellSlot slot : slots) {
                            if (slot != null && isValid(slot.spellData())) dataList.add(slot.spellData());
                        }
                    }
                }
            }
        }
        if (dataList.isEmpty() && stack.getItem() instanceof UniqueSpellBook unique) {
            for (SpellData data : unique.getSpells()) {
                if (isValid(data)) dataList.add(data);
            }
        }
        List<SpellEntry> entries = new ArrayList<>();
        for (SpellData data : dataList) {
            AbstractSpell spell = data.getSpell();
            Component title = TooltipsUtils.getTitleComponent(data, player).copy();
            boolean obfuscated = spell.obfuscateStats(player);
            Component description = obfuscated
                    ? null
                    : Component.translatable(spell.getComponentId() + ".guide").withStyle(ChatFormatting.GRAY);
            List<SpellEntry.Stat> stats = new ArrayList<>();
            if (!obfuscated) {
                int level = spell.getLevelFor(data.getLevel(), player);
                for (Component line : spell.getUniqueInfo(level, player)) {
                    addSpellStat(stats, line.getString().trim(), null);
                }
                CastType castType = spell.getCastType();
                if (castType != CastType.INSTANT) {
                    String time = Utils.timeFromTicks(spell.getEffectiveCastTime(level, player), 2);
                    addSpellStat(stats, TooltipsUtils.getCastTimeComponent(castType, time).getString().trim(),
                            ChatFormatting.BLUE);
                }
                int manaCost = spell.getManaCost(level);
                if (manaCost > 0) {
                    addSpellStat(stats, TooltipsUtils.getManaCostComponent(castType, manaCost).getString().trim(),
                            ChatFormatting.BLUE);
                }
                if (spell.getSpellCooldown() > 0) {
                    String cooldown = Utils.timeFromTicks(effectiveCooldownTicks(spell, player), 2);
                    addSpellStat(stats, Component.translatable("ui.irons_spellbooks.cooldown", cooldown)
                            .getString().trim(), ChatFormatting.BLUE);
                }
            }
            entries.add(new SpellEntry(spell.getSpellIconResource(), title, description, List.copyOf(stats)));
        }
        return List.copyOf(entries);
    }

    private static int effectiveCooldownTicks(AbstractSpell spell, LocalPlayer player) {
        double reduction = player.getAttributeValue(AttributeRegistry.COOLDOWN_REDUCTION);
        if (reduction <= 0.0) reduction = 1.0;
        return (int) (spell.getSpellCooldown() * (2.0 - Utils.softCapFormula(reduction)));
    }

    private static void addSpellStat(List<SpellEntry.Stat> stats, String text, ChatFormatting valueColor) {
        if (text.isEmpty()) return;
        stats.add(splitSpellStat(text, valueColor));
    }

    private static SpellEntry.Stat splitSpellStat(String text, ChatFormatting valueColor) {
        int separator = text.indexOf(' ');
        if (separator > 0) {
            String value = text.substring(0, separator);
            String label = text.substring(separator + 1).trim();
            if (!label.isEmpty() && value.matches("^[+-]?\\d.*")) {
                Component labelComponent = Component.literal(label).withStyle(ChatFormatting.GRAY);
                ChatFormatting color = valueColor != null
                        ? valueColor
                        : (value.startsWith("-") ? ChatFormatting.RED : ChatFormatting.GREEN);
                return new SpellEntry.Stat(labelComponent, Component.literal(value).withStyle(color));
            }
        }
        return new SpellEntry.Stat(Component.literal(text).withStyle(ChatFormatting.GRAY), null);
    }

    public static List<TooltipData.Stat> collectStats(ItemStack stack, LocalPlayer player) {
        List<TooltipData.Stat> stats = new ArrayList<>();
        int slots = -1;
        if (ISpellContainer.isSpellContainer(stack)) {
            ISpellContainer container = ISpellContainer.get(stack);
            if (container != null) slots = container.getMaxSpellCount();
        }
        if (slots < 0 && stack.getItem() instanceof SpellBook book) {
            slots = book.getMaxSpellSlots();
        }
        if (slots > 0) {
            stats.add(new TooltipData.Stat(Component.literal("Spell Slots"), slots, false, null));
        }
        if (stack.getItem() instanceof ICurioItem curio) {
            SlotContext context = new SlotContext("spellbook", player, 0, false, true);
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("lynhansmp_rpg", "stats");
            Multimap<Holder<Attribute>, AttributeModifier> modifiers = curio.getAttributeModifiers(context, id, stack);
            for (Map.Entry<Holder<Attribute>, AttributeModifier> entry : modifiers.entries()) {
                if (entry.getValue().amount() != 0) {
                    stats.add(ItemStatsReader.stat(entry.getKey(), entry.getValue()));
                }
            }
        }
        return List.copyOf(stats);
    }

    public static List<Component> collectImbueLine(ItemStack stack) {
        if (!ISpellContainer.isSpellContainer(stack) || !Utils.canImbue(stack)) return List.of();
        ISpellContainer container = ISpellContainer.get(stack);
        if (container == null) return List.of();
        return List.of(Component.translatable(
                        "tooltip.irons_spellbooks.can_be_imbued_frame",
                        Component.translatable(
                                        "tooltip.irons_spellbooks.can_be_imbued_number",
                                        container.getActiveSpellCount(),
                                        container.getMaxSpellCount())
                                .withStyle(ChatFormatting.YELLOW))
                .withStyle(ChatFormatting.GOLD));
    }

    public static List<Component> collectAbilities(ItemStack stack) {
        AffinityData affinity = AffinityData.getAffinityData(stack);
        if (affinity == null || affinity == AffinityData.NONE || affinity.affinityData().isEmpty()) return List.of();
        List<? extends Component> lines = affinity.getDescriptionComponent();
        if (lines.isEmpty()) return List.of();
        if (lines.size() == 1) return List.of(lines.get(0).copy());
        Component combined = Component.empty();
        for (Component line : lines) {
            if (!combined.getString().isEmpty()) combined = combined.copy().append(" ");
            combined = combined.copy().append(line.copy());
        }
        return List.of(combined);
    }

    private static boolean isValid(SpellData data) {
        if (data == null || data == SpellData.EMPTY) return false;
        AbstractSpell spell = data.getSpell();
        return spell != null && spell != SpellRegistry.none();
    }
}
