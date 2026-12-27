package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.block.GemstoneStationBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(LynhanSmpRpg.MOD_ID);

    public static final DeferredBlock<GemstoneStationBlock> GEMSTONE_STATION = BLOCKS.registerBlock(
            "gemstone_station",
            GemstoneStationBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F)
                    .sound(SoundType.WOOD));

    private ModBlocks() {}
}
