package com.lynhansmp.rpg.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Suppresses Iron's Spellbooks' "+N" upgrade count suffix on item names. */
@Mixin(Item.class)
public abstract class ItemNameMixin {
    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$hideUpgradeSuffix(ItemStack stack, CallbackInfoReturnable<Component> cir) {
        Item item = (Item) (Object) this;
        cir.setReturnValue(Component.translatable(item.getDescriptionId(stack)));
    }
}
