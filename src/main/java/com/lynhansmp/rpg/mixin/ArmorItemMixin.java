package com.lynhansmp.rpg.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps Iron's Artifice hats out of vanilla armor slots and dispenser armor equipping. */
@Mixin(ArmorItem.class)
public abstract class ArmorItemMixin {
    private static final ResourceLocation COWBOY_HAT_ID =
            ResourceLocation.fromNamespaceAndPath("irons_artifice", "cowboy_hat");
    private static final ResourceLocation TRICORNE_ID =
            ResourceLocation.fromNamespaceAndPath("irons_artifice", "tricorne");

    private static boolean lynhansmp$isCuriosHat(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        return COWBOY_HAT_ID.equals(id) || TRICORNE_ID.equals(id);
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$blockUse(Level level, Player player, InteractionHand hand,
                                    CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (lynhansmp$isCuriosHat((Item) (Object) this)) {
            cir.setReturnValue(InteractionResultHolder.pass(player.getItemInHand(hand)));
        }
    }

    @Inject(method = "dispenseArmor", at = @At("HEAD"), cancellable = true)
    private static void lynhansmp$blockDispense(BlockSource source, ItemStack stack,
                                                CallbackInfoReturnable<Boolean> cir) {
        if (lynhansmp$isCuriosHat(stack.getItem())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getEquipmentSlot", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$blockArmorSlot(CallbackInfoReturnable<EquipmentSlot> cir) {
        if (lynhansmp$isCuriosHat((Item) (Object) this)) {
            cir.setReturnValue(EquipmentSlot.MAINHAND);
        }
    }

    @Inject(method = "getDefaultAttributeModifiers", at = @At("HEAD"), cancellable = true)
    private void lynhansmp$removeArmorStats(CallbackInfoReturnable<ItemAttributeModifiers> cir) {
        if (lynhansmp$isCuriosHat((Item) (Object) this)) {
            cir.setReturnValue(ItemAttributeModifiers.EMPTY);
        }
    }
}
