package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.data.ClassItemRestrictions;
import com.lynhansmp.rpg.tooltip.ItemDefinitionManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Blocks Iron's Artifice reloading when the held gun is not allowed for the player's class. */
@Mixin(targets = "io.redspace.irons_artifice.network.packets.ServerboundReloadGunPacket", remap = false)
public abstract class ServerboundReloadGunPacketMixin {
    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, remap = false)
    private static void lynhansmp$blockRestrictedReload(@Coerce Object packet, IPayloadContext context,
                                                       CallbackInfo ci) {
        if (context.player() instanceof ServerPlayer player
                && ItemDefinitionManager.hasClassRestrictions()
                && !ItemDefinitionManager.isAllowedForPlayer(player.getMainHandItem(), player)) {
            ClassItemRestrictions.notifyRestricted(player);
            ci.cancel();
        }
    }
}
