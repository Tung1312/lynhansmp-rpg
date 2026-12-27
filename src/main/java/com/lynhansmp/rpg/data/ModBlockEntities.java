package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.block.GemstoneStationBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, LynhanSmpRpg.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GemstoneStationBlockEntity>> GEMSTONE_STATION =
            BLOCK_ENTITIES.register("gemstone_station", () -> BlockEntityType.Builder.of(
                    GemstoneStationBlockEntity::new, ModBlocks.GEMSTONE_STATION.get()).build(null));

    private ModBlockEntities() {}
}
