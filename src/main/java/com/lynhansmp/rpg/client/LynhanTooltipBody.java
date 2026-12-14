package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.tooltip.TooltipData;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

/** Client-side body payload: stats plus spells/skills/passives, rendered with our layout. */
public record LynhanTooltipBody(
        TooltipData data,
        List<TooltipData.Stat> stats,
        List<Component> autoStats,
        List<SpellEntry> spells,
        int selectedSpell,
        List<Component> abilityLines) implements TooltipComponent {
    public boolean isEmpty() {
        return stats.isEmpty()
                && autoStats.isEmpty()
                && spells.isEmpty()
                && abilityLines.isEmpty()
                && data.skills().isEmpty()
                && data.passives().isEmpty()
                && data.passive().isEmpty();
    }
}
