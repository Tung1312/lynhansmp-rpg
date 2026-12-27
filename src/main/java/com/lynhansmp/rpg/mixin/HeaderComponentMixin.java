package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.client.ObscureTooltipCenter;
import com.lynhansmp.rpg.client.TagBadgeRenderer;
import com.lynhansmp.rpg.client.TooltipDebug;
import com.lynhansmp.rpg.tooltip.TooltipData;
import com.lynhansmp.rpg.tooltip.TooltipManager;
import dev.obscuria.tooltips.client.TooltipState;
import dev.obscuria.tooltips.client.component.HeaderComponent;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "dev.obscuria.tooltips.client.component.HeaderComponent", remap = false)
public abstract class HeaderComponentMixin {
    private static final int TEXT_X_OFFSET = 4;
    private static final int ICON_TEXT_X = 22 + TEXT_X_OFFSET;
    private static final int TAG_TOP_PADDING = 1;
    private static final int TAG_BOTTOM_PADDING = 2;

    @Shadow @Final private TooltipState state;
    @Shadow @Final private ClientTooltipComponent title;
    @Shadow @Mutable @Final private boolean drawDelimiter;

    @Inject(method = "getWidth", at = @At("RETURN"), cancellable = true, remap = false)
    private void lynhansmp$minWidth(Font font, CallbackInfoReturnable<Integer> cir) {
        if (TooltipDebug.showVanilla()) return;
        int width = cir.getReturnValue() + TEXT_X_OFFSET;
        TooltipData data = TooltipManager.find(state.stack);
        if (data != null && TagBadgeRenderer.hasTags(data, state.stack)) {
            width = Math.max(width, ICON_TEXT_X + TagBadgeRenderer.totalWidth(data, state.stack) + 4);
        }
        cir.setReturnValue(width);
    }

    @ModifyVariable(method = "renderText", at = @At("HEAD"), argsOnly = true, index = 2, remap = false)
    private int lynhansmp$shiftTextX(int x) {
        if (TooltipDebug.showVanilla()) return x;
        TooltipData data = TooltipManager.find(state.stack);
        if (data != null && TagBadgeRenderer.hasTags(data, state.stack)) return x;
        return x + TEXT_X_OFFSET;
    }

    @Inject(method = "renderText", at = @At("HEAD"), cancellable = true, remap = false)
    private void lynhansmp$renderTitle(Font font, int x, int y, Matrix4f matrix,
                                      MultiBufferSource.BufferSource buffer, CallbackInfo ci) {
        if (TooltipDebug.showVanilla()) return;
        TooltipData data = TooltipManager.find(state.stack);
        if (data == null || !TagBadgeRenderer.hasTags(data, state.stack)) return;
        title.renderText(font, x + ICON_TEXT_X, y + TAG_TOP_PADDING, matrix, buffer);
        ci.cancel();
    }

    @Inject(method = "getHeight", at = @At("RETURN"), cancellable = true, remap = false)
    private void lynhansmp$addTagHeight(CallbackInfoReturnable<Integer> cir) {
        if (TooltipDebug.showVanilla()) return;
        TooltipData data = TooltipManager.find(state.stack);
        if (data != null && TagBadgeRenderer.hasTags(data, state.stack)) {
            int needed = TAG_TOP_PADDING + title.getHeight() + TagBadgeRenderer.HEIGHT + TAG_BOTTOM_PADDING;
            cir.setReturnValue(Math.max(cir.getReturnValue(), needed));
        }
    }

    @Inject(method = "renderImage", at = @At("HEAD"), remap = false)
    private void lynhansmp$hideHeaderDelimiterForRarity(Font font, int x, int y,
                                                         GuiGraphics graphics, CallbackInfo ci) {
        if (TooltipDebug.showVanilla() || !this.drawDelimiter) return;
        TooltipData data = TooltipManager.find(state.stack);
        if (data != null && TagBadgeRenderer.hasTags(data, state.stack)) {
            this.drawDelimiter = false;
        }
    }

    @Inject(method = "renderImage", at = @At("HEAD"), remap = false)
    private void lynhansmp$renderRarity(Font font, int x, int y, GuiGraphics graphics, CallbackInfo ci) {
        if (TooltipDebug.showVanilla()) return;
        TooltipData data = TooltipManager.find(state.stack);
        if (data == null || !TagBadgeRenderer.hasTags(data, state.stack)) return;
        int rarityY = y + TAG_TOP_PADDING + title.getHeight();
        TagBadgeRenderer.renderLeft(data, state.stack, graphics, x + ICON_TEXT_X, rarityY);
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
