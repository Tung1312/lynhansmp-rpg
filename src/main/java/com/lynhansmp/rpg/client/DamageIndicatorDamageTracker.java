package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.LivingEntity;

/** Tracks actual attack damage from server packets and creates the Immersive Damage Indicator. */
public final class DamageIndicatorDamageTracker {
    private static final long TTL_MS = 2000L;
    private static final Map<Integer, PendingDamage> PENDING = new ConcurrentHashMap<>();
    private static boolean reflectionFailed;
    private static Constructor<?> indicatorConstructor;
    private static Method addIndicatorMethod;

    private DamageIndicatorDamageTracker() {}

    public static void record(int entityId, float damage) {
        if (!Float.isFinite(damage) || damage <= 0.0F) return;
        PENDING.put(entityId, new PendingDamage(damage, System.currentTimeMillis() + TTL_MS));
    }

    public static float consume(int entityId, float fallback) {
        PendingDamage pending = PENDING.remove(entityId);
        if (pending == null || System.currentTimeMillis() > pending.expiresAt()) return fallback;
        return pending.damage();
    }

    public static void addIndicator(LivingEntity entity, float damage, float swing) {
        if (reflectionFailed || !Float.isFinite(damage) || damage <= 0.0F) return;
        try {
            if (indicatorConstructor == null) {
                Class<?> indicatorClass = Class.forName("toni.immersivedamageindicators.indicator.DamageIndicator");
                indicatorConstructor = indicatorClass.getConstructor(
                        double.class, double.class, double.class, float.class, float.class);
                Class<?> managerClass = Class.forName("toni.immersivedamageindicators.indicator.DamageIndicators");
                addIndicatorMethod = managerClass.getMethod("add", indicatorClass);
            }
            Object indicator = indicatorConstructor.newInstance(
                    entity.getX(), entity.getY(), entity.getZ(), damage, swing);
            addIndicatorMethod.invoke(null, indicator);
        } catch (Throwable t) {
            reflectionFailed = true;
            LynhanSmpRpg.LOG.error("Immersive Damage Indicators bridge failed", t);
        }
    }

    private record PendingDamage(float damage, long expiresAt) {}
}
