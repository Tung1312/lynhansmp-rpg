package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.LynhanSmpRpg;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LynhanSmpRpg.MOD_ID);

    public static final DeferredItem<BlockItem> GEMSTONE_STATION =
            ITEMS.registerSimpleBlockItem(ModBlocks.GEMSTONE_STATION);
    public static final DeferredItem<Item> GOLD_COIN =
            ITEMS.registerSimpleItem("gold_coin", new Item.Properties());
    public static final DeferredItem<Item> COIN_BAG =
            ITEMS.registerSimpleItem("coin_bag", new Item.Properties());
    public static final DeferredItem<Item> RARITY_UPGRADER =
            ITEMS.registerSimpleItem("rarity_upgrader", new Item.Properties());

    private ModItems() {}
}
