package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.compat.IronsSpellbooksCompat;
import com.lynhansmp.rpg.data.RarityDefaults;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/** Resolves the effective display rarity and rarity-defined accent for an item stack on the client. */
public final class TooltipRarity {
    private TooltipRarity() {}

    @Nullable
    public static String effectiveRarity(ItemStack stack) {
        if (ModList.get().isLoaded("irons_spellbooks")) {
            String scrollRarity = IronsSpellbooksCompat.scrollRarity(stack);
            if (scrollRarity != null) return scrollRarity;
        }
        String rarity = RarityDefaults.effectiveRarity(stack);
        return rarity == null || rarity.isBlank() ? null : rarity;
    }

    public static TextColor accent(ItemStack stack) {
        TextColor accent = RarityDefaults.accentFor(effectiveRarity(stack));
        return accent != null ? accent : TextColor.fromLegacyFormat(ChatFormatting.AQUA);
    }
}
