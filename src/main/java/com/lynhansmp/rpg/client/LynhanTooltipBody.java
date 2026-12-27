package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.tooltip.TooltipData;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jetbrains.annotations.Nullable;

/** Client-side body payload: stats, lore, passive lines, spells and enchantment line. */
public record LynhanTooltipBody(
        TooltipData data,
        List<TooltipData.Stat> stats,
        List<Component> autoStats,
        List<Component> slotLines,
        boolean spellbook,
        List<SpellEntry> spells,
        int selectedSpell,
        List<Component> abilityLines,
        List<Component> orbTooltipLines,
        List<Component> imbueLines,
        List<Component> modifierLines,
        List<Component> setBonusLines,
        TextColor accent,
        @Nullable Component enchantmentLine) implements TooltipComponent {
    public boolean isEmpty() {
        return stats.isEmpty()
                && autoStats.isEmpty()
                && slotLines.isEmpty()
                && spells.isEmpty()
                && abilityLines.isEmpty()
                && orbTooltipLines.isEmpty()
                && imbueLines.isEmpty()
                && modifierLines.isEmpty()
                && setBonusLines.isEmpty()
                && enchantmentLine == null
                && data.lore().isEmpty()
                && data.passive().isEmpty();
    }
}
