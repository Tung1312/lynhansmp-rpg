package com.lynhansmp.rpg.mixin;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets the stats tab temporarily hide the recipe book without saving that state. */
@Mixin(RecipeBookComponent.class)
public interface RecipeBookComponentAccessor {
    @Accessor("visible")
    void lynhansmp$setVisible(boolean visible);
}
