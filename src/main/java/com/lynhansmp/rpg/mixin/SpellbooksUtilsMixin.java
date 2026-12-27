package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.compat.IronsSpellbooksArmorCompat;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Prevents Iron's Spellbooks magic armor from being imbued with spells. */
@Mixin(targets = "io.redspace.ironsspellbooks.api.util.Utils", remap = false)
public abstract class SpellbooksUtilsMixin {
    @Inject(method = "canImbue", at = @At("HEAD"), cancellable = true, remap = false)
    private static void lynhansmp$blockMagicArmorImbue(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (IronsSpellbooksArmorCompat.isSpellArmor(stack)) {
            cir.setReturnValue(false);
        }
    }
}
