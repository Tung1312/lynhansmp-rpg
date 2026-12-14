package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.client.ObscureTooltipCenter;
import com.lynhansmp.rpg.tooltip.TooltipManager;
import dev.obscuria.tooltips.client.TooltipState;
import dev.obscuria.tooltips.client.component.BlankComponent;
import dev.obscuria.tooltips.client.component.HeaderComponent;
import dev.obscuria.tooltips.config.ClientConfig;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "dev.obscuria.tooltips.client.component.HeaderComponent", remap = false)
public abstract class HeaderComponentMixin {
    @Shadow @Final private TooltipState state;
    @Shadow @Final private ClientTooltipComponent title;
    @Shadow @Final private ClientTooltipComponent label;

    @Inject(method = "renderText", at = @At("HEAD"), cancellable = true, remap = false)
    private void lynhansmp$renderCenteredText(
            Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffer, CallbackInfo ci) {
        int width = ObscureTooltipCenter.contentWidth();
        if (width <= 0 || TooltipManager.find(state.stack) == null) return;

        int titleX = x + Math.max(0, (width - title.getWidth(font)) / 2);
        if (ClientConfig.LABELS_ENABLED.get() && !(label instanceof BlankComponent)) {
            title.renderText(font, titleX, y + 1, matrix, buffer);
            int labelX = x + Math.max(0, (width - label.getWidth(font)) / 2);
            label.renderText(font, labelX, y + 1 + title.getHeight(), matrix, buffer);
        } else {
            title.renderText(font, titleX, y + 6, matrix, buffer);
        }
        ci.cancel();
    }

    @Redirect(
            method = "renderImage",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/obscuria/tooltips/client/component/HeaderComponent;getWidth(Lnet/minecraft/client/gui/Font;)I"),
            remap = false)
    private int lynhansmp$useContentWidthForDelimiter(HeaderComponent self, Font font) {
        int width = ObscureTooltipCenter.contentWidth();
        if (width <= 0 || TooltipManager.find(state.stack) == null) return self.getWidth(font);
        return width;
    }
}
