package com.lynhansmp.rpg.network;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.data.RarityDefaults;
import com.lynhansmp.rpg.tooltip.TooltipManager;
import io.netty.handler.codec.DecoderException;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sends all loaded server datapack tooltip/rarity definitions to a client. */
public record TooltipSyncPayload(Map<String, String> tooltips, Map<String, String> rarities,
                                 Map<String, String> rarityDefinitions) implements CustomPacketPayload {
    public static final Type<TooltipSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "tooltip_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TooltipSyncPayload> STREAM_CODEC =
            StreamCodec.of(TooltipSyncPayload::encode, TooltipSyncPayload::decode);

    private static void encode(RegistryFriendlyByteBuf buf, TooltipSyncPayload payload) {
        writeMap(buf, payload.tooltips);
        writeMap(buf, payload.rarities);
        writeMap(buf, payload.rarityDefinitions);
    }

    private static TooltipSyncPayload decode(RegistryFriendlyByteBuf buf) {
        return new TooltipSyncPayload(readMap(buf), readMap(buf), readMap(buf));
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

    public static void handle(TooltipSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            TooltipManager.applySynced(payload.tooltips);
            RarityDefaults.applySynced(payload.rarities, payload.rarityDefinitions);
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
