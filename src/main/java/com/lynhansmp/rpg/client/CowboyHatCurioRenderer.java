package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.lang.reflect.Method;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Renders Iron's Artifice hats' Geckolib models while equipped in the Curios head slot. */
public final class CowboyHatCurioRenderer implements ICurioRenderer {
    private static Method providerOf;
    private static Method getGeoArmorRenderer;
    private static Method copyPropertiesTo;
    private static Method prepForRender;
    private static Method renderToBuffer;
    private static boolean reflectionFailed;

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slotContext,
            PoseStack poseStack, RenderLayerParent<T, M> renderLayerParent, MultiBufferSource buffer, int light,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float headYaw, float headPitch) {
        if (!"head".equals(slotContext.identifier()) || reflectionFailed) return;
        if (!(renderLayerParent.getModel() instanceof HumanoidModel<?> parentModel)) return;
        LivingEntity entity = slotContext.entity();
        try {
            ensureReflection();
            Object provider = providerOf.invoke(null, stack.getItem());
            if (provider == null) return;
            Object geo = getGeoArmorRenderer.invoke(provider, entity, stack, EquipmentSlot.HEAD, parentModel);
            if (!(geo instanceof HumanoidModel<?> geoModel)) return;
            prepForRender.invoke(geo, entity, stack, EquipmentSlot.HEAD, parentModel, buffer,
                    partialTicks, limbSwing, limbSwingAmount, headYaw, headPitch);
            copyPropertiesTo.invoke(parentModel, geoModel);
            renderToBuffer.invoke(geo, poseStack, null, light, OverlayTexture.NO_OVERLAY, -1);
        } catch (Throwable t) {
            reflectionFailed = true;
            LynhanSmpRpg.LOG.error("Curios hat renderer failed", t);
        }
    }

    private static void ensureReflection() throws ReflectiveOperationException {
        if (providerOf != null) return;
        Class<?> providerClass = Class.forName("software.bernie.geckolib.animatable.client.GeoRenderProvider");
        providerOf = providerClass.getMethod("of", Item.class);
        getGeoArmorRenderer = providerClass.getMethod("getGeoArmorRenderer",
                LivingEntity.class, ItemStack.class, EquipmentSlot.class, HumanoidModel.class);
        copyPropertiesTo = HumanoidModel.class.getMethod("copyPropertiesTo", HumanoidModel.class);
        Class<?> rendererClass = Class.forName("software.bernie.geckolib.renderer.GeoArmorRenderer");
        prepForRender = rendererClass.getMethod("prepForRender",
                Entity.class, ItemStack.class, EquipmentSlot.class, HumanoidModel.class, MultiBufferSource.class,
                float.class, float.class, float.class, float.class, float.class);
        renderToBuffer = rendererClass.getMethod("renderToBuffer",
                PoseStack.class, VertexConsumer.class, int.class, int.class, int.class);
    }
}
