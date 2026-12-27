package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.client.TooltipFrameRenderer;
import dev.obscuria.tooltips.client.TooltipState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector2ic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces Obscure Tooltips frame rendering with a vanilla rarity texture frame. */
@Mixin(targets = "dev.obscuria.tooltips.client.TooltipState", remap = false)
public abstract class TooltipStateMixin {
    @Shadow @Final public ItemStack stack;

    @Inject(method = "renderFrame", at = @At("HEAD"), cancellable = true, remap = false)
    private void lynhansmp$renderRarityFrame(GuiGraphics graphics, Vector2ic position, int width, int height,
                                              CallbackInfo ci) {
        ci.cancel();
        TooltipFrameRenderer.render(graphics, stack, position.x(), position.y(), width, height);
    }
}
