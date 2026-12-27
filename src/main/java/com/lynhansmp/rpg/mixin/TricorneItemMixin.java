package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.compat.CuriosCowboyHatCompat;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Lets Tricorne's first-shot ability find the hat in the Curios head slot instead of vanilla armor. */
@Mixin(targets = "io.redspace.irons_artifice.item.TricorneItem", remap = false)
public abstract class TricorneItemMixin {
    @Redirect(method = "handleTricorneAbility",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack lynhansmp$useCuriosHead(LivingEntity entity, EquipmentSlot slot) {
        if (slot == EquipmentSlot.HEAD && ModList.get().isLoaded("curios")) {
            ItemStack stack = CuriosCowboyHatCompat.findHeadStack(entity, CuriosCowboyHatCompat.TRICORNE_ID);
            if (!stack.isEmpty()) return stack;
        }
        return entity.getItemBySlot(slot);
    }
}
