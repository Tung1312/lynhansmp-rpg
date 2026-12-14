package com.lynhansmp.rpg;

import com.lynhansmp.rpg.compat.CompatLoader;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(LynhanSmpRpg.MOD_ID)
public final class LynhanSmpRpg {
    public static final String MOD_ID = "lynhansmp_rpg";
    public static final Logger LOG = LogUtils.getLogger();

    public LynhanSmpRpg(IEventBus modBus) {
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // enqueueWork: FMLCommonSetupEvent fires off-thread, compat setup must not.
        event.enqueueWork(CompatLoader::load);
    }
}
