package com.lynhansmp.rpg;

import com.lynhansmp.rpg.compat.CompatLoader;
import com.lynhansmp.rpg.compat.ObscureTooltipEffects;
import com.lynhansmp.rpg.data.DefaultRarities;
import com.lynhansmp.rpg.data.ModDataComponents;
import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import org.slf4j.Logger;

@Mod(LynhanSmpRpg.MOD_ID)
public final class LynhanSmpRpg {
    public static final String MOD_ID = "lynhansmp_rpg";
    public static final Logger LOG = LogUtils.getLogger();

    public LynhanSmpRpg(IEventBus modBus) {
        ModDataComponents.DATA_COMPONENTS.register(modBus);
        if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("obscure_tooltips")) {
            ObscureTooltipEffects.register(modBus);
        }
        modBus.addListener(this::modifyDefaultComponents);
        modBus.addListener(this::commonSetup);
    }

    private void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        DefaultRarities.register(event);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // enqueueWork: FMLCommonSetupEvent fires off-thread, compat setup must not.
        event.enqueueWork(CompatLoader::load);
    }
}
