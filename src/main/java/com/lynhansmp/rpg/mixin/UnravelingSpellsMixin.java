package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.compat.ImbuedSpellContext;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Injects into Unraveling Spells' learning gate so imbued-item casts are treated as learned. */
@Mixin(targets = "org.holy.unraveling_spells.capability.SpellLearningHelper", remap = false)
public abstract class UnravelingSpellsMixin {
    @Inject(method = "usesCustomLearning", at = @At("HEAD"), cancellable = true, remap = false)
    private static void lynhansmp$bypassCustomLearning(AbstractSpell spell, CallbackInfoReturnable<Boolean> cir) {
        if (ImbuedSpellContext.isActive()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isLearned", at = @At("HEAD"), cancellable = true, remap = false)
    private static void lynhansmp$bypassIsLearned(AbstractSpell spell, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (ImbuedSpellContext.isActive()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isLearnedAtLevel", at = @At("HEAD"), cancellable = true, remap = false)
    private static void lynhansmp$bypassIsLearnedAtLevel(AbstractSpell spell, int level, Player player,
                                                         CallbackInfoReturnable<Boolean> cir) {
        if (ImbuedSpellContext.isActive()) {
            cir.setReturnValue(true);
        }
    }

    /** Removes Unraveling Spells' name scrambling/obfuscation for all spells and scrolls. */
    @Inject(method = "shouldObfuscate", at = @At("HEAD"), cancellable = true, remap = false)
    private static void lynhansmp$disableNameScrambling(AbstractSpell spell, Player player,
                                                         CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
