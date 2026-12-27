package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.LynhanSmpRpg;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LynhanSmpRpg.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> RPG =
            CREATIVE_MODE_TABS.register("rpg", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.lynhansmp_rpg"))
                    .icon(() -> new ItemStack(ModItems.RARITY_UPGRADER.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.GEMSTONE_STATION.get());
                        output.accept(ModItems.GOLD_COIN.get());
                        output.accept(ModItems.COIN_BAG.get());
                        output.accept(ModItems.RARITY_UPGRADER.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}
