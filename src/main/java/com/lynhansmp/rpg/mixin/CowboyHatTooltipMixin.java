package com.lynhansmp.rpg.mixin;

import net.neoforged.neoforge.client.event.AddAttributeTooltipsEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes Cowboy Hat's old insta-reload ability tooltip line. */
@Mixin(targets = "io.redspace.irons_artifice.item.CowboyHatItem", remap = false)
public abstract class CowboyHatTooltipMixin {
    @Inject(method = "attributeTooltip", at = @At("HEAD"), cancellable = true, remap = false)
    private static void lynhansmp$disableOldAbilityTooltip(AddAttributeTooltipsEvent event, CallbackInfo ci) {
        ci.cancel();
    }
}
