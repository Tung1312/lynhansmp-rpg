package com.lynhansmp.rpg.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Vẽ các lớp "iron magic circle" dạng vòng tròn phẳng tại đúng các điểm player vừa đánh trúng
 * hitbox phụ, quay mặt về phía player/nguồn đánh. Hỗ trợ hiển thị nhiều khu vực cùng lúc.
 * Kích thước vòng tròn scale theo lượng damage gây ra (không theo kích thước hitbox).
 * Tạm thời dùng texture quả táo thay cho texture magic circle hoàn chỉnh.
 */
public final class MagicCircleOverlayRenderer {
    // TODO: thay bằng texture iron magic circle khi có.
    private static final ResourceLocation PLACEHOLDER_TEXTURE = ResourceLocation.withDefaultNamespace(
            "textures/item/apple.png");
    /** Đẩy nhẹ vòng tròn ra khỏi bề mặt model theo pháp tuyến để không z-fight. */
    private static final double SURFACE_OFFSET = 0.03D;

    // Công thức scale theo damage: radius = BASE_RADIUS + damage * RADIUS_PER_DAMAGE (có clamp).
    private static final double BASE_RADIUS = 0.12D;
    private static final double RADIUS_PER_DAMAGE = 0.05D;
    private static final double MIN_RADIUS = 0.18D;
    private static final double MAX_RADIUS = 1.1D;

    private MagicCircleOverlayRenderer() {
    }

    public static void render(Entity entity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource) {
        if (!(entity instanceof HitboxShieldTracker tracker)) {
            return;
        }

        for (int slot = 0; slot < HitboxShieldTracker.MAX_SHIELDS; slot++) {
            renderSlot(tracker, slot, partialTick, poseStack, bufferSource);
        }
    }

    private static void renderSlot(
            HitboxShieldTracker tracker,
            int slot,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource
    ) {
        int index = tracker.getShieldHitboxIndex(slot);
        int ticks = tracker.getShieldTicks(slot);
        Vector3f n = tracker.getShieldNormal(slot);
        Vector3f hp = tracker.getShieldHitOffset(slot);
        if (index < 0 || ticks <= 0 || n == null || hp == null) {
            return;
        }

        Vec3 normal = new Vec3(n.x, n.y, n.z);
        if (normal.lengthSqr() < 1.0E-6D) {
            normal = new Vec3(0.0D, 1.0D, 0.0D);
        } else {
            normal = normal.normalize();
        }
        Vec3 hitOffset = new Vec3(hp.x, hp.y, hp.z);

        // Bán kính scale theo lượng damage gây ra.
        double damage = Math.max(0.0D, tracker.getShieldDamage(slot));
        double radius = Math.max(MIN_RADIUS, Math.min(MAX_RADIUS, BASE_RADIUS + damage * RADIUS_PER_DAMAGE));

        // Hiện rõ ngay rồi mờ nhanh ở 4 tick cuối + nhịp đập nhẹ.
        float alpha = Math.min(1.0F, ticks / 4.0F)
                * (0.85F + 0.15F * (float) Math.sin((ticks + partialTick) * 0.9F + slot));
        float pulse = 1.0F + 0.12F * (float) Math.sin((ticks + partialTick) * 1.1F + slot);
        double r = radius * pulse;

        // Mặt phẳng vuông góc với hướng đánh, quay mặt về phía player.
        Vec3 upRef = Math.abs(normal.y) > 0.99D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = upRef.cross(normal).normalize();
        Vec3 up = normal.cross(right).normalize();

        Vec3 localCenter = hitOffset.add(normal.scale(SURFACE_OFFSET));

        Vec3 uVec = right.scale(r);
        Vec3 vVec = up.scale(r);
        Vec3 tl = uVec.scale(-1).add(vVec);
        Vec3 bl = uVec.scale(-1).subtract(vVec);
        Vec3 br = uVec.subtract(vVec);
        Vec3 tr = uVec.add(vVec);

        poseStack.pushPose();
        try {
            poseStack.translate(localCenter.x, localCenter.y, localCenter.z);
            var pose = poseStack.last();
            Matrix4f matrix = pose.pose();
            VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(PLACEHOLDER_TEXTURE));

            float nx = (float) normal.x;
            float ny = (float) normal.y;
            float nz = (float) normal.z;

            // Mặt trước (hướng về player).
            vertex(consumer, pose, matrix, tl, 0.0F, 0.0F, alpha, nx, ny, nz);
            vertex(consumer, pose, matrix, bl, 0.0F, 1.0F, alpha, nx, ny, nz);
            vertex(consumer, pose, matrix, br, 1.0F, 1.0F, alpha, nx, ny, nz);
            vertex(consumer, pose, matrix, tr, 1.0F, 0.0F, alpha, nx, ny, nz);

            // Mặt sau để nhìn từ phía đối diện vẫn thấy.
            vertex(consumer, pose, matrix, tr, 1.0F, 0.0F, alpha, -nx, -ny, -nz);
            vertex(consumer, pose, matrix, br, 1.0F, 1.0F, alpha, -nx, -ny, -nz);
            vertex(consumer, pose, matrix, bl, 0.0F, 1.0F, alpha, -nx, -ny, -nz);
            vertex(consumer, pose, matrix, tl, 0.0F, 0.0F, alpha, -nx, -ny, -nz);
        } finally {
            poseStack.popPose();
        }
    }

    private static void vertex(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            Matrix4f matrix,
            Vec3 p,
            float u,
            float v,
            float alpha,
            float nx,
            float ny,
            float nz
    ) {
        consumer.addVertex(matrix, (float) p.x, (float) p.y, (float) p.z)
                .setColor(1.0F, 1.0F, 1.0F, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, nx, ny, nz);
    }
}
