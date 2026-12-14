package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.compat.IronsSpellbooksCompat;
import com.lynhansmp.rpg.tooltip.TooltipData;
import com.lynhansmp.rpg.tooltip.TooltipManager;
import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import net.neoforged.neoforge.common.util.AttributeUtil;

/** Injects the structured body component into the tooltip component list before rendering. */
@EventBusSubscriber(modid = LynhanSmpRpg.MOD_ID, value = Dist.CLIENT)
public final class TooltipGatherHandler {
    private TooltipGatherHandler() {}

    @SubscribeEvent
    public static void onGatherComponents(RenderTooltipEvent.GatherComponents event) {
        if (TooltipDebug.showVanilla()) {
            SpellTooltipState.clear();
            return;
        }

        ItemStack stack = event.getItemStack();
        TooltipData data = TooltipManager.find(stack);
        if (data == null) {
            SpellTooltipState.clear();
            return;
        }

        event.setMaxWidth(data.width() > 0 ? data.width() : -1);
        ObscureTooltipCenter.setContentWidth(0);

        if (data.options().replace()) {
            var iterator = event.getTooltipElements().iterator();
            boolean titleKept = false;
            while (iterator.hasNext()) {
                var element = iterator.next();
                if (element.left().isEmpty()) continue;
                if (!titleKept) {
                    titleKept = true;
                    continue;
                }
                iterator.remove();
            }
        }

        List<Component> autoStats = List.of();
        if (data.options().autoStats()) {
            List<Component> lines = new ArrayList<>();
            Minecraft mc = Minecraft.getInstance();
            Player player = mc.player;
            AttributeUtil.applyModifierTooltips(stack, lines::add,
                    AttributeTooltipContext.of(player, Item.TooltipContext.of(mc.level), TooltipFlag.Default.NORMAL));
            autoStats = List.copyOf(lines);
        }

        List<SpellEntry> spells = List.of();
        if ("spellbook".equals(data.type()) && ModList.get().isLoaded("irons_spellbooks")) {
            spells = IronsSpellbooksCompat.collectSpells(stack, Minecraft.getInstance().player);
        }
        int selectedSpell = -1;
        if (spells.isEmpty()) {
            SpellTooltipState.clear();
        } else {
            selectedSpell = SpellTooltipState.update(stack, spells.size());
        }

        List<TooltipData.Stat> stats = new ArrayList<>(ItemStatsReader.read(stack));
        List<Component> abilityLines = List.of();
        if ("spellbook".equals(data.type()) && ModList.get().isLoaded("irons_spellbooks")) {
            stats.addAll(IronsSpellbooksCompat.collectStats(stack, Minecraft.getInstance().player));
            abilityLines = IronsSpellbooksCompat.collectAbilities(stack);
        }
        LynhanTooltipBody body = new LynhanTooltipBody(data, stats, autoStats, spells, selectedSpell, abilityLines);
        if (!body.isEmpty()) {
            event.getTooltipElements().add(Either.right(body));
        }
    }
}
