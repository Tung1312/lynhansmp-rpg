package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.client.DamageIndicatorDamageTracker;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces the indicator amount with the real attack damage reported by the server. */
@Mixin(targets = "toni.immersivedamageindicators.indicator.DamageIndicators", remap = false)
public abstract class DamageIndicatorsMixin {
    @Shadow @Final private static Map<LivingEntity, Float> LAST_HEALTH;
    @Shadow private static float lastSwing;

    @Inject(method = "afterTick", at = @At("HEAD"), cancellable = true, remap = false)
    private static void lynhansmp$useActualDamage(LivingEntity entity, CallbackInfo ci) {
        ci.cancel();
        float newHealth = entity.getHealth();
        Float oldHealth = LAST_HEALTH.put(entity, newHealth);
        if (oldHealth == null || oldHealth <= newHealth) return;
        DamageSource source = entity.getLastDamageSource();
        LocalPlayer player = Minecraft.getInstance().player;
        if (source == null || player == null || source.getEntity() != player) return;
        float deducted = oldHealth - newHealth;
        float amount = DamageIndicatorDamageTracker.consume(entity.getId(), deducted);
        if (!Float.isFinite(amount) || amount <= 0.0F) amount = deducted;
        DamageIndicatorDamageTracker.addIndicator(entity, amount, lastSwing);
    }
}
