package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.tooltip.ItemDefinitionManager;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Filters disabled items out of every generated loot table result. */
@Mixin(LootTable.class)
public abstract class LootTableMixin {
    @Inject(method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;",
            at = @At("RETURN"), cancellable = true)
    private void lynhansmp$filterDisabledLoot(LootContext context,
                                              CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir) {
        ObjectArrayList<ItemStack> items = cir.getReturnValue();
        if (items == null || items.isEmpty() || !ItemDefinitionManager.hasDisabledItems()) return;
        if (items.removeIf(stack -> ItemDefinitionManager.isDisabled(stack))) {
            cir.setReturnValue(items);
        }
    }
}
