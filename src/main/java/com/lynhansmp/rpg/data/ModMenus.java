package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.menu.GemstoneStationMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, LynhanSmpRpg.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<GemstoneStationMenu>> GEMSTONE_STATION =
            MENUS.register("gemstone_station", () -> IMenuTypeExtension.create(GemstoneStationMenu::new));

    private ModMenus() {}
}
