package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.client.ObscureTooltipCenter;
import com.lynhansmp.rpg.client.TagBadgeRenderer;
import com.lynhansmp.rpg.client.TooltipDebug;
import com.lynhansmp.rpg.tooltip.TooltipData;
import com.lynhansmp.rpg.tooltip.TooltipManager;
import dev.obscuria.tooltips.client.TooltipState;
import dev.obscuria.tooltips.client.component.BlankComponent;
import dev.obscuria.tooltips.client.component.HeaderComponent;
import dev.obscuria.tooltips.config.ClientConfig;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "dev.obscuria.tooltips.client.component.HeaderComponent", remap = false)
public abstract class HeaderComponentMixin {
    @Shadow @Final private TooltipState state;
    @Shadow @Final private ClientTooltipComponent title;
    @Shadow @Final private ClientTooltipComponent label;
    @Shadow public abstract boolean drawDelimiter();

    @Inject(method = "getWidth", at = @At("RETURN"), cancellable = true, remap = false)
    private void lynhansmp$minWidth(Font font, CallbackInfoReturnable<Integer> cir) {
        if (TooltipDebug.showVanilla()) return;
        TooltipData data = TooltipManager.find(state.stack);
        if (data == null) return;
        int width = data.width();
        if (TagBadgeRenderer.hasTags(data, state.stack)) {
            width = Math.max(width, TagBadgeRenderer.totalWidth(data, state.stack) + 8);
        }
        if (width > 0) cir.setReturnValue(Math.max(cir.getReturnValue(), width));
    }

    @Inject(method = "getHeight", at = @At("RETURN"), cancellable = true, remap = false)
    private void lynhansmp$addTagHeight(CallbackInfoReturnable<Integer> cir) {
        if (TooltipDebug.showVanilla()) return;
        TooltipData data = TooltipManager.find(state.stack);
        if (data != null && TagBadgeRenderer.hasTags(data, state.stack)) {
            cir.setReturnValue(cir.getReturnValue() + 12);
        }
    }

    @Inject(method = "renderText", at = @At("HEAD"), cancellable = true, remap = false)
    private void lynhansmp$renderCenteredText(
            Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffer, CallbackInfo ci) {
        if (TooltipDebug.showVanilla()) return;
        TooltipData data = TooltipManager.find(state.stack);
        if (data == null) return;
        int width = ObscureTooltipCenter.contentWidth();
        if (width <= 0) return;
        boolean showLabel = ClientConfig.LABELS_ENABLED.get()
                && !(label instanceof BlankComponent)
                && !TagBadgeRenderer.hasTags(data, state.stack);
        int titleX = x + Math.max(0, (width - title.getWidth(font)) / 2);
        int titleY = showLabel ? y + 1 : y + 6;
        title.renderText(font, titleX, titleY, matrix, buffer);
        if (showLabel) {
            int labelX = x + Math.max(0, (width - label.getWidth(font)) / 2);
            label.renderText(font, labelX, titleY + title.getHeight(), matrix, buffer);
        }
        ci.cancel();
    }

    @Inject(method = "renderImage", at = @At("HEAD"), remap = false)
    private void lynhansmp$renderTags(Font font, int x, int y, GuiGraphics graphics, CallbackInfo ci) {
        if (TooltipDebug.showVanilla()) return;
        TooltipData data = TooltipManager.find(state.stack);
        if (data == null || !TagBadgeRenderer.hasTags(data, state.stack)) return;
        int width = ObscureTooltipCenter.contentWidth();
        if (width <= 0) return;
        int tagY = y + (drawDelimiter() ? 26 : 24);
        TagBadgeRenderer.render(data, state.stack, graphics, x, tagY, width);
    }

    @Redirect(
            method = "renderImage",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/obscuria/tooltips/client/component/HeaderComponent;getWidth(Lnet/minecraft/client/gui/Font;)I"),
            remap = false)
    private int lynhansmp$useContentWidthForDelimiter(HeaderComponent self, Font font) {
        if (TooltipDebug.showVanilla() || ObscureTooltipCenter.contentWidth() <= 0) return self.getWidth(font);
        if (TooltipManager.find(state.stack) == null) return self.getWidth(font);
        return ObscureTooltipCenter.contentWidth();
    }
}
