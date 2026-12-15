package com.lynhansmp.rpg.compat;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.client.effect.MotesEffect;
import com.lynhansmp.rpg.client.effect.OrbitEffect;
import com.mojang.serialization.MapCodec;
import dev.obscuria.tooltips.client.registry.TooltipRegistries;
import dev.obscuria.tooltips.client.tooltip.element.effect.TooltipEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registers mod-specific effect types into Obscure Tooltips' effect registry. */
public final class ObscureTooltipEffects {
    private ObscureTooltipEffects() {}

    public static void register(IEventBus modBus) {
        DeferredRegister<MapCodec<? extends TooltipEffect>> effects =
                DeferredRegister.create(TooltipRegistries.TOOLTIP_EFFECT_TYPE.key(), LynhanSmpRpg.MOD_ID);
        effects.register("motes", () -> MotesEffect.CODEC);
        effects.register("orbit", () -> OrbitEffect.CODEC);
        effects.register(modBus);
    }
}
