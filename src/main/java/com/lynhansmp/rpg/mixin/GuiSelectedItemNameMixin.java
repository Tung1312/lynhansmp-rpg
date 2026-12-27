package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.client.TooltipDebug;
import com.lynhansmp.rpg.client.TooltipRarity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Colors the held-item name shown above the hotbar with the item's RPG rarity color. */
@Mixin(Gui.class)
public abstract class GuiSelectedItemNameMixin {
    @Redirect(method = "renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;I)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;getHighlightTip(Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/Component;"))
    private Component lynhansmp$rarityHighlightTip(ItemStack stack, Component displayName) {
        Component styled = displayName;
        if (!TooltipDebug.showVanilla()) {
            ChatFormatting color = TooltipRarity.nameColor(TooltipRarity.effectiveRarity(stack));
            if (color != null) {
                styled = displayName.copy().withStyle(color);
            }
        }
        return stack.getHighlightTip(styled);
    }
}
