package com.lynhansmp.rpg.compat;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.world.entity.player.Player;
import org.holy.unraveling_spells.capability.SpellLearningHelper;
import org.holy.unraveling_spells.config.Configuration;

/** Reads whether a spell counts as learned using Unraveling Spells' rules. Caller guards ModList. */
public final class UnravelingSpellsCompat {
    private UnravelingSpellsCompat() {}

    public static boolean isLearned(AbstractSpell spell, int level, Player player) {
        if (!SpellLearningHelper.usesCustomLearning(spell)) {
            return !spell.requiresLearning() || spell.isLearned(player);
        }
        if (Configuration.isStudyingByLevels()) {
            return SpellLearningHelper.isLearnedAtLevel(spell, level, player);
        }
        return SpellLearningHelper.isLearned(spell, player);
    }
}
