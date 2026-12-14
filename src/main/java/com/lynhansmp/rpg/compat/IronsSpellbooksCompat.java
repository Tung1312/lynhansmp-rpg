package com.lynhansmp.rpg.compat;

import com.lynhansmp.rpg.client.SpellEntry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.api.spells.SpellSlot;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.item.UniqueSpellBook;
import io.redspace.ironsspellbooks.util.TooltipsUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

/** Reads active spells from an Iron's Spellbooks spellbook stack. Caller guards with ModList. */
public final class IronsSpellbooksCompat {
    private IronsSpellbooksCompat() {}

    public static List<SpellEntry> collectSpells(ItemStack stack, LocalPlayer player) {
        if (player == null || !(stack.getItem() instanceof SpellBook)) return List.of();

        List<SpellData> dataList = new ArrayList<>();
        if (ISpellContainer.isSpellContainer(stack)) {
            ISpellContainer container = ISpellContainer.get(stack);
            if (container != null) {
                List<SpellSlot> slots = container.getActiveSpells();
                if (slots != null) {
                    for (SpellSlot slot : slots) {
                        if (slot != null && isValid(slot.spellData())) dataList.add(slot.spellData());
                    }
                }
                if (dataList.isEmpty()) {
                    SpellSlot[] all = container.getAllSpells();
                    if (all != null) {
                        for (SpellSlot slot : all) {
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
            Component description = spell.obfuscateStats(player)
                    ? null
                    : Component.translatable(spell.getComponentId() + ".guide").withStyle(ChatFormatting.GRAY);
            List<Component> stats = new ArrayList<>();
            List<MutableComponent> tooltip = TooltipsUtils.formatActiveSpellTooltip(stack, data, CastSource.SPELLBOOK, player);
            for (int i = 2; i < tooltip.size(); i++) {
                Component line = tooltip.get(i);
                if (!line.getString().isBlank()) stats.add(line);
            }
            entries.add(new SpellEntry(spell.getSpellIconResource(), title, description, List.copyOf(stats)));
        }
        return List.copyOf(entries);
    }

    private static boolean isValid(SpellData data) {
        if (data == null || data == SpellData.EMPTY) return false;
        AbstractSpell spell = data.getSpell();
        return spell != null && spell != SpellRegistry.none();
    }
}
