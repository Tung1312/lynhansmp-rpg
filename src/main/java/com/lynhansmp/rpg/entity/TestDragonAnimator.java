package com.lynhansmp.rpg.entity;

import com.lynhansmp.rpg.LynhanSmpRpg;
import mod.azure.azurelib.common.animation.AzAnimatorConfig;
import mod.azure.azurelib.common.animation.controller.AzAnimationController;
import mod.azure.azurelib.common.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.common.animation.impl.AzEntityAnimator;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/** AzureLib animator cho test dragon. */
public final class TestDragonAnimator extends AzEntityAnimator<TestDragonEntity> {
    private static final ResourceLocation ANIMATIONS = ResourceLocation.fromNamespaceAndPath(
            LynhanSmpRpg.MOD_ID, "animations/entity/test_dragon.animation.json");

    public TestDragonAnimator() {
        super(AzAnimatorConfig.defaultConfig());
    }

    @Override
    public void registerControllers(AzAnimationControllerContainer<TestDragonEntity> container) {
        container.add(AzAnimationController.builder(this, "base_controller")
                .setTransitionLength(5)
                .build());
    }

    @Override
    public @NotNull ResourceLocation getAnimationLocation(TestDragonEntity animatable) {
        return ANIMATIONS;
    }
}
