package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import top.theillusivec4.curios.common.network.client.CPacketOpenCurios;

/** Opens the Curios inventory screen (curio slots always shown) instead of the vanilla inventory. */
@EventBusSubscriber(modid = LynhanSmpRpg.MOD_ID, value = Dist.CLIENT)
public final class CuriosInventoryCompat {
    private CuriosInventoryCompat() {}

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (!ModList.get().isLoaded("curios")) return;
        Screen newScreen = event.getNewScreen();
        if (!(newScreen instanceof InventoryScreen)) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        if (minecraft.gameMode != null && minecraft.gameMode.hasInfiniteItems()) return;
        event.setCanceled(true);
        PacketDistributor.sendToServer(new CPacketOpenCurios(ItemStack.EMPTY));
    }
}
