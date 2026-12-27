package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.LynhanSmpRpg;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModTags {
    public static final class Items {
        /** Items accepted by Gemstone Station gem slots. */
        public static final TagKey<Item> GEMSTONES = TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "gemstones"));

        private Items() {}
    }

    private ModTags() {}
}
