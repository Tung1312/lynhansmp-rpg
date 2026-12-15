package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.compat.ObscureTooltipsCompat;
import dev.obscuria.tooltips.client.tooltip.TooltipStyle;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Injects our data-driven styles into Obscure Tooltips' aggregated style per rendered item. */
@Mixin(targets = "dev.obscuria.tooltips.client.tooltip.TooltipDefinition", remap = false)
public abstract class TooltipDefinitionMixin {
    @Inject(method = "aggregateStyleFor", at = @At("RETURN"), cancellable = true, remap = false)
    private static void lynhansmp$applyStyle(ItemStack stack, CallbackInfoReturnable<TooltipStyle> cir) {
        TooltipStyle custom = ObscureTooltipsCompat.styleFor(stack);
        if (custom != null) {
            cir.setReturnValue(custom.merge(cir.getReturnValue()));
        }
    }
}
