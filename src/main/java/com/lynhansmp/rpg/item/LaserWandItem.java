package com.lynhansmp.rpg.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Item test VFX: giữ chuột phải để bắn tia laser liên tục từ mắt player theo hướng nhìn.
 * Damage server-side theo nhịp cố định khi tia chạm LivingEntity.
 */
public class LaserWandItem extends Item {
    /** Tầm bắn tối đa của tia (block). */
    public static final double RANGE = 64.0D;
    /** Damage mỗi nhịp (mỗi DAMAGE_INTERVAL ticks). */
    private static final float DAMAGE = 2.0F;
    /** Nhịp gây damage: 4 ticks = 5 lần/giây. */
    private static final int DAMAGE_INTERVAL = 4;
    /** Thời gian giữ chuột tối đa (giây phút, đủ dài để bắn liên tục). */
    private static final int USE_DURATION = 72000;

    public LaserWandItem(Properties properties) {
        super(properties);
    }

    /** Kiểm tra player có đang giữ chuột phải dùng Laser Wand không (dùng cho render beam). */
    public static boolean isFiring(Player player) {
        return player.isUsingItem() && player.getUseItem().getItem() instanceof LaserWandItem;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE_DURATION;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        // Chỉ gây damage ở server; beam phía client tự render mỗi frame theo hướng nhìn.
        if (level.isClientSide()) {
            return;
        }

        int ticksUsed = getUseDuration(stack, entity) - remainingUseDuration;
        if (ticksUsed <= 0 || ticksUsed % DAMAGE_INTERVAL != 0) {
            return;
        }

        Vec3 start = entity.getEyePosition();
        Vec3 end = start.add(entity.getLookAngle().scale(RANGE));

        // Chặn bởi block.
        BlockHitResult blockHit = level.clip(new ClipContext(
                start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getLocation();
        }

        // Entity gần nhất trên đường ngắm (ưu tiên nếu gần hơn block hit).
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                entity,
                start,
                end,
                new AABB(start, end).inflate(1.0D),
                e -> !e.isSpectator() && e.isPickable() && e != entity,
                RANGE * RANGE
        );
        if (entityHit != null) {
            if (entityHit.getEntity() instanceof LivingEntity living && living.isAlive()) {
                living.invulnerableTime = 0;
                living.hurt(level.damageSources().magic(), DAMAGE);
                living.invulnerableTime = 0;
            }
        }

        level.playSound(null, start.x, start.y, start.z, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.45F, 1.6F);
    }
}
