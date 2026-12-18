package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.tooltip.TooltipData;
import com.lynhansmp.rpg.tooltip.TooltipManager;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Replaces vanilla tooltip lines for items with our custom tooltip data. */
@EventBusSubscriber(modid = LynhanSmpRpg.MOD_ID, value = Dist.CLIENT)
public final class TooltipOverrideHandler {
    private TooltipOverrideHandler() {}

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        TooltipData data = TooltipManager.find(stack);
        if (data == null || TooltipDebug.showVanilla()) return;

        List<Component> lines = event.getToolTip();
        if (lines.isEmpty()) return;

        ChatFormatting nameColor = TooltipRarity.nameColor(TooltipRarity.effectiveRarity(stack));
        if (nameColor != null) {
            lines.set(0, lines.get(0).copy().withStyle(nameColor));
        }

        if (data.replaceVanilla()) {
            lines.subList(1, lines.size()).clear();
        }
    }
}
