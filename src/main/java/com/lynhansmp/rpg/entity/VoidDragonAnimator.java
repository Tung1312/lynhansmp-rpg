package com.lynhansmp.rpg.entity;

import com.lynhansmp.rpg.LynhanSmpRpg;
import mod.azure.azurelib.common.animation.AzAnimatorConfig;
import mod.azure.azurelib.common.animation.controller.AzAnimationController;
import mod.azure.azurelib.common.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.common.animation.impl.AzEntityAnimator;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/** AzureLib animator cho void dragon test entity. */
public final class VoidDragonAnimator extends AzEntityAnimator<VoidDragonEntity> {
    private static final ResourceLocation ANIMATIONS = ResourceLocation.fromNamespaceAndPath(
            LynhanSmpRpg.MOD_ID, "animations/entity/void_dragon.animation.json");

    public VoidDragonAnimator() {
        super(AzAnimatorConfig.defaultConfig());
    }

    @Override
    public void registerControllers(AzAnimationControllerContainer<VoidDragonEntity> container) {
        container.add(AzAnimationController.builder(this, "base_controller")
                .setTransitionLength(0)
                .build());
    }

    @Override
    public @NotNull ResourceLocation getAnimationLocation(VoidDragonEntity animatable) {
        return ANIMATIONS;
    }
}
