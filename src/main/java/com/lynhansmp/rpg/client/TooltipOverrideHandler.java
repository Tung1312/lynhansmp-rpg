package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.compat.ObscureTooltipsCompat;
import com.lynhansmp.rpg.tooltip.TooltipData;
import com.lynhansmp.rpg.tooltip.TooltipManager;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Replaces or appends our data-driven lines. Obscure Tooltips renders the final component list and effects. */
@EventBusSubscriber(modid = LynhanSmpRpg.MOD_ID, value = Dist.CLIENT)
public final class TooltipOverrideHandler {
    private TooltipOverrideHandler() {}

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        TooltipData data = TooltipManager.find(stack);
        if (data == null) return;

        List<Component> lines = event.getToolTip();
        if (lines.isEmpty()) return;

        if (data.style() != null && ModList.get().isLoaded("obscure_tooltips")) {
            ObscureTooltipsCompat.applyStyle(data);
        }

        List<Component> extra = data.build(stack, event.getEntity(), event.getContext(), event.getFlags());
        if (data.options().replace()) {
            lines.subList(1, lines.size()).clear();
        }
        lines.addAll(extra);
    }
}
