package com.lynhansmp.rpg.compat;

import com.lynhansmp.rpg.tooltip.ItemDefinitionManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/** Purges disabled items from Curios slots; only called when Curios is loaded. */
public final class CuriosDisabledPurge {
    private CuriosDisabledPurge() {}

    public static void purge(Player player) {
        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            for (ICurioStacksHandler handler : inventory.getCurios().values()) {
                purge(handler.getStacks());
                purge(handler.getCosmeticStacks());
            }
        });
    }

    private static void purge(IDynamicStackHandler stacks) {
        for (int i = 0; i < stacks.getSlots(); i++) {
            if (ItemDefinitionManager.isDisabled(stacks.getStackInSlot(i))) {
                stacks.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }
}
