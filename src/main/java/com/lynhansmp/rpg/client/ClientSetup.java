package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.entity.ModEntities;
import com.lynhansmp.rpg.entity.TestDragonRenderer;
import com.lynhansmp.rpg.entity.VoidDragonRenderer;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = LynhanSmpRpg.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {
    public static final KeyMapping OPEN_DEBUG =
            new KeyMapping("key.lynhansmp_rpg.tooltip_debug", GLFW.GLFW_KEY_F8, "key.categories.lynhansmp_rpg");

    private ClientSetup() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.TEST_DRAGON.get(), TestDragonRenderer::new);
        event.registerEntityRenderer(ModEntities.VOID_DRAGON.get(), VoidDragonRenderer::new);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_DEBUG);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (OPEN_DEBUG.consumeClick()) {
            if (ModList.get().isLoaded("owo") && Minecraft.getInstance().player != null) {
                Minecraft.getInstance().setScreen(new TooltipDebugScreen());
            }
        }
    }

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new TooltipDataReloadListener());
    }

    @SubscribeEvent
    public static void registerTooltipFactories(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(LynhanTooltipBody.class, ClientLynhanTooltipBody::new);
    }
}
