package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.tooltip.TooltipData;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

/** Client-side body payload: stats plus spells/skills/passives, rendered with our layout. */
public record LynhanTooltipBody(
        TooltipData data,
        List<Component> autoStats,
        List<SpellEntry> spells,
        int selectedSpell) implements TooltipComponent {
    public boolean isEmpty() {
        return autoStats.isEmpty()
                && data.stats().isEmpty()
                && spells.isEmpty()
                && data.skills().isEmpty()
                && data.passives().isEmpty();
    }
}
