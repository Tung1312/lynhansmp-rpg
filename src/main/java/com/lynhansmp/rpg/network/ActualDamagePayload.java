package com.lynhansmp.rpg.network;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.client.DamageIndicatorDamageTracker;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Carries the real attack damage for Immersive Damage Indicators. */
public record ActualDamagePayload(int entityId, float damage) implements CustomPacketPayload {
    public static final Type<ActualDamagePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "actual_damage"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ActualDamagePayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.entityId());
                buf.writeFloat(payload.damage());
            },
            buf -> new ActualDamagePayload(buf.readVarInt(), buf.readFloat()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ActualDamagePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> DamageIndicatorDamageTracker.record(payload.entityId(), payload.damage()));
    }
}
