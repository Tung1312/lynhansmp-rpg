package com.lynhansmp.rpg.data;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.sirgrantd.sg_economy.api.SGEconomyApi;

/** Player death penalty: lose 50% of the current SG Economy balance. */
public final class CoinDeathEvents {
    private CoinDeathEvents() {}

    public static void onLivingDeath(LivingDeathEvent event) {
        if (!ModList.get().isLoaded("sg_economy")) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        double balance = SGEconomyApi.getBalance(player);
        if (balance <= 0.0) return;
        double loss = SGEconomyApi.isDecimalSystem()
                ? Math.floor(balance * 50.0) / 100.0
                : Math.floor(balance * 0.5);
        if (loss > 0.0 && SGEconomyApi.hasBalance(player, loss)) {
            SGEconomyApi.withdrawBalance(player, loss);
        }
    }
}
