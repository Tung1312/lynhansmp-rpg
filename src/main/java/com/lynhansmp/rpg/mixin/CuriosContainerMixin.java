package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.data.RpgArmorSlot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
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
import top.theillusivec4.curios.common.inventory.container.CuriosContainer;

/** Removes crafting/offhand slots, adds 4 custom armor slots and keeps Curios slots always available. */
@Mixin(value = CuriosContainer.class, remap = false)
public abstract class CuriosContainerMixin {
    @Inject(method = "setPage", at = @At("TAIL"), remap = false)
    private void lynhansmp$setupSlots(int page, CallbackInfo ci) {
        CuriosContainer container = (CuriosContainer) (Object) this;
        if (container.player.isCreative()) return;
        List<Slot> slots = container.slots;
        List<Slot> old = new ArrayList<>();
        for (Slot slot : slots) {
            int index = slot.index;
            if (index >= 9 && index != 45) old.add(slot);
        }
        AbstractContainerMenuAccessor access = (AbstractContainerMenuAccessor) this;
        slots.clear();
        access.lynhansmp$lastSlots().clear();
        access.lynhansmp$remoteSlots().clear();
        Player player = container.player;
        access.lynhansmp$addSlot(new RpgArmorSlot(player.getInventory(), player, EquipmentSlot.HEAD, 39, 141, -14));
        access.lynhansmp$addSlot(new RpgArmorSlot(player.getInventory(), player, EquipmentSlot.CHEST, 38, 141, 4));
        access.lynhansmp$addSlot(new RpgArmorSlot(player.getInventory(), player, EquipmentSlot.LEGS, 37, 141, 22));
        access.lynhansmp$addSlot(new RpgArmorSlot(player.getInventory(), player, EquipmentSlot.FEET, 36, 141, 40));
        for (Slot slot : old) {
            access.lynhansmp$addSlot(slot);
        }
    }

    private static int armorTarget(Player player, ItemStack stack) {
        EquipmentSlot equip = player.getEquipmentSlotForItem(stack);
        if (equip.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) return -1;
        return switch (equip) {
            case HEAD -> 0;
            case CHEST -> 1;
            case LEGS -> 2;
            case FEET -> 3;
            default -> -1;
        };
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true, remap = false)
    private void lynhansmp$quickMove(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
        if (player.isCreative()) return;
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
        if (slot.index >= 4 && slot.index < 40) {
            int target = armorTarget(player, stack);
            if (target >= 0 && !menu.slots.get(target).hasItem()) {
                moved = access.lynhansmp$moveItemStackTo(stack, target, target + 1, false);
            }
        }
        if (!moved) {
            if (slot.index < 4) {
                moved = access.lynhansmp$moveItemStackTo(stack, 4, 40, true);
            } else if (slot.index < 31) {
                moved = access.lynhansmp$moveItemStackTo(stack, 31, 40, true);
            } else if (slot.index < 40) {
                moved = access.lynhansmp$moveItemStackTo(stack, 4, 31, true);
            } else {
                moved = access.lynhansmp$moveItemStackTo(stack, 4, 40, true);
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
