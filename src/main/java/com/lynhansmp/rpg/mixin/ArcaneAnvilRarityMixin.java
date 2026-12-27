package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.data.ModItems;
import com.lynhansmp.rpg.data.RarityDefaults;
import java.util.List;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds Rarity Upgrader as an Arcane Anvil operation while keeping Iron's own recipes intact. */
@Mixin(targets = "io.redspace.ironsspellbooks.gui.arcane_anvil.ArcaneAnvilMenu", remap = false)
public abstract class ArcaneAnvilRarityMixin {
    @Shadow @Final private List<ItemStack> additionalDrops;

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true, remap = false)
    private void lynhansmp$upgradeRarity(CallbackInfo ci) {
        ItemCombinerMenuAccessor slots = (ItemCombinerMenuAccessor) this;
        Container inputSlots = slots.lynhansmp$inputSlots();
        ItemStack base = inputSlots.getItem(0);
        ItemStack addition = inputSlots.getItem(1);
        if (base.isEmpty() || addition.isEmpty()
                || !addition.is(ModItems.RARITY_UPGRADER.get())
                || !RarityDefaults.canUpgradeRarity(base)) {
            return;
        }
        additionalDrops.clear();
        ItemStack result = base.copy();
        result.setCount(1);
        if (RarityDefaults.upgradeStackRarity(result)) {
            slots.lynhansmp$resultSlots().setItem(0, result);
        }
        ci.cancel();
    }
}
