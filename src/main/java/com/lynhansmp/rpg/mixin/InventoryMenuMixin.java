package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.data.RpgArmorSlot;
import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Removes crafting/offhand slots, keeps armor as four custom slots and adds the custom armor boxes. */
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin {
    private static final int ARMOR_BASE = 36;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void lynhansmp$setupSlots(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        List<Slot> slots = menu.slots;
        for (int i = slots.size() - 1; i >= 0; i--) {
            int index = slots.get(i).index;
            if (index < 9 || index == 45) {
                slots.remove(i);
            }
        }
        for (int i = 0; i < slots.size(); i++) {
            slots.get(i).index = i;
        }
        AbstractContainerMenuAccessor access = (AbstractContainerMenuAccessor) this;
        access.lynhansmp$lastSlots().clear();
        access.lynhansmp$remoteSlots().clear();
        for (int i = 0; i < slots.size(); i++) {
            access.lynhansmp$lastSlots().add(ItemStack.EMPTY);
            access.lynhansmp$remoteSlots().add(ItemStack.EMPTY);
        }
        addArmorSlots(access, inventory, owner);
    }

    private static void addArmorSlots(AbstractContainerMenuAccessor access, Inventory inventory, Player owner) {
        access.lynhansmp$addSlot(new RpgArmorSlot(inventory, owner, EquipmentSlot.HEAD, 39, 21, -13));
        access.lynhansmp$addSlot(new RpgArmorSlot(inventory, owner, EquipmentSlot.CHEST, 38, 21, 5));
        access.lynhansmp$addSlot(new RpgArmorSlot(inventory, owner, EquipmentSlot.LEGS, 37, 21, 23));
        access.lynhansmp$addSlot(new RpgArmorSlot(inventory, owner, EquipmentSlot.FEET, 36, 21, 41));
    }

    private static int armorTarget(AbstractContainerMenu menu, Player player, ItemStack stack) {
        EquipmentSlot equip = player.getEquipmentSlotForItem(stack);
        if (equip.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) return -1;
        return switch (equip) {
            case HEAD -> ARMOR_BASE;
            case CHEST -> ARMOR_BASE + 1;
            case LEGS -> ARMOR_BASE + 2;
            case FEET -> ARMOR_BASE + 3;
            default -> -1;
        };
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$quickMove(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        Slot slot = menu.slots.get(slotIndex);
        if (!slot.hasItem()) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        AbstractContainerMenuAccessor access = (AbstractContainerMenuAccessor) this;
        boolean moved = false;
        if (slot.index < ARMOR_BASE) {
            int target = armorTarget(menu, player, stack);
            if (target >= 0 && !menu.slots.get(target).hasItem()) {
                moved = access.lynhansmp$moveItemStackTo(stack, target, target + 1, false);
            }
        }
        if (!moved) {
            if (slot.index < 27) {
                moved = access.lynhansmp$moveItemStackTo(stack, 27, ARMOR_BASE, true);
            } else if (slot.index < ARMOR_BASE) {
                moved = access.lynhansmp$moveItemStackTo(stack, 0, 27, true);
            } else {
                moved = access.lynhansmp$moveItemStackTo(stack, 0, ARMOR_BASE, true);
            }
        }
        if (!moved || stack.getCount() == original.getCount()) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        slot.onTake(player, stack);
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY, original);
        } else {
            slot.setChanged();
        }
        cir.setReturnValue(stack);
    }
}
