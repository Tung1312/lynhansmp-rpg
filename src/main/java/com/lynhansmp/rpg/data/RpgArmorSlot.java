package com.lynhansmp.rpg.data;

import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.lynhansmp.rpg.tooltip.ItemDefinitionManager;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Armor equipment slot with vanilla equip rules. Placeholder icons are drawn by the custom inventory background. */
public class RpgArmorSlot extends Slot {
    private final LivingEntity owner;
    private final EquipmentSlot equipmentSlot;

    public RpgArmorSlot(Container container, LivingEntity owner, EquipmentSlot equipmentSlot, int containerSlot,
                        int x, int y) {
        super(container, containerSlot, x, y);
        this.owner = owner;
        this.equipmentSlot = equipmentSlot;
    }

    @Override
    public void setByPlayer(ItemStack stack, ItemStack previous) {
        owner.onEquipItem(equipmentSlot, previous, stack);
        super.setByPlayer(stack, previous);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (owner instanceof Player player && !ItemDefinitionManager.isAllowedForPlayer(stack, player)) {
            ClassItemRestrictions.notifyRestricted(player);
            return false;
        }
        return stack.canEquip(equipmentSlot, owner);
    }

    @Override
    public boolean mayPickup(Player player) {
        ItemStack stack = getItem();
        return !stack.isEmpty() && !player.isCreative()
                && EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)
                ? false : super.mayPickup(player);
    }
}
