package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, LynhanSmpRpg.MOD_ID);

    /** Per-instance rarity badge id, e.g. "uncommon". Modifiers can change this on a stack. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> RARITY =
            DATA_COMPONENTS.registerComponentType("rarity", builder -> builder
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** True once a stack has been upgraded by a Rarity Upgrader; prevents a second upgrade. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> RARITY_UPGRADED =
            DATA_COMPONENTS.registerComponentType("rarity_upgraded", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    private ModDataComponents() {}
}
