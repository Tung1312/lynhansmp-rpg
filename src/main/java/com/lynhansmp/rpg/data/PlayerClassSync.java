package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.LynhanSmpRpg;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Re-syncs the player's selected class after login and respawn. */
@EventBusSubscriber(modid = LynhanSmpRpg.MOD_ID)
public final class PlayerClassSync {
    private PlayerClassSync() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!event.getEntity().level().isClientSide()) {
            event.getEntity().syncData(ModAttachments.PLAYER_CLASS.get());
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!event.getEntity().level().isClientSide()) {
            event.getEntity().syncData(ModAttachments.PLAYER_CLASS.get());
        }
    }
}
