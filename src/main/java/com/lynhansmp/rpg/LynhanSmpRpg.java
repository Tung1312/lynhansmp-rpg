package com.lynhansmp.rpg;

import com.lynhansmp.rpg.compat.CompatLoader;
import com.lynhansmp.rpg.compat.ObscureTooltipEffects;
import com.lynhansmp.rpg.data.DefaultRarities;
import com.lynhansmp.rpg.data.ModDataComponents;
import com.lynhansmp.rpg.entity.ModEntities;
import com.lynhansmp.rpg.entity.TestDragonEntity;
import com.lynhansmp.rpg.entity.VoidDragonEntity;
import com.lynhansmp.rpg.item.ModItems;
import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.minecraft.world.item.CreativeModeTabs;
import org.slf4j.Logger;

@Mod(LynhanSmpRpg.MOD_ID)
public final class LynhanSmpRpg {
    public static final String MOD_ID = "lynhansmp_rpg";
    public static final Logger LOG = LogUtils.getLogger();

    public LynhanSmpRpg(IEventBus modBus) {
        ModDataComponents.DATA_COMPONENTS.register(modBus);
        ModItems.register(modBus);
        ModEntities.register(modBus);
        if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("obscure_tooltips")) {
            ObscureTooltipEffects.register(modBus);
        }
        modBus.addListener(this::modifyDefaultComponents);
        modBus.addListener(this::registerAttributes);
        modBus.addListener(this::addCreative);
        modBus.addListener(this::commonSetup);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.LASER_WAND.get());
        }
    }

    private void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        DefaultRarities.register(event);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.TEST_DRAGON.get(), TestDragonEntity.createAttributes().build());
        event.put(ModEntities.VOID_DRAGON.get(), VoidDragonEntity.createAttributes().build());
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // enqueueWork: FMLCommonSetupEvent fires off-thread, compat setup must not.
        event.enqueueWork(CompatLoader::load);
    }
}
