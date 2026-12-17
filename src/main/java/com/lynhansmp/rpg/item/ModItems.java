package com.lynhansmp.rpg.item;

import com.lynhansmp.rpg.LynhanSmpRpg;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, LynhanSmpRpg.MOD_ID);

    public static final DeferredHolder<Item, LaserWandItem> LASER_WAND = ITEMS.register(
            "laser_wand",
            () -> new LaserWandItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE))
    );

    private ModItems() {}

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
