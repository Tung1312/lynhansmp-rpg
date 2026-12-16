package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.network.RpgDataSyncPayload;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Sends the current server datapack snapshot to joining/reloading clients. */
public final class RpgDataSync {
    private RpgDataSync() {}

    public static void onDatapackSync(OnDatapackSyncEvent event) {
        RpgDataSyncPayload payload = RpgDataReloadListener.currentPayload();
        event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, payload));
    }
}
