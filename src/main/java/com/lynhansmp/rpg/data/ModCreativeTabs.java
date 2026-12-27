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
                        output.accept(ModItems.ROUGH_RUBY.get());
                        output.accept(ModItems.FLAWED_RUBY.get());
                        output.accept(ModItems.FINE_RUBY.get());
                        output.accept(ModItems.FLAWLESS_RUBY.get());
                        output.accept(ModItems.PERFECT_RUBY.get());
                        output.accept(ModItems.ROUGH_AMBER.get());
                        output.accept(ModItems.FLAWED_AMBER.get());
                        output.accept(ModItems.FINE_AMBER.get());
                        output.accept(ModItems.FLAWLESS_AMBER.get());
                        output.accept(ModItems.PERFECT_AMBER.get());
                        output.accept(ModItems.ROUGH_JADE.get());
                        output.accept(ModItems.FLAWED_JADE.get());
                        output.accept(ModItems.FINE_JADE.get());
                        output.accept(ModItems.FLAWLESS_JADE.get());
                        output.accept(ModItems.PERFECT_JADE.get());
                        output.accept(ModItems.ROUGH_JASPER.get());
                        output.accept(ModItems.FLAWED_JASPER.get());
                        output.accept(ModItems.FINE_JASPER.get());
                        output.accept(ModItems.FLAWLESS_JASPER.get());
                        output.accept(ModItems.PERFECT_JASPER.get());
                        output.accept(ModItems.ROUGH_ONYX.get());
                        output.accept(ModItems.FLAWED_ONYX.get());
                        output.accept(ModItems.FINE_ONYX.get());
                        output.accept(ModItems.FLAWLESS_ONYX.get());
                        output.accept(ModItems.PERFECT_ONYX.get());
                        output.accept(ModItems.ROUGH_OPAL.get());
                        output.accept(ModItems.FLAWED_OPAL.get());
                        output.accept(ModItems.FINE_OPAL.get());
                        output.accept(ModItems.FLAWLESS_OPAL.get());
                        output.accept(ModItems.PERFECT_OPAL.get());
                        output.accept(ModItems.ROUGH_TOPAZ.get());
                        output.accept(ModItems.FLAWED_TOPAZ.get());
                        output.accept(ModItems.FINE_TOPAZ.get());
                        output.accept(ModItems.FLAWLESS_TOPAZ.get());
                        output.accept(ModItems.PERFECT_TOPAZ.get());
                        output.accept(ModItems.ROUGH_AQUAMARINE.get());
                        output.accept(ModItems.FLAWED_AQUAMARINE.get());
                        output.accept(ModItems.FINE_AQUAMARINE.get());
                        output.accept(ModItems.FLAWLESS_AQUAMARINE.get());
                        output.accept(ModItems.PERFECT_AQUAMARINE.get());
                        output.accept(ModItems.ROUGH_PERIDOT.get());
                        output.accept(ModItems.FLAWED_PERIDOT.get());
                        output.accept(ModItems.FINE_PERIDOT.get());
                        output.accept(ModItems.FLAWLESS_PERIDOT.get());
                        output.accept(ModItems.PERFECT_PERIDOT.get());
                        output.accept(ModItems.ROUGH_SAPPHIRE.get());
                        output.accept(ModItems.FLAWED_SAPPHIRE.get());
                        output.accept(ModItems.FINE_SAPPHIRE.get());
                        output.accept(ModItems.FLAWLESS_SAPPHIRE.get());
                        output.accept(ModItems.PERFECT_SAPPHIRE.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}
