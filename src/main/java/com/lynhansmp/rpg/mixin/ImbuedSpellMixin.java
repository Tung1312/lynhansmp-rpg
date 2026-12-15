package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.compat.ImbuedSpellContext;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets spells cast from imbued items (CastSource.SWORD) ignore the unlearned-spell requirement. */
@Mixin(value = AbstractSpell.class, priority = 2000, remap = false)
public abstract class ImbuedSpellMixin {
    @Inject(method = "attemptInitiateCast", at = @At("HEAD"), remap = false)
    private void lynhansmp$markImbuedCast(ItemStack stack, int spellLevel, Level level, Player player,
                                          CastSource castSource, boolean triggerCooldown, String castingSlot,
                                          CallbackInfoReturnable<Boolean> cir) {
        ImbuedSpellContext.begin(castSource == CastSource.SWORD);
    }

    @Inject(method = "attemptInitiateCast", at = @At("RETURN"), remap = false)
    private void lynhansmp$clearImbuedCast(CallbackInfoReturnable<Boolean> cir) {
        ImbuedSpellContext.end();
    }

    @Inject(method = "isLearned", at = @At("HEAD"), cancellable = true, remap = false)
    private void lynhansmp$imbuedSpellIsLearned(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (ImbuedSpellContext.isActive()) {
            cir.setReturnValue(true);
        }
    }
}
