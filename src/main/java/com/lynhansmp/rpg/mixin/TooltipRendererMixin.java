package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.client.ObscureTooltipCenter;
import dev.obscuria.tooltips.client.TooltipHelper;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "dev.obscuria.tooltips.client.TooltipRenderer", remap = false)
public abstract class TooltipRendererMixin {
    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/obscuria/tooltips/client/TooltipHelper;widthOf(Ljava/util/List;Lnet/minecraft/client/gui/Font;)I"),
            remap = false)
    private static int lynhansmp$captureContentWidth(List<ClientTooltipComponent> components, Font font) {
        int width = TooltipHelper.widthOf(components, font);
        ObscureTooltipCenter.setContentWidth(width);
        return width;
    }
}
