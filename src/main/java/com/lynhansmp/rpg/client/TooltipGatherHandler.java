package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.compat.CuriosCompat;
import com.lynhansmp.rpg.compat.IronsSpellbooksArmorCompat;
import com.lynhansmp.rpg.compat.IronsArtificeCompat;
import com.lynhansmp.rpg.compat.IronsSpellbooksCompat;
import com.lynhansmp.rpg.tooltip.TooltipData;
import com.lynhansmp.rpg.tooltip.TooltipManager;
import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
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
import org.jetbrains.annotations.Nullable;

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
        TooltipData data = TooltipManager.findOrDefault(stack);

        ObscureTooltipCenter.setContentWidth(0);

        if (data.replaceVanilla()) {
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

        List<SpellEntry> spells = collectSpells(stack);
        boolean spellbook = ModList.get().isLoaded("irons_spellbooks")
                && IronsSpellbooksCompat.isSpellBook(stack);
        int selectedSpell = -1;
        if (!spellbook || spells.isEmpty()) {
            SpellTooltipState.clear();
        } else {
            selectedSpell = SpellTooltipState.update(stack, spells.size());
        }

        LynhanTooltipBody body = buildBody(stack, data, spells, selectedSpell, spellbook);
        if (!body.isEmpty()) {
            event.getTooltipElements().add(Either.right(body));
        }
    }

    static List<SpellEntry> collectSpells(ItemStack stack) {
        if (ModList.get().isLoaded("irons_spellbooks")) {
            return IronsSpellbooksCompat.collectSpells(stack, Minecraft.getInstance().player);
        }
        return List.of();
    }

    static LynhanTooltipBody buildBody(ItemStack stack, TooltipData data, List<SpellEntry> spells, int selectedSpell,
                                       boolean spellbook) {
        TooltipData.StatsConfig statsConfig = data.stats();
        boolean useLiveStats = statsConfig.mode() != TooltipData.StatsMode.MANUAL;
        boolean useManualStats = statsConfig.mode() != TooltipData.StatsMode.AUTO;

        List<Component> autoStats = List.of();
        if (statsConfig.attributeTooltips()) {
            List<Component> lines = new ArrayList<>();
            Minecraft mc = Minecraft.getInstance();
            Player player = mc.player;
            AttributeUtil.applyModifierTooltips(stack, lines::add,
                    AttributeTooltipContext.of(player, Item.TooltipContext.of(mc.level), TooltipFlag.Default.NORMAL));
            autoStats = List.copyOf(lines);
        }

        List<TooltipData.Stat> stats = new ArrayList<>();
        if (useLiveStats) {
            if (spellbook && ModList.get().isLoaded("irons_spellbooks")) {
                stats.addAll(IronsSpellbooksCompat.collectStats(stack, Minecraft.getInstance().player));
            }
            stats.addAll(ItemStatsReader.read(stack));
            if (ModList.get().isLoaded("curios")) {
                stats.addAll(CuriosCompat.collectStats(stack, Minecraft.getInstance().player));
            }
        }
        List<Component> slotLines = new ArrayList<>();
        if ("accessory".equals(data.type()) && ModList.get().isLoaded("curios")) {
            slotLines.addAll(CuriosCompat.collectSlotLines(stack, Minecraft.getInstance().player));
        }
        List<Component> abilityLines = new ArrayList<>();
        List<Component> orbTooltipLines = List.of();
        List<Component> imbueLines = List.of();
        if (ModList.get().isLoaded("irons_spellbooks")) {
            imbueLines = IronsSpellbooksCompat.collectImbueLine(stack);
            orbTooltipLines = IronsSpellbooksCompat.collectUpgradeOrbLines(stack, Minecraft.getInstance().player);
        }
        List<Component> modifierLines = List.of();
        if (ModList.get().isLoaded("irons_artifice")) {
            modifierLines = IronsArtificeCompat.collectGunModifierLines(stack);
        }
        List<Component> setBonusLines = List.of();
        if (ModList.get().isLoaded("irons_spellbooks")) {
            setBonusLines = IronsSpellbooksArmorCompat.collectSetBonusLines(stack, Minecraft.getInstance().player);
        }
        if (useManualStats) {
            stats.addAll(statsConfig.manual());
        }
        TextColor accent = TooltipRarity.accent(stack);
        return new LynhanTooltipBody(data, stats, autoStats, List.copyOf(slotLines), spellbook, spells, selectedSpell,
                List.copyOf(abilityLines), orbTooltipLines, imbueLines, modifierLines, setBonusLines,
                accent, enchantmentLine(stack));
    }

    @Nullable
    private static Component enchantmentLine(ItemStack stack) {
        List<Component> enchantments = new ArrayList<>();
        stack.getEnchantments().addToTooltip(Item.TooltipContext.of(Minecraft.getInstance().level),
                enchantments::add, TooltipFlag.Default.NORMAL);
        if (enchantments.isEmpty()) return null;
        MutableComponent line = Component.empty();
        for (int i = 0; i < enchantments.size(); i++) {
            if (i > 0) line.append(Component.literal(", ").withStyle(ChatFormatting.BLUE));
            line.append(Component.literal(enchantments.get(i).getString()).withStyle(ChatFormatting.BLUE));
        }
        return line;
    }
}
