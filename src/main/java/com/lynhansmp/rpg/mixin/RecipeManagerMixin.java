package com.lynhansmp.rpg.mixin;

import com.lynhansmp.rpg.data.DisabledItems;
import com.lynhansmp.rpg.tooltip.ItemDefinitionManager;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hides recipes whose result or all ingredient options are disabled items. */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @Shadow @Final private HolderLookup.Provider registries;
    @Shadow private Map<ResourceLocation, RecipeHolder<?>> byName;

    @Inject(method = "byType", at = @At("RETURN"), cancellable = true)
    private void lynhansmp$filterByType(RecipeType<?> type,
                                        CallbackInfoReturnable<Collection<RecipeHolder<?>>> cir) {
        List<RecipeHolder<?>> filtered = DisabledItems.filterRecipes(cir.getReturnValue(), registries);
        if (filtered != null) cir.setReturnValue(filtered);
    }

    @Inject(method = "byKeyTyped", at = @At("RETURN"), cancellable = true)
    private void lynhansmp$filterByKeyTyped(RecipeType<?> type, ResourceLocation id,
                                            CallbackInfoReturnable<RecipeHolder<?>> cir) {
        if (DisabledItems.isDisabledRecipe(cir.getReturnValue(), registries)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "byKey", at = @At("RETURN"), cancellable = true)
    private void lynhansmp$filterByKey(ResourceLocation id,
                                       CallbackInfoReturnable<Optional<RecipeHolder<?>>> cir) {
        if (cir.getReturnValue().isPresent()
                && DisabledItems.isDisabledRecipe(cir.getReturnValue().get(), registries)) {
            cir.setReturnValue(Optional.empty());
        }
    }

    @Inject(method = "getOrderedRecipes", at = @At("RETURN"), cancellable = true)
    private void lynhansmp$filterOrdered(CallbackInfoReturnable<Collection<RecipeHolder<?>>> cir) {
        List<RecipeHolder<?>> filtered = DisabledItems.filterRecipes(cir.getReturnValue(), registries);
        if (filtered != null) cir.setReturnValue(filtered);
    }

    @Inject(method = "getRecipes", at = @At("RETURN"), cancellable = true)
    private void lynhansmp$filterGetRecipes(CallbackInfoReturnable<Collection<RecipeHolder<?>>> cir) {
        List<RecipeHolder<?>> filtered = DisabledItems.filterRecipes(cir.getReturnValue(), registries);
        if (filtered != null) cir.setReturnValue(filtered);
    }

    @Inject(method = "getRecipeIds", at = @At("RETURN"), cancellable = true)
    private void lynhansmp$filterRecipeIds(CallbackInfoReturnable<Stream<ResourceLocation>> cir) {
        if (!ItemDefinitionManager.hasDisabledItems()) return;
        cir.setReturnValue(cir.getReturnValue().filter(id -> {
            RecipeHolder<?> holder = byName.get(id);
            return holder == null || !DisabledItems.isDisabledRecipe(holder, registries);
        }));
    }
}
