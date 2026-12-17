package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.item.LaserWandItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Quản lý và render hiệu ứng tia laser liên tục khi đang giữ chuột phải Laser Wand. */
@EventBusSubscriber(modid = LynhanSmpRpg.MOD_ID, value = Dist.CLIENT)
public final class LaserBeamManager {
    private static final ResourceLocation BEAM_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            LynhanSmpRpg.MOD_ID, "textures/entity/laser_beam.png");
    private static final ResourceLocation FLASH_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            LynhanSmpRpg.MOD_ID, "textures/entity/laser_flash.png");
    private static final RenderType BEAM_RENDER_TYPE = RenderType.entityTranslucentEmissive(BEAM_TEXTURE);
    private static final RenderType FLASH_RENDER_TYPE = RenderType.entityTranslucentEmissive(FLASH_TEXTURE);

    private static final double OUTER_WIDTH = 0.24D;
    private static final double CORE_WIDTH = 0.09D;

    private LaserBeamManager() {}

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        PoseStack poseStack = event.getPoseStack();
        Vec3 cameraPos = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();

        boolean anyBeam = false;
        poseStack.pushPose();
        try {
            poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
            PoseStack.Pose pose = poseStack.last();
            Matrix4f matrix = pose.pose();

            for (Player player : minecraft.level.players()) {
                if (!LaserWandItem.isFiring(player)) {
                    continue;
                }
                Beam beam = buildBeam(minecraft.level, player, partialTick);
                if (beam == null) {
                    continue;
                }
                float age = player.getTicksUsingItem() + partialTick;
                renderBeam(beam, age, cameraPos, pose, matrix, buffers);
                anyBeam = true;
            }
        } finally {
            poseStack.popPose();
        }

        if (anyBeam) {
            buffers.endBatch(BEAM_RENDER_TYPE);
            buffers.endBatch(FLASH_RENDER_TYPE);
        }
    }

    /** Tính lại đầu/cuối tia mỗi frame từ hướng nhìn hiện tại của player. */
    private static Beam buildBeam(Level level, Player player, float partialTick) {
        Vec3 start = player.getEyePosition(partialTick);
        Vec3 look = player.getViewVector(partialTick);
        if (look.lengthSqr() < 1.0E-8D) {
            return null;
        }
        look = look.normalize();
        Vec3 end = start.add(look.scale(LaserWandItem.RANGE));

        // Chặn bởi block.
        BlockHitResult blockHit = level.clip(new ClipContext(
                start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getLocation();
        }

        // Entity gần nhất trên đường ngắm.
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                player,
                start,
                end,
                new AABB(start, end).inflate(1.0D),
                e -> !e.isSpectator() && e.isPickable() && e != player,
                LaserWandItem.RANGE * LaserWandItem.RANGE
        );
        if (entityHit != null) {
            end = entityHit.getLocation();
        }

        if (end.distanceToSqr(start) < 1.0E-6D) {
            return null;
        }
        return new Beam(start, end, player.getId() * 0.73F);
    }

    private static void renderBeam(
            Beam beam,
            float age,
            Vec3 cameraPos,
            PoseStack.Pose pose,
            Matrix4f matrix,
            MultiBufferSource buffers
    ) {
        Vec3 axis = beam.end.subtract(beam.start);
        double length = axis.length();
        if (length < 1.0E-4D) {
            return;
        }
        Vec3 dir = axis.scale(1.0D / length);

        // Bật lên nhanh trong 2 tick đầu, sau đó giữ full sáng.
        float fade = Math.min(1.0F, age / 2.0F);
        if (fade <= 0.001F) {
            return;
        }

        float flicker = 1.0F + 0.18F * (float) Math.sin(age * 1.7F + beam.seed);

        // Hướng vuông góc với tia và hướng nhìn -> ribbon luôn hướng về camera.
        Vec3 mid = beam.start.add(beam.end).scale(0.5D);
        Vec3 side = dir.cross(cameraPos.subtract(mid));
        if (side.lengthSqr() < 1.0E-6D) {
            side = dir.cross(new Vec3(0.0D, 1.0D, 0.0D));
        }
        if (side.lengthSqr() < 1.0E-6D) {
            side = new Vec3(1.0D, 0.0D, 0.0D);
        }
        side = side.normalize();
        Vec3 normal = dir.cross(side).normalize();

        float scroll = age * 0.65F + beam.seed;
        VertexConsumer consumer = buffers.getBuffer(BEAM_RENDER_TYPE);

        // Lớp glow ngoài màu xanh cyan.
        ribbon(
                consumer, pose, matrix,
                beam.start, beam.end, side, normal,
                OUTER_WIDTH * flicker * 0.5D,
                0.35F, 0.82F, 1.0F, fade * 0.75F,
                scroll, length
        );
        // Lớp lõi trắng sáng.
        ribbon(
                consumer, pose, matrix,
                beam.start, beam.end, side, normal,
                CORE_WIDTH * flicker * 0.5D,
                1.0F, 1.0F, 1.0F, fade,
                scroll * 1.5F, length
        );

        // Flash tại điểm cuối tia.
        float flashSize = (float) (0.35D + 0.15D * flicker);
        flash(
                buffers.getBuffer(FLASH_RENDER_TYPE), pose, matrix,
                beam.end, cameraPos,
                flashSize, 0.65F, 0.92F, 1.0F, fade,
                age
        );
    }

    private static void ribbon(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            Matrix4f matrix,
            Vec3 start,
            Vec3 end,
            Vec3 side,
            Vec3 normal,
            double halfWidth,
            float r,
            float g,
            float b,
            float alpha,
            float vScroll,
            double length
    ) {
        Vec3 offset = side.scale(halfWidth);
        Vec3 a = start.subtract(offset);
        Vec3 b0 = start.add(offset);
        Vec3 c = end.add(offset);
        Vec3 d = end.subtract(offset);

        float v0 = vScroll;
        float v1 = vScroll + (float) (length / 1.25D);
        float nx = (float) normal.x;
        float ny = (float) normal.y;
        float nz = (float) normal.z;

        vertex(consumer, pose, matrix, a, 0.0F, v0, r, g, b, alpha, nx, ny, nz);
        vertex(consumer, pose, matrix, b0, 1.0F, v0, r, g, b, alpha, nx, ny, nz);
        vertex(consumer, pose, matrix, c, 1.0F, v1, r, g, b, alpha, nx, ny, nz);
        vertex(consumer, pose, matrix, d, 0.0F, v1, r, g, b, alpha, nx, ny, nz);

        // Mặt sau để nhìn từ mọi hướng.
        vertex(consumer, pose, matrix, d, 0.0F, v1, r, g, b, alpha, -nx, -ny, -nz);
        vertex(consumer, pose, matrix, c, 1.0F, v1, r, g, b, alpha, -nx, -ny, -nz);
        vertex(consumer, pose, matrix, b0, 1.0F, v0, r, g, b, alpha, -nx, -ny, -nz);
        vertex(consumer, pose, matrix, a, 0.0F, v0, r, g, b, alpha, -nx, -ny, -nz);
    }

    private static void flash(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            Matrix4f matrix,
            Vec3 center,
            Vec3 cameraPos,
            float halfSize,
            float r,
            float g,
            float b,
            float alpha,
            float time
    ) {
        Vec3 toCam = cameraPos.subtract(center);
        if (toCam.lengthSqr() < 1.0E-6D) {
            return;
        }
        toCam = toCam.normalize();
        Vec3 upRef = Math.abs(toCam.y) > 0.99D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = upRef.cross(toCam).normalize();
        Vec3 up = toCam.cross(right).normalize();

        float size = halfSize * (1.0F + 0.15F * (float) Math.sin(time * 2.1F));
        Vec3 u = right.scale(size);
        Vec3 v = up.scale(size);
        Vec3 tl = center.subtract(u).add(v);
        Vec3 bl = center.subtract(u).subtract(v);
        Vec3 br = center.add(u).subtract(v);
        Vec3 tr = center.add(u).add(v);

        float nx = (float) toCam.x;
        float ny = (float) toCam.y;
        float nz = (float) toCam.z;

        vertex(consumer, pose, matrix, tl, 0.0F, 0.0F, r, g, b, alpha, nx, ny, nz);
        vertex(consumer, pose, matrix, bl, 0.0F, 1.0F, r, g, b, alpha, nx, ny, nz);
        vertex(consumer, pose, matrix, br, 1.0F, 1.0F, r, g, b, alpha, nx, ny, nz);
        vertex(consumer, pose, matrix, tr, 1.0F, 0.0F, r, g, b, alpha, nx, ny, nz);

        vertex(consumer, pose, matrix, tr, 1.0F, 0.0F, r, g, b, alpha, -nx, -ny, -nz);
        vertex(consumer, pose, matrix, br, 1.0F, 1.0F, r, g, b, alpha, -nx, -ny, -nz);
        vertex(consumer, pose, matrix, bl, 0.0F, 1.0F, r, g, b, alpha, -nx, -ny, -nz);
        vertex(consumer, pose, matrix, tl, 0.0F, 0.0F, r, g, b, alpha, -nx, -ny, -nz);
    }

    private static void vertex(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            Matrix4f matrix,
            Vec3 p,
            float u,
            float v,
            float r,
            float g,
            float b,
            float alpha,
            float nx,
            float ny,
            float nz
    ) {
        consumer.addVertex(matrix, (float) p.x, (float) p.y, (float) p.z)
                .setColor(r, g, b, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, nx, ny, nz);
    }

    private static final class Beam {
        final Vec3 start;
        final Vec3 end;
        final float seed;

        Beam(Vec3 start, Vec3 end, float seed) {
            this.start = start;
            this.end = end;
            this.seed = seed;
        }
    }
}
