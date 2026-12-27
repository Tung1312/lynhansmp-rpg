package com.lynhansmp.rpg.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/** Curios head stats for Iron's Artifice hats: Cowboy speed, Tricorne armor. */
public final class CuriosCowboyHatCompat {
    public static final ResourceLocation COWBOY_HAT_ID =
            ResourceLocation.fromNamespaceAndPath("irons_artifice", "cowboy_hat");
    public static final ResourceLocation TRICORNE_ID =
            ResourceLocation.fromNamespaceAndPath("irons_artifice", "tricorne");
    private static final double SPEED_BONUS = 0.05D;
    private static final double TRICORNE_ARMOR = 3.0D;

    private CuriosCowboyHatCompat() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(CuriosCowboyHatCompat::onAttributeModifiers);
    }

    public static ItemStack findHeadStack(LivingEntity entity, ResourceLocation itemId) {
        if (!(entity instanceof Player player)) return ItemStack.EMPTY;
        return CuriosApi.getCuriosInventory(player)
                .map(inv -> {
                    ICurioStacksHandler handler = inv.getCurios().get("head");
                    if (handler == null) return ItemStack.EMPTY;
                    IDynamicStackHandler stacks = handler.getStacks();
                    for (int i = 0; i < stacks.getSlots(); i++) {
                        ItemStack stack = stacks.getStackInSlot(i);
                        if (!stack.isEmpty()
                                && itemId.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
                            return stack;
                        }
                    }
                    return ItemStack.EMPTY;
                }).orElse(ItemStack.EMPTY);
    }

    public static boolean isWearingHead(LivingEntity entity, ResourceLocation itemId) {
        return !findHeadStack(entity, itemId).isEmpty();
    }

    private static void onAttributeModifiers(CurioAttributeModifierEvent event) {
        if (!"head".equals(event.getSlotContext().identifier())) return;
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (COWBOY_HAT_ID.equals(id)) {
            event.clearModifiers();
            event.addModifier(Attributes.MOVEMENT_SPEED, new AttributeModifier(event.getId(), SPEED_BONUS,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        } else if (TRICORNE_ID.equals(id)) {
            event.clearModifiers();
            event.addModifier(Attributes.ARMOR, new AttributeModifier(event.getId(), TRICORNE_ARMOR,
                    AttributeModifier.Operation.ADD_VALUE));
        }
    }
}
