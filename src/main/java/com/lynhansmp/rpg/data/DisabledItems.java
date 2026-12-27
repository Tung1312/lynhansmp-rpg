package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.tooltip.ItemDefinitionManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

/** Removes items disabled by their data definition from creative tabs, recipes, loot, pickups and inventories. */
public final class DisabledItems {
    private DisabledItems() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(EventPriority.LOWEST, DisabledItems::onBuildCreativeTab);
    }

    public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (!ItemDefinitionManager.hasDisabledItems()) return;
        for (ItemStack stack : new ArrayList<>(event.getParentEntries())) {
            if (ItemDefinitionManager.isDisabled(stack)) {
                event.remove(stack, net.minecraft.world.item.CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            }
        }
        for (ItemStack stack : new ArrayList<>(event.getSearchEntries())) {
            if (ItemDefinitionManager.isDisabled(stack)) {
                event.remove(stack, net.minecraft.world.item.CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            }
        }
    }

    public static boolean isDisabledRecipe(RecipeHolder<?> holder, HolderLookup.Provider registries) {
        if (holder == null || !ItemDefinitionManager.hasDisabledItems()) return false;
        try {
            Recipe<?> recipe = holder.value();
            if (ItemDefinitionManager.isDisabled(recipe.getResultItem(registries))) return true;
            NonNullList<Ingredient> ingredients = recipe.getIngredients();
            for (Ingredient ingredient : ingredients) {
                ItemStack[] options = ingredient.getItems();
                if (options.length == 0) continue;
                boolean anyEnabled = false;
                for (ItemStack option : options) {
                    if (!ItemDefinitionManager.isDisabled(option)) {
                        anyEnabled = true;
                        break;
                    }
                }
                if (!anyEnabled) return true;
            }
        } catch (RuntimeException ignored) {
            return false;
        }
        return false;
    }

    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!ItemDefinitionManager.hasDisabledItems()) return;
        if (!(event.getEntity() instanceof ItemEntity item)) return;
        if (!item.level().isClientSide() && ItemDefinitionManager.isDisabled(item.getItem())) {
            item.discard();
        }
    }

    public static void onItemPickup(ItemEntityPickupEvent.Pre event) {
        if (ItemDefinitionManager.isDisabled(event.getItemEntity().getItem())) {
            event.setCanPickup(TriState.FALSE);
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!ItemDefinitionManager.hasDisabledItems()) return;
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        Inventory inventory = player.getInventory();
        purge(inventory);
        purge(player.getEnderChestInventory());
        if (player.tickCount % 20 == 0 && ModList.get().isLoaded("curios")) {
            com.lynhansmp.rpg.compat.CuriosDisabledPurge.purge(player);
        }
    }

    private static void purge(Container container) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (ItemDefinitionManager.isDisabled(container.getItem(i))) {
                container.setItem(i, ItemStack.EMPTY);
            }
        }
    }

    @Nullable
    public static List<RecipeHolder<?>> filterRecipes(Collection<RecipeHolder<?>> holders,
                                                      HolderLookup.Provider registries) {
        if (!ItemDefinitionManager.hasDisabledItems() || holders.isEmpty()) return null;
        List<RecipeHolder<?>> filtered = new ArrayList<>(holders.size());
        boolean removed = false;
        for (RecipeHolder<?> holder : holders) {
            if (isDisabledRecipe(holder, registries)) {
                removed = true;
            } else {
                filtered.add(holder);
            }
        }
        return removed ? List.copyOf(filtered) : null;
    }
}
