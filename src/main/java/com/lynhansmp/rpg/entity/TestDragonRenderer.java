package com.lynhansmp.rpg.entity;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.mojang.blaze3d.vertex.PoseStack;
import mod.azure.azurelib.common.render.entity.AzEntityRenderer;
import mod.azure.azurelib.common.render.entity.AzEntityRendererConfig;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/** Renderer AzureLib cho test dragon. */
public final class TestDragonRenderer extends AzEntityRenderer<TestDragonEntity> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(
            LynhanSmpRpg.MOD_ID, "geo/entity/test_dragon.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            LynhanSmpRpg.MOD_ID, "textures/entity/test_dragon.png");

    public TestDragonRenderer(EntityRendererProvider.Context context) {
        super(AzEntityRendererConfig.<TestDragonEntity>builder(MODEL, TEXTURE)
                .setAnimatorProvider(TestDragonAnimator::new)
                .setRenderType(RenderType.entityCutoutNoCull(TEXTURE))
                .setDeathMaxRotation(0.0F)
                .setShadowRadius(1.0F)
                .build(), context);
    }

    @Override
    public void render(
            @NotNull TestDragonEntity entity,
            float entityYaw,
            float partialTick,
            @NotNull PoseStack poseStack,
            @NotNull MultiBufferSource bufferSource,
            int packedLight
    ) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        MagicCircleOverlayRenderer.render(entity, partialTick, poseStack, bufferSource);
    }
}
