package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.compat.CuriosClassRestrictions;
import com.lynhansmp.rpg.network.ClassRestrictedPayload;
import java.util.Map;
import java.util.WeakHashMap;
import com.lynhansmp.rpg.tooltip.ItemDefinitionManager;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Blocks item use/equipment when the player's class is not listed in the item definition. */
public final class ClassItemRestrictions {
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND
    };

    private static final Map<Player, Long> LAST_RESTRICTED_NOTICE = new WeakHashMap<>();
    private static final long RESTRICTED_NOTICE_COOLDOWN_MS = 500L;

    private ClassItemRestrictions() {}

    public static void notifyRestricted(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        long now = System.currentTimeMillis();
        Long last = LAST_RESTRICTED_NOTICE.get(player);
        if (last != null && now - last < RESTRICTED_NOTICE_COOLDOWN_MS) return;
        LAST_RESTRICTED_NOTICE.put(player, now);
        PacketDistributor.sendToPlayer(serverPlayer, ClassRestrictedPayload.INSTANCE);
        serverPlayer.playNotifySound(SoundEvents.VILLAGER_NO, SoundSource.MASTER, 1.0F, 0.8F);
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ClassItemRestrictions::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(ClassItemRestrictions::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(ClassItemRestrictions::onLeftClickBlock);
        NeoForge.EVENT_BUS.addListener(ClassItemRestrictions::onEntityInteract);
        NeoForge.EVENT_BUS.addListener(ClassItemRestrictions::onEntityInteractSpecific);
        NeoForge.EVENT_BUS.addListener(ClassItemRestrictions::onAttack);
        NeoForge.EVENT_BUS.addListener(ClassItemRestrictions::onUseStart);
        NeoForge.EVENT_BUS.addListener(ClassItemRestrictions::onUseTick);
        NeoForge.EVENT_BUS.addListener(ClassItemRestrictions::onArrowLoose);
        NeoForge.EVENT_BUS.addListener(ClassItemRestrictions::onPlayerTick);
    }

    private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        blockInteraction(event);
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        blockInteraction(event);
    }

    private static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        blockInteraction(event);
    }

    private static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        blockInteraction(event);
    }

    private static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        blockInteraction(event);
    }

    private static void blockInteraction(PlayerInteractEvent event) {
        if (!ItemDefinitionManager.hasClassRestrictions()) return;
        Player player = event.getEntity();
        if (!ItemDefinitionManager.isAllowedForPlayer(event.getItemStack(), player)
                && event instanceof ICancellableEvent cancellable) {
            notifyRestricted(player);
            cancellable.setCanceled(true);
        }
    }

    private static void onAttack(AttackEntityEvent event) {
        if (!ItemDefinitionManager.hasClassRestrictions()) return;
        Player player = event.getEntity();
        if (!ItemDefinitionManager.isAllowedForPlayer(player.getMainHandItem(), player)) {
            notifyRestricted(player);
            event.setCanceled(true);
        }
    }

    private static void onUseStart(LivingEntityUseItemEvent.Start event) {
        blockUse(event);
    }

    private static void onUseTick(LivingEntityUseItemEvent.Tick event) {
        blockUse(event);
    }

    private static void blockUse(LivingEntityUseItemEvent event) {
        if (!ItemDefinitionManager.hasClassRestrictions()) return;
        if (!(event.getEntity() instanceof Player player)) return;
        if (!ItemDefinitionManager.isAllowedForPlayer(event.getItem(), player)
                && event instanceof ICancellableEvent cancellable) {
            notifyRestricted(player);
            cancellable.setCanceled(true);
        }
    }

    private static void onArrowLoose(ArrowLooseEvent event) {
        if (!ItemDefinitionManager.hasClassRestrictions()) return;
        Player player = event.getEntity();
        if (!ItemDefinitionManager.isAllowedForPlayer(event.getBow(), player)) {
            notifyRestricted(player);
            event.setCanceled(true);
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!ItemDefinitionManager.hasClassRestrictions()) return;
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        enforceEquipment(player);
        if (player.tickCount % 20 == 0 && ModList.get().isLoaded("curios")) {
            CuriosClassRestrictions.purge(player);
        }
    }

    /** Called when the class changes as well as periodically while equipment is worn. */
    public static void enforceEquipped(Player player) {
        if (!ItemDefinitionManager.hasClassRestrictions()) return;
        enforceEquipment(player);
        if (ModList.get().isLoaded("curios")) {
            CuriosClassRestrictions.purge(player);
        }
    }

    private static void enforceEquipment(Player player) {
        for (EquipmentSlot slot : EQUIPMENT_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty() || ItemDefinitionManager.isAllowedForPlayer(stack, player)) continue;
            player.setItemSlot(slot, ItemStack.EMPTY);
            returnToInventory(player, stack);
            notifyRestricted(player);
        }
    }

    public static void returnToInventory(Player player, ItemStack stack) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < 36 && !stack.isEmpty(); i++) {
            ItemStack existing = inventory.getItem(i);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, stack)
                    && existing.getCount() < existing.getMaxStackSize()) {
                int moved = Math.min(stack.getCount(), existing.getMaxStackSize() - existing.getCount());
                existing.grow(moved);
                stack.shrink(moved);
            }
        }
        for (int i = 0; i < 36 && !stack.isEmpty(); i++) {
            if (inventory.getItem(i).isEmpty()) {
                int moved = Math.min(stack.getCount(), stack.getMaxStackSize());
                inventory.setItem(i, stack.copyWithCount(moved));
                stack.shrink(moved);
            }
        }
        if (!stack.isEmpty()) player.drop(stack, false);
    }
}
