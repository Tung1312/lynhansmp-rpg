package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.LynhanSmpRpg;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.sirgrantd.sg_economy.api.SGEconomyApi;

/** Deposits picked-up gold coins straight into the SG Economy balance instead of the inventory. */
public final class CoinPickupEvents {
    private static final SoundEvent COIN_COLLECT = SoundEvent.createVariableRangeEvent(
            ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "collect_coins"));

    private CoinPickupEvents() {}

    public static void onItemPickup(ItemEntityPickupEvent.Pre event) {
        if (!ModList.get().isLoaded("sg_economy")) return;
        ItemEntity entity = event.getItemEntity();
        ItemStack stack = entity.getItem();
        if (stack.isEmpty()) return;
        double value;
        if (stack.is(ModItems.GOLD_COIN.get())) {
            value = 1.0;
        } else if (stack.is(ModItems.COIN_BAG.get())) {
            value = 10.0;
        } else {
            return;
        }
        if (entity.hasPickUpDelay() || entity.level().isClientSide) return;
        Player player = event.getPlayer();
        UUID target = entity.getTarget();
        if (target != null && !target.equals(player.getUUID())) return;
        int count = stack.getCount();
        double deposit = count * value;
        if (count <= 0 || deposit <= 0.0 || !SGEconomyApi.depositBalance(player, deposit)) return;
        event.setCanPickup(TriState.FALSE);
        entity.discard();
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), COIN_COLLECT,
                SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
