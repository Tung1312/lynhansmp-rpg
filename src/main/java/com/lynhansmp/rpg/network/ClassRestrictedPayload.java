package com.lynhansmp.rpg.network;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.client.ClassRestrictedOverlay;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server-to-client notification shown when a class-restricted item use is blocked. */
public record ClassRestrictedPayload() implements CustomPacketPayload {
    public static final ClassRestrictedPayload INSTANCE = new ClassRestrictedPayload();
    public static final Type<ClassRestrictedPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "class_restricted"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClassRestrictedPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClassRestrictedPayload payload, IPayloadContext context) {
        context.enqueueWork(ClassRestrictedOverlay::show);
    }
}
