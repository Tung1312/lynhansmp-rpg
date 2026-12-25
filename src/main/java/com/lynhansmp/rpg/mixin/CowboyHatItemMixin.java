package com.lynhansmp.rpg.mixin;

import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Disables Cowboy Hat's built-in insta-reload; Marksman owns that passive now. */
@Mixin(targets = "io.redspace.irons_artifice.item.CowboyHatItem", remap = false)
public abstract class CowboyHatItemMixin {
    @Inject(method = "onBulletKill", at = @At("HEAD"), cancellable = true, remap = false)
    private static void lynhansmp$disableOldInstaReload(LivingDeathEvent event, CallbackInfo ci) {
        ci.cancel();
    }
}
