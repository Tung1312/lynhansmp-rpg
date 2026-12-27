package com.lynhansmp.rpg;

import com.lynhansmp.rpg.compat.CataclysmRingCompat;
import com.lynhansmp.rpg.compat.CompatLoader;
import com.lynhansmp.rpg.compat.CuriosClassRestrictions;
import com.lynhansmp.rpg.compat.CuriosCowboyHatCompat;
import com.lynhansmp.rpg.compat.IronsArtificeCompat;
import com.lynhansmp.rpg.compat.IronsSpellbooksArmorCompat;
import com.lynhansmp.rpg.compat.ObscureTooltipEffects;
import com.lynhansmp.rpg.command.RpgCommands;
import com.lynhansmp.rpg.data.ModAttachments;
import com.lynhansmp.rpg.data.ClassItemRestrictions;
import com.lynhansmp.rpg.data.CoinDeathEvents;
import com.lynhansmp.rpg.data.CoinPickupEvents;
import com.lynhansmp.rpg.data.ActualDamageEvents;
import com.lynhansmp.rpg.data.DisabledItems;
import com.lynhansmp.rpg.data.ModBlockEntities;
import com.lynhansmp.rpg.data.ModBlocks;
import com.lynhansmp.rpg.data.ModCreativeTabs;
import com.lynhansmp.rpg.data.ModMenus;
import com.lynhansmp.rpg.data.ModDataComponents;
import com.lynhansmp.rpg.data.ModItems;
import com.lynhansmp.rpg.data.RpgDataReloadListener;
import com.lynhansmp.rpg.data.RpgDataSync;
import com.lynhansmp.rpg.network.ActualDamagePayload;
import com.lynhansmp.rpg.network.ClassRestrictedPayload;
import com.lynhansmp.rpg.network.RpgDataSyncPayload;
import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

@Mod(LynhanSmpRpg.MOD_ID)
public final class LynhanSmpRpg {
    public static final String MOD_ID = "lynhansmp_rpg";
    public static final int INVENTORY_PANEL_TOP_EXTENSION = 39;
    public static final Logger LOG = LogUtils.getLogger();

    public LynhanSmpRpg(IEventBus modBus) {
        ModDataComponents.DATA_COMPONENTS.register(modBus);
        ModAttachments.ATTACHMENT_TYPES.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modBus);
        if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("obscure_tooltips")) {
            ObscureTooltipEffects.register(modBus);
        }
        if (ModList.get().isLoaded("curios") && ModList.get().isLoaded("cataclysm")) {
            CataclysmRingCompat.register();
        }
        if (ModList.get().isLoaded("irons_spellbooks")) IronsSpellbooksArmorCompat.register();
        ClassItemRestrictions.register();
        if (ModList.get().isLoaded("curios")) {
            CuriosClassRestrictions.register();
        }
        if (ModList.get().isLoaded("irons_artifice")) {
            IronsArtificeCompat.register();
            if (ModList.get().isLoaded("curios")) {
                CuriosCowboyHatCompat.register();
            }
        }
        modBus.addListener(this::registerPayloads);
        modBus.addListener(this::commonSetup);
        DisabledItems.register(modBus);
        NeoForge.EVENT_BUS.addListener(RpgDataReloadListener::register);
        NeoForge.EVENT_BUS.addListener(RpgDataSync::onDatapackSync);
        NeoForge.EVENT_BUS.addListener(CoinPickupEvents::onItemPickup);
        NeoForge.EVENT_BUS.addListener(CoinDeathEvents::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(DisabledItems::onEntityTick);
        NeoForge.EVENT_BUS.addListener(DisabledItems::onItemPickup);
        NeoForge.EVENT_BUS.addListener(DisabledItems::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(RpgCommands::register);
        NeoForge.EVENT_BUS.addListener(ActualDamageEvents::onLivingDamagePre);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(RpgDataSyncPayload.TYPE, RpgDataSyncPayload.STREAM_CODEC,
                RpgDataSyncPayload::handle);
        event.registrar("1").playToClient(ClassRestrictedPayload.TYPE, ClassRestrictedPayload.STREAM_CODEC, ClassRestrictedPayload::handle);
        event.registrar("1").playToClient(ActualDamagePayload.TYPE, ActualDamagePayload.STREAM_CODEC, ActualDamagePayload::handle);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // enqueueWork: FMLCommonSetupEvent fires off-thread, compat setup must not.
        event.enqueueWork(CompatLoader::load);
    }
}
