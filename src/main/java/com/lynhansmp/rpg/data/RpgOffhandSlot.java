package com.lynhansmp.rpg.data;

import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Vanilla offhand slot (inventory index 40) with the vanilla offhand place/equip behavior. */
public class RpgOffhandSlot extends Slot {
    private final Player owner;

    public RpgOffhandSlot(Inventory inventory, Player owner, int x, int y) {
        super(inventory, Inventory.SLOT_OFFHAND, x, y);
        this.owner = owner;
    }

    @Override
    public void setByPlayer(ItemStack stack, ItemStack previous) {
        owner.onEquipItem(EquipmentSlot.OFFHAND, previous, stack);
        super.setByPlayer(stack, previous);
    }

    @Override
    public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
        return Pair.of(InventoryMenu.BLOCK_ATLAS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD);
    }
}
