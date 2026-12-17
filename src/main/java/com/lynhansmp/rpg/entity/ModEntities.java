package com.lynhansmp.rpg.entity;

import com.lynhansmp.rpg.LynhanSmpRpg;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.item.Item;

/** Registry cho custom entity của mod. */
public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, LynhanSmpRpg.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, LynhanSmpRpg.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<TestDragonEntity>> TEST_DRAGON =
            ENTITIES.register("test_dragon", () -> EntityType.Builder
                    .of(TestDragonEntity::new, MobCategory.CREATURE)
                    .sized(0.7F, 0.7F)
                    .build("test_dragon"));

    public static final DeferredHolder<Item, DeferredSpawnEggItem> TEST_DRAGON_SPAWN_EGG =
            ITEMS.register("test_dragon_spawn_egg", () -> new DeferredSpawnEggItem(
                    TEST_DRAGON, 0x8b1a1a, 0xffb347, new Item.Properties()));

    public static final DeferredHolder<EntityType<?>, EntityType<VoidDragonEntity>> VOID_DRAGON =
            ENTITIES.register("void_dragon", () -> EntityType.Builder
                    .of(VoidDragonEntity::new, MobCategory.CREATURE)
                    .sized(1.0F, 1.0F)
                    .build("void_dragon"));

    public static final DeferredHolder<Item, DeferredSpawnEggItem> VOID_DRAGON_SPAWN_EGG =
            ITEMS.register("void_dragon_spawn_egg", () -> new DeferredSpawnEggItem(
                    VOID_DRAGON, 0x2d0b4e, 0x8e6bff, new Item.Properties()));

    private ModEntities() {}

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
    }
}
