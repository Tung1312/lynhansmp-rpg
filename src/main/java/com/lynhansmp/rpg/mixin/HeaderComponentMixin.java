package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.client.ObscureTooltipCenter;
import com.lynhansmp.rpg.client.TagBadgeRenderer;
import com.lynhansmp.rpg.client.TooltipDebug;
import com.lynhansmp.rpg.client.TooltipSeparator;
import com.lynhansmp.rpg.tooltip.TooltipData;
import com.lynhansmp.rpg.tooltip.TooltipManager;
import dev.obscuria.tooltips.client.TooltipState;
import dev.obscuria.tooltips.client.component.HeaderComponent;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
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
    private static final int TAG_BOTTOM_PADDING = 4;

    @Shadow @Final private TooltipState state;
    @Shadow @Final private ClientTooltipComponent title;
    @Shadow @Final private ClientTooltipComponent label;
    @Shadow public abstract boolean drawDelimiter();

    @Inject(method = "getWidth", at = @At("RETURN"), cancellable = true, remap = false)
    private void lynhansmp$minWidth(Font font, CallbackInfoReturnable<Integer> cir) {
        if (TooltipDebug.showVanilla()) return;
        int width = cir.getReturnValue() + TEXT_X_OFFSET;
        TooltipData data = TooltipManager.find(state.stack);
        if (data != null) {
            if (TagBadgeRenderer.hasTags(data, state.stack)) {
                width = Math.max(width, TagBadgeRenderer.totalWidth(data, state.stack) + 8);
            }
        }
        cir.setReturnValue(width);
    }

    @ModifyVariable(method = "renderText", at = @At("HEAD"), argsOnly = true, index = 2, remap = false)
    private int lynhansmp$shiftTextX(int x) {
        if (TooltipDebug.showVanilla()) return x;
        return x + TEXT_X_OFFSET;
    }

    @Inject(method = "getHeight", at = @At("RETURN"), cancellable = true, remap = false)
    private void lynhansmp$addTagHeight(CallbackInfoReturnable<Integer> cir) {
        if (TooltipDebug.showVanilla()) return;
        TooltipData data = TooltipManager.find(state.stack);
        if (data != null && TagBadgeRenderer.hasTags(data, state.stack)) {
            int tagBottom = 26 + TagBadgeRenderer.HEIGHT + TAG_BOTTOM_PADDING;
            cir.setReturnValue(Math.max(cir.getReturnValue(), tagBottom));
        }
    }

    @Inject(method = "renderImage", at = @At("HEAD"), remap = false)
    private void lynhansmp$renderTags(Font font, int x, int y, GuiGraphics graphics, CallbackInfo ci) {
        if (TooltipDebug.showVanilla()) return;
        TooltipData data = TooltipManager.find(state.stack);
        if (data == null || !TagBadgeRenderer.hasTags(data, state.stack)) return;
        int width = ObscureTooltipCenter.contentWidth();
        if (width <= 0) return;
        if (!drawDelimiter()) {
            TooltipSeparator.draw(graphics, x, y + 22, width);
        }
        int tagY = y + 26;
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
