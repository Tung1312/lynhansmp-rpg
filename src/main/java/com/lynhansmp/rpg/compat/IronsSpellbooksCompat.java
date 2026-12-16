package com.lynhansmp.rpg.compat;

import com.lynhansmp.rpg.client.ItemStatsReader;
import com.lynhansmp.rpg.client.SpellEntry;
import com.lynhansmp.rpg.tooltip.TooltipData;
import com.google.common.collect.Multimap;
import io.redspace.ironsspellbooks.api.item.IScroll;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.api.spells.SpellSlot;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.item.UniqueSpellBook;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.util.TooltipsUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Reads spells from any Iron's Spellbooks spellbook (including addons). Caller guards with ModList. */
public final class IronsSpellbooksCompat {
    private static final Map<String, Integer> SCHOOL_ACCENTS = Map.of(
            "fire", 0xff7a2f,
            "ice", 0xdcebff,
            "lightning", 0xa3d4ff,
            "holy", 0xffe08a,
            "ender", 0x7a3fd6,
            "blood", 0xdc2743,
            "evocation", 0xf3e9c6,
            "nature", 0x38c74a,
            "eldritch", 0x0f839c);

    private IronsSpellbooksCompat() {}

    private static List<SpellData> readSpellData(ItemStack stack) {
        List<SpellData> dataList = new ArrayList<>();
        if (ISpellContainer.isSpellContainer(stack)) {
            ISpellContainer container = ISpellContainer.get(stack);
            if (container != null) {
                for (SpellSlot slot : container.getActiveSpells()) {
                    if (slot != null && isValid(slot.spellData())) dataList.add(slot.spellData());
                }
                if (dataList.isEmpty()) {
                    SpellSlot[] slots = container.getAllSpells();
                    if (slots != null) {
                        for (SpellSlot slot : slots) {
                            if (slot != null && isValid(slot.spellData())) dataList.add(slot.spellData());
                        }
                    }
                }
            }
        }
        if (dataList.isEmpty() && stack.getItem() instanceof UniqueSpellBook unique) {
            for (SpellData data : unique.getSpells()) {
                if (isValid(data)) dataList.add(data);
            }
        }
        return dataList;
    }

    @Nullable
    public static String scrollRarity(ItemStack stack) {
        if (!(stack.getItem() instanceof IScroll)) return null;
        List<SpellData> spells = readSpellData(stack);
        return spells.isEmpty() ? null : spells.get(0).getRarity().getSerializedName();
    }

    @Nullable
    public static String scrollSchool(ItemStack stack) {
        if (!(stack.getItem() instanceof IScroll)) return null;
        List<SpellData> spells = readSpellData(stack);
        if (spells.isEmpty()) return null;
        SchoolType school = spells.get(0).getSpell().getSchoolType();
        return school == null ? null : school.getId().getPath();
    }

    @Nullable
    public static TextColor scrollAccent(ItemStack stack) {
        if (!(stack.getItem() instanceof IScroll)) return null;
        List<SpellData> spells = readSpellData(stack);
        if (spells.isEmpty()) return null;
        SchoolType school = spells.get(0).getSpell().getSchoolType();
        if (school == null) return null;
        Integer rgb = SCHOOL_ACCENTS.get(school.getId().getPath());
        if (rgb != null) return TextColor.fromRgb(rgb);
        return school.getDisplayName().getStyle().getColor();
    }

    public static List<SpellEntry> collectSpells(ItemStack stack, LocalPlayer player) {
        if (player == null) return List.of();

        List<SpellData> dataList = readSpellData(stack);
        List<SpellEntry> entries = new ArrayList<>();
        for (SpellData data : dataList) {
            AbstractSpell spell = data.getSpell();
            int effectiveLevel = spell.getLevelFor(data.getLevel(), player);
            boolean unlearned = !isLearned(spell, data, player);
            Component rawTitle = TooltipsUtils.getTitleComponent(data, player);
            Component title = unlearned
                    ? Component.literal(rawTitle.getString()).withStyle(ChatFormatting.GRAY)
                    : rawTitle.copy();
            Component description = unlearned
                    ? null
                    : Component.translatable(spell.getComponentId() + ".guide").withStyle(ChatFormatting.GRAY);
            List<SpellEntry.Stat> stats = new ArrayList<>();
            if (!unlearned) {
                int level = spell.getLevelFor(data.getLevel(), player);
                var uniqueInfo = spell.getUniqueInfo(level, player);
                boolean raiseHell = spell.getSpellResource()
                        .equals(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "raise_hell"));
                for (int i = 0; i < uniqueInfo.size(); i++) {
                    if (raiseHell && i == 0) {
                        float bonus = Utils.getWeaponDamage(player);
                        float base = spell.getSpellPower(level, player);
                        Component value = Component.literal(Utils.stringTruncation(base, 1))
                                .withStyle(ChatFormatting.GREEN);
                        if (bonus > 0.0f) {
                            value = value.copy().append(Component.literal(" (+" + Utils.stringTruncation(bonus, 1) + ")")
                                    .withStyle(ChatFormatting.GOLD));
                        }
                        stats.add(new SpellEntry.Stat(Component.literal("Damage").withStyle(ChatFormatting.GRAY), value));
                        continue;
                    }
                    addSpellStat(stats, uniqueInfo.get(i).getString().trim(), null);
                }
                CastType castType = spell.getCastType();
                if (castType != CastType.INSTANT) {
                    String time = Utils.timeFromTicks(spell.getEffectiveCastTime(level, player), 2);
                    addSpellStat(stats, TooltipsUtils.getCastTimeComponent(castType, time).getString().trim(),
                            ChatFormatting.BLUE);
                }
                int manaCost = spell.getManaCost(level);
                if (manaCost > 0) {
                    addSpellStat(stats, TooltipsUtils.getManaCostComponent(castType, manaCost).getString().trim(),
                            ChatFormatting.BLUE);
                }
                if (spell.getSpellCooldown() > 0) {
                    String cooldown = Utils.timeFromTicks(effectiveCooldownTicks(spell, player), 2);
                    addSpellStat(stats, Component.translatable("ui.irons_spellbooks.cooldown", cooldown)
                            .getString().trim(), ChatFormatting.BLUE);
                }
            }
            String school = null;
            if (!unlearned) {
                SchoolType schoolType = spell.getSchoolType();
                if (schoolType != null) school = schoolType.getId().getPath();
            }
            entries.add(new SpellEntry(spell.getSpellIconResource(), title, description,
                    List.copyOf(stats), school, unlearned));
        }
        return List.copyOf(entries);
    }

    public static boolean hasUnlearnedSpell(ItemStack stack, @Nullable LocalPlayer player) {
        if (player == null) return false;
        for (SpellData data : readSpellData(stack)) {
            if (!isLearned(data.getSpell(), data, player)) return true;
        }
        return false;
    }

    private static boolean isLearned(AbstractSpell spell, SpellData data, LocalPlayer player) {
        int level = spell.getLevelFor(data.getLevel(), player);
        return ModList.get().isLoaded("unraveling_spells")
                ? UnravelingSpellsCompat.isLearned(spell, level, player)
                : (!spell.requiresLearning() || spell.isLearned(player));
    }

    private static int effectiveCooldownTicks(AbstractSpell spell, LocalPlayer player) {
        double reduction = player.getAttributeValue(AttributeRegistry.COOLDOWN_REDUCTION);
        if (reduction <= 0.0) reduction = 1.0;
        return (int) (spell.getSpellCooldown() * (2.0 - Utils.softCapFormula(reduction)));
    }

    private static void addSpellStat(List<SpellEntry.Stat> stats, String text, ChatFormatting valueColor) {
        if (text.isEmpty()) return;
        stats.add(splitSpellStat(text, valueColor));
    }

    private static SpellEntry.Stat splitSpellStat(String text, ChatFormatting valueColor) {
        int separator = text.indexOf(' ');
        if (separator > 0) {
            String value = text.substring(0, separator);
            String label = text.substring(separator + 1).trim();
            if (!label.isEmpty() && value.matches("^[+-]?\\d.*")) {
                Component labelComponent = Component.literal(label).withStyle(ChatFormatting.GRAY);
                ChatFormatting color = valueColor != null
                        ? valueColor
                        : (value.startsWith("-") ? ChatFormatting.RED : ChatFormatting.GREEN);
                return new SpellEntry.Stat(labelComponent, Component.literal(value).withStyle(color));
            }
        }
        return new SpellEntry.Stat(Component.literal(text).withStyle(ChatFormatting.GRAY), null);
    }

    public static List<TooltipData.Stat> collectStats(ItemStack stack, LocalPlayer player) {
        return collectStats(stack, player, "spellbook");
    }

    public static List<TooltipData.Stat> collectStats(ItemStack stack, LocalPlayer player, String slot) {
        List<TooltipData.Stat> stats = new ArrayList<>();
        int slots = -1;
        if (ISpellContainer.isSpellContainer(stack)) {
            ISpellContainer container = ISpellContainer.get(stack);
            if (container != null) slots = container.getMaxSpellCount();
        }
        if (slots < 0 && stack.getItem() instanceof SpellBook book) {
            slots = book.getMaxSpellSlots();
        }
        if (slots > 0) {
            stats.add(new TooltipData.Stat(Component.literal("Spell Slots"), slots, false,
                    TextColor.fromLegacyFormat(ChatFormatting.YELLOW), true));
        }
        if (stack.getItem() instanceof ICurioItem curio) {
            SlotContext context = new SlotContext(slot, player, 0, false, true);
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("lynhansmp_rpg", "stats");
            Multimap<Holder<Attribute>, AttributeModifier> modifiers = curio.getAttributeModifiers(context, id, stack);
            for (Map.Entry<Holder<Attribute>, AttributeModifier> entry : modifiers.entries()) {
                if (entry.getValue().amount() != 0) {
                    stats.add(ItemStatsReader.stat(entry.getKey(), entry.getValue()));
                }
            }
        }
        return List.copyOf(stats);
    }

    public static List<Component> collectImbueLine(ItemStack stack) {
        if (!ISpellContainer.isSpellContainer(stack) || !Utils.canImbue(stack)) return List.of();
        ISpellContainer container = ISpellContainer.get(stack);
        if (container == null) return List.of();
        return List.of(Component.translatable(
                        "tooltip.irons_spellbooks.can_be_imbued_frame",
                        Component.translatable(
                                        "tooltip.irons_spellbooks.can_be_imbued_number",
                                        container.getActiveSpellCount(),
                                        container.getMaxSpellCount())
                                .withStyle(ChatFormatting.YELLOW))
                .withStyle(ChatFormatting.GOLD));
    }

    private static boolean isValid(SpellData data) {
        if (data == null || data == SpellData.EMPTY) return false;
        AbstractSpell spell = data.getSpell();
        return spell != null && spell != SpellRegistry.none();
    }
}
