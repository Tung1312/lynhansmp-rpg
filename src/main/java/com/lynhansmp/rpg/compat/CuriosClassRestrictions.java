package com.lynhansmp.rpg.compat;

import com.lynhansmp.rpg.data.ClassItemRestrictions;
import com.lynhansmp.rpg.tooltip.ItemDefinitionManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/** Enforces item-definition class restrictions for Curios slots. */
public final class CuriosClassRestrictions {
    private CuriosClassRestrictions() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(CuriosClassRestrictions::onCanEquip);
    }

    private static void onCanEquip(CurioCanEquipEvent event) {
        if (!ItemDefinitionManager.hasClassRestrictions()) return;
        if (event.getEntity() instanceof Player player
                && !ItemDefinitionManager.isAllowedForPlayer(event.getStack(), player)) {
            ClassItemRestrictions.notifyRestricted(player);
            event.setEquipResult(TriState.FALSE);
        }
    }

    public static void purge(Player player) {
        if (!ItemDefinitionManager.hasClassRestrictions()) return;
        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            for (ICurioStacksHandler handler : inventory.getCurios().values()) {
                purge(handler.getStacks(), player);
                purge(handler.getCosmeticStacks(), player);
            }
        });
    }

    private static void purge(IDynamicStackHandler stacks, Player player) {
        for (int i = 0; i < stacks.getSlots(); i++) {
            ItemStack stack = stacks.getStackInSlot(i);
            if (stack.isEmpty() || ItemDefinitionManager.isAllowedForPlayer(stack, player)) continue;
            stacks.setStackInSlot(i, ItemStack.EMPTY);
            ClassItemRestrictions.returnToInventory(player, stack);
            ClassItemRestrictions.notifyRestricted(player);
        }
    }
}
