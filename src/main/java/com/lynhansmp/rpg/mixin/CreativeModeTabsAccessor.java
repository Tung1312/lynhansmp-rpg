package com.lynhansmp.rpg.mixin;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Allows rebuilding creative tabs after synced item definitions change. */
@Mixin(CreativeModeTabs.class)
public interface CreativeModeTabsAccessor {
    @Accessor("CACHED_PARAMETERS")
    static void lynhansmp$setCachedParameters(@Nullable CreativeModeTab.ItemDisplayParameters parameters) {
        throw new AssertionError();
    }
}
