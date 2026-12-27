package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.data.ModMenus;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = LynhanSmpRpg.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {
    public static final KeyMapping OPEN_DEBUG =
            new KeyMapping("key.lynhansmp_rpg.tooltip_debug", GLFW.GLFW_KEY_F8, "key.categories.lynhansmp_rpg");

    private ClientSetup() {}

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
    public static void onClientSetup(FMLClientSetupEvent event) {
        if (!ModList.get().isLoaded("curios") || !ModList.get().isLoaded("irons_artifice")) return;
        event.enqueueWork(() -> {
            for (String id : new String[]{"cowboy_hat", "tricorne"}) {
                Item hat = BuiltInRegistries.ITEM.get(
                        ResourceLocation.fromNamespaceAndPath("irons_artifice", id));
                if (hat != Items.AIR) {
                    CuriosRendererRegistry.register(hat, CowboyHatCurioRenderer::new);
                }
            }
        });
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.GEMSTONE_STATION.get(), GemstoneStationScreen::new);
    }

    @SubscribeEvent
    public static void registerTooltipFactories(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(LynhanTooltipBody.class, ClientLynhanTooltipBody::new);
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.ARMOR_LEVEL,
                ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "health_bar"),
                HealthBarOverlay.instance);
        event.registerAbove(VanillaGuiLayers.AIR_LEVEL,
                ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "food_air_bar"),
                FoodAirOverlay.instance);
        event.registerAbove(VanillaGuiLayers.AIR_LEVEL,
                ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "class_restricted_overlay"),
                ClassRestrictedOverlay.instance);
        event.wrapLayer(VanillaGuiLayers.SELECTED_ITEM_NAME, layer -> (graphics, partialTick) -> {
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, -16.0F, 0.0F);
            layer.render(graphics, partialTick);
            graphics.pose().popPose();
        });
    }

    @SubscribeEvent
    public static void hideVanillaHealthAndHunger(RenderGuiLayerEvent.Pre event) {
        if (VanillaGuiLayers.PLAYER_HEALTH.equals(event.getName())
                || VanillaGuiLayers.ARMOR_LEVEL.equals(event.getName())) {
            event.setCanceled(true);
        } else if (VanillaGuiLayers.FOOD_LEVEL.equals(event.getName())) {
            event.setCanceled(true);
            // Preserve the food row's height so Iron's Hunger-anchored mana bar stays level with our health bar.
            Minecraft.getInstance().gui.rightHeight += 10;
        } else if (VanillaGuiLayers.AIR_LEVEL.equals(event.getName())) {
            event.setCanceled(true);
        }
    }
}
