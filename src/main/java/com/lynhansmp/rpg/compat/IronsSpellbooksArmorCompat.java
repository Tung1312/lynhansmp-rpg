package com.lynhansmp.rpg.compat;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.client.TagBadgeRenderer;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

/** Handles Iron's Spellbooks armor full-set bonuses, school-specific spell power, and imbue blocking. */
public final class IronsSpellbooksArmorCompat {
    private static final ResourceLocation SPELL_POWER_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "full_set_spell_power");
    private static final double FULL_SET_BONUS = 0.5D;
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final String[] ARMOR_PIECES = {"_helmet", "_chestplate", "_leggings", "_boots"};

    private static final List<ArmorSet> SETS = List.of(
            new ArmorSet("pyromancer", AttributeRegistry.FIRE_SPELL_POWER, SchoolRegistry.FIRE_RESOURCE),
            new ArmorSet("cryomancer", AttributeRegistry.ICE_SPELL_POWER, SchoolRegistry.ICE_RESOURCE),
            new ArmorSet("electromancer", AttributeRegistry.LIGHTNING_SPELL_POWER, SchoolRegistry.LIGHTNING_RESOURCE),
            new ArmorSet("shadowwalker", AttributeRegistry.ENDER_SPELL_POWER, SchoolRegistry.ENDER_RESOURCE),
            new ArmorSet("archevoker", AttributeRegistry.EVOCATION_SPELL_POWER, SchoolRegistry.EVOCATION_RESOURCE),
            new ArmorSet("cultist", AttributeRegistry.BLOOD_SPELL_POWER, SchoolRegistry.BLOOD_RESOURCE),
            new ArmorSet("plagued", AttributeRegistry.NATURE_SPELL_POWER, SchoolRegistry.NATURE_RESOURCE),
            new ArmorSet("priest", AttributeRegistry.HOLY_SPELL_POWER, SchoolRegistry.HOLY_RESOURCE)
    );
    private static final Map<String, Integer> SCHOOL_COLORS = Map.of(
            "blood", 0xE62D41,
            "ender", 0x8D58E1,
            "evocation", 0xF6F5CB,
            "fire", 0xFF792B,
            "holy", 0xFFE865,
            "ice", 0xC9F8FF,
            "lightning", 0x60B4FF,
            "nature", 0x55D768
    );
    private static final Map<String, ArmorSet> SETS_BY_PREFIX = SETS.stream()
            .collect(java.util.stream.Collectors.toMap(ArmorSet::prefix, set -> set));
    private static final Map<Player, ArmorSet> ACTIVE_SETS = new WeakHashMap<>();

    private IronsSpellbooksArmorCompat() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(IronsSpellbooksArmorCompat::onItemAttributeModifiers);
        NeoForge.EVENT_BUS.addListener(IronsSpellbooksArmorCompat::onPlayerTick);
    }

    private static void onItemAttributeModifiers(ItemAttributeModifierEvent event) {
        ArmorSet set = setFor(event.getItemStack());
        if (set == null) return;
        event.removeAllModifiersFor(set.powerAttribute());
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        ArmorSet fullSet = null;
        for (ArmorSet set : SETS) {
            if (wornPieceCount(player, set) == 4) {
                fullSet = set;
                break;
            }
        }
        ArmorSet current = ACTIVE_SETS.get(player);
        if (current == fullSet) return;
        if (current != null) removeBonus(player, current);
        if (fullSet != null) {
            applyBonus(player, fullSet);
            ACTIVE_SETS.put(player, fullSet);
        } else {
            ACTIVE_SETS.remove(player);
        }
    }

    private static void applyBonus(Player player, ArmorSet set) {
        AttributeInstance instance = player.getAttribute(set.powerAttribute());
        if (instance == null) return;
        instance.addOrUpdateTransientModifier(new AttributeModifier(SPELL_POWER_MODIFIER_ID, FULL_SET_BONUS,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    private static void removeBonus(Player player, ArmorSet set) {
        AttributeInstance instance = player.getAttribute(set.powerAttribute());
        if (instance != null) instance.removeModifier(SPELL_POWER_MODIFIER_ID);
    }

    @Nullable
    private static ArmorSet setFor(ItemStack stack) {
        if (stack.isEmpty()) return null;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!"irons_spellbooks".equals(id.getNamespace())) return null;
        String path = id.getPath();
        for (int i = 0; i < ARMOR_PIECES.length; i++) {
            String suffix = ARMOR_PIECES[i];
            if (!path.endsWith(suffix)) continue;
            String prefix = path.substring(0, path.length() - suffix.length());
            return SETS_BY_PREFIX.get(prefix);
        }
        return null;
    }

    private static int wornPieceCount(Player player, ArmorSet set) {
        int count = 0;
        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            ItemStack equipped = player.getItemBySlot(ARMOR_SLOTS[i]);
            if (equipped.isEmpty()) continue;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(equipped.getItem());
            if ("irons_spellbooks".equals(id.getNamespace())
                    && (set.prefix() + ARMOR_PIECES[i]).equals(id.getPath())) {
                count++;
            }
        }
        return count;
    }

    public static boolean isSpellArmor(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem)) return false;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return "irons_spellbooks".equals(id.getNamespace());
    }

    public static List<Component> collectSetBonusLines(ItemStack stack, @Nullable Player player) {
        ArmorSet set = setFor(stack);
        if (set == null) return List.of();
        int worn = player == null ? 0 : wornPieceCount(player, set);
        ChatFormatting countColor = worn <= 0 ? ChatFormatting.DARK_GRAY
                : worn >= 4 ? ChatFormatting.GOLD : ChatFormatting.GRAY;
        Component count = Component.literal(Integer.toString(worn)).withStyle(countColor);
        Component header = Component.translatable("tooltip.lynhansmp_rpg.full_set_bonus", count)
                .withStyle(ChatFormatting.GOLD);
        SchoolType school = SchoolRegistry.getSchool(set.schoolId());
        String schoolPath = set.schoolId().getPath();
        int schoolColor = SCHOOL_COLORS.getOrDefault(schoolPath,
                TagBadgeRenderer.badgeColor("school", schoolPath));
        Style schoolStyle = (school == null ? Style.EMPTY : school.getDisplayName().getStyle())
                .withColor(TextColor.fromRgb(schoolColor));
        Component schoolName = school == null
                ? Component.literal(set.prefix())
                : school.getDisplayName();
        MutableComponent schoolPhrase = Component.empty()
                .append(schoolName.copy().withStyle(schoolStyle))
                .append(Component.literal(" Spell").withStyle(schoolStyle));
        Component bonus = Component.empty()
                .append(schoolPhrase)
                .append(Component.literal(" deals ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal("+50%").withStyle(ChatFormatting.RED))
                .append(Component.literal(" damage").withStyle(ChatFormatting.GRAY));
        return List.of(header, bonus);
    }

    private record ArmorSet(String prefix, Holder<Attribute> powerAttribute, ResourceLocation schoolId) {}
}
