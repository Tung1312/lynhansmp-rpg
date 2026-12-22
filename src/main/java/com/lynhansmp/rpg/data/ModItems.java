package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.LynhanSmpRpg;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LynhanSmpRpg.MOD_ID);

    public static final DeferredItem<Item> RARITY_UPGRADER =
            ITEMS.registerSimpleItem("rarity_upgrader", new Item.Properties());

    private ModItems() {}
}
