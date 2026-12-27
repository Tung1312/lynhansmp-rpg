package com.lynhansmp.rpg.mixin;

import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides SG Economy's built-in inventory balance display; our purse button replaces it. */
@Mixin(targets = "net.sirgrantd.sg_economy.internal.gui.CurrencyDisplay", remap = false)
public abstract class SGEconomyCurrencyDisplayMixin {
    @Inject(method = "eventHandler", at = @At("HEAD"), cancellable = true, remap = false)
    private static void lynhansmp$hideCurrencyDisplay(ContainerScreenEvent.Render.Foreground event, CallbackInfo ci) {
        ci.cancel();
    }
}
