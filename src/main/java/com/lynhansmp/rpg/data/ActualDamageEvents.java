package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.network.ActualDamagePayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Sends the real pre-health-cap damage of player attacks to the client damage indicator mod. */
public final class ActualDamageEvents {
    private ActualDamageEvents() {}

    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!ModList.get().isLoaded("immersivedamageindicators")) return;
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof ServerPlayer player) || attacker == event.getEntity()) return;
        float damage = event.getNewDamage();
        if (!Float.isFinite(damage) || damage <= 0.0F) return;
        PacketDistributor.sendToPlayer(player, new ActualDamagePayload(event.getEntity().getId(), damage));
    }
}
