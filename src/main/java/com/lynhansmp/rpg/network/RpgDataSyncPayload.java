package com.lynhansmp.rpg.network;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.tooltip.ItemDefinitionManager;
import io.netty.handler.codec.DecoderException;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sends all loaded server datapack item definitions and rarity definitions to a client. */
public record RpgDataSyncPayload(Map<String, String> itemDefinitions,
                                 Map<String, String> rarityDefinitions) implements CustomPacketPayload {
    public static final Type<RpgDataSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "rpg_data_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RpgDataSyncPayload> STREAM_CODEC =
            StreamCodec.of(RpgDataSyncPayload::encode, RpgDataSyncPayload::decode);

    private static void encode(RegistryFriendlyByteBuf buf, RpgDataSyncPayload payload) {
        writeMap(buf, payload.itemDefinitions);
        writeMap(buf, payload.rarityDefinitions);
    }

    private static RpgDataSyncPayload decode(RegistryFriendlyByteBuf buf) {
        return new RpgDataSyncPayload(readMap(buf), readMap(buf));
    }

    private static void writeMap(RegistryFriendlyByteBuf buf, Map<String, String> map) {
        buf.writeVarInt(map.size());
        for (Map.Entry<String, String> entry : map.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeUtf(entry.getValue());
        }
    }

    private static Map<String, String> readMap(RegistryFriendlyByteBuf buf) {
        int count = buf.readVarInt();
        if (count < 0 || count > 4096) {
            throw new DecoderException("Invalid synced data map size: " + count);
        }
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < count; i++) {
            map.put(buf.readUtf(), buf.readUtf());
        }
        return map;
    }

    public static void handle(RpgDataSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ItemDefinitionManager.applySynced(payload.itemDefinitions, payload.rarityDefinitions);
            com.lynhansmp.rpg.mixin.CreativeModeTabsAccessor.lynhansmp$setCachedParameters(null);
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
