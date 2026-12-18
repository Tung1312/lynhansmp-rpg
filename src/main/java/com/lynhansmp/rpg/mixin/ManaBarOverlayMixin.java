package com.lynhansmp.rpg.mixin;

import io.redspace.ironsspellbooks.gui.overlays.ManaBarOverlay;
import net.minecraft.client.gui.Gui;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps Iron's mana bar always visible and lowers it 8px to match our health bar. */
@Mixin(value = ManaBarOverlay.class, remap = false)
public abstract class ManaBarOverlayMixin {
    @Inject(method = "shouldShowManaBar", at = @At("HEAD"), cancellable = true, remap = false)
    private static void lynhansmp$alwaysShowManaBar(Player player, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(!player.isSpectator());
    }

    @Inject(method = "getBarY", at = @At("RETURN"), cancellable = true, remap = false)
    private static void lynhansmp$lowerManaBar(ManaBarOverlay.Anchor anchor, int screenHeight, Gui gui,
                                               CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(cir.getReturnValue() + 6);
    }
}
