package com.lynhansmp.rpg.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Gives every Iron's Spellbooks spell scroll the same generic item name. */
@Mixin(targets = "io.redspace.ironsspellbooks.item.Scroll", remap = false)
public abstract class ScrollNameMixin {
    @Inject(method = "getName", at = @At("HEAD"), cancellable = true, remap = false)
    private void lynhansmp$renameScroll(ItemStack stack, CallbackInfoReturnable<Component> cir) {
        cir.setReturnValue(Component.translatable("item.lynhansmp_rpg.magic_scroll"));
    }
}
