package com.lynhansmp.rpg.entity;

import mod.azure.azurelib.common.hitbox.AzHitboxHit;
import mod.azure.azurelib.common.hitbox.AzHitboxHolder;
import mod.azure.azurelib.common.hitbox.AzHitboxSet;
import mod.azure.azurelib.common.hitbox.AzHitboxes;
import mod.azure.azurelib.common.util.MoveAnalysis;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

/** Entity test đứng yên để quan sát model void dragon. */
public class VoidDragonEntity extends PathfinderMob implements AzHitboxHolder, HitboxShieldTracker {
    private static final int MAX_SHIELDS = HitboxShieldTracker.MAX_SHIELDS;

    // Hitbox phụ theo bone đã thêm trong model.
    private static final AzHitboxSet HITBOXES = AzHitboxSet.builder()
            .add("hibox_front_claws.L")
            .add("hitbox_front_claws.L")
            .add("hitbox_front_upper.l")
            .add("hitbox_front_leg_sholder.l")
            .add("hitbox_front_paw.r")
            .add("hitbox_front_paw.r2")
            .add("hitbox_front_upper.r")
            .add("hitbox_front_leg_sholder.l_2", "hitbox_front_leg_sholder.l", h -> h)
            .add("hitbox_front_leg.r")
            .add("hitbox_back_foot.l")
            .add("hitbox_back_foot.l2")
            .add("hitbox_back_thigh.l")
            .add("hitbox_back_leg.l")
            .add("hitbox_back_foot.r")
            .add("hitbox_back_foot.r2")
            .add("hitbox_back_thigh.r")
            .add("hitbox_back_leg.r")
            .add("hitbox_hips")
            .add("hitbox_chest2")
            .add("hitbox_chest")
            .add("hitbox_spie2")
            .add("hitbox_tail5")
            .add("hitbox_tail4")
            .add("hitbox_tail3")
            .add("hitbox_tail2")
            .add("hitbox_tail")
            .add("hitbox_tail6")
            .add("hitbox_tail_last")
            .add("hitbox_neck")
            .add("hitbox_neck2")
            .add("hitbox_neck3")
            .add("hitbox_head")
            .add("hitbox_head2")
            .add("hitbox_jaw")
            .add("hitbox_sung_phai")
            .add("hitbox_sung_phai3")
            .add("hitbox_sung_phai2")
            .add("hitbox_sung_trai3")
            .add("hitbox_sung_trai2")
            .add("hitbox_sung_trai")
            .add("hitbox_sung_giua2")
            .add("hitbox_sung_giua")
            .keepEntityBox(true)
            // Model rất lớn: giữ pose lâu + nới giới hạn để hitbox phụ xa entity không bị stale/clamp.
            .poseTimeout(200)
            .reportInterval(1)
            .maxReach(24f)
            .maxHalfExtent(16f)
            .build();

    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Integer>[] SHIELD_INDEX = new EntityDataAccessor[MAX_SHIELDS];
    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Integer>[] SHIELD_TICKS = new EntityDataAccessor[MAX_SHIELDS];
    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Vector3f>[] SHIELD_OFFSET = new EntityDataAccessor[MAX_SHIELDS];
    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Vector3f>[] SHIELD_NORMAL = new EntityDataAccessor[MAX_SHIELDS];
    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Float>[] SHIELD_DAMAGE = new EntityDataAccessor[MAX_SHIELDS];

    static {
        for (int i = 0; i < MAX_SHIELDS; i++) {
            SHIELD_INDEX[i] = SynchedEntityData.defineId(VoidDragonEntity.class, EntityDataSerializers.INT);
            SHIELD_TICKS[i] = SynchedEntityData.defineId(VoidDragonEntity.class, EntityDataSerializers.INT);
            SHIELD_OFFSET[i] = SynchedEntityData.defineId(VoidDragonEntity.class, EntityDataSerializers.VECTOR3);
            SHIELD_NORMAL[i] = SynchedEntityData.defineId(VoidDragonEntity.class, EntityDataSerializers.VECTOR3);
            SHIELD_DAMAGE[i] = SynchedEntityData.defineId(VoidDragonEntity.class, EntityDataSerializers.FLOAT);
        }
    }

    private final MoveAnalysis moveAnalysis = new MoveAnalysis(this);
    private VoidDragonAnimationDispatcher dispatcher;
    private int lastHitboxSetTick = -100;

    public VoidDragonEntity(EntityType<? extends VoidDragonEntity> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        for (int i = 0; i < MAX_SHIELDS; i++) {
            builder.define(SHIELD_INDEX[i], -1);
            builder.define(SHIELD_TICKS[i], 0);
            builder.define(SHIELD_OFFSET[i], new Vector3f());
            builder.define(SHIELD_NORMAL[i], new Vector3f(0.0F, 1.0F, 0.0F));
            builder.define(SHIELD_DAMAGE[i], 0.0F);
        }
    }

    @Override
    public AzHitboxSet getHitboxSet() {
        return HITBOXES;
    }

    private void clearShields() {
        for (int i = 0; i < MAX_SHIELDS; i++) {
            this.entityData.set(SHIELD_INDEX[i], -1);
            this.entityData.set(SHIELD_TICKS[i], 0);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!this.level().isClientSide() && result && this.lastHitboxSetTick != this.tickCount) {
            // Damage không đến từ hitbox phụ (vd explosion) -> tắt các magic circle cũ.
            this.clearShields();
        }
        return result;
    }

    @Override
    public void onHitboxDamaged(AzHitboxHit hit, DamageSource source, float amount) {
        if (this.level().isClientSide()) {
            return;
        }

        Vec3 hitLoc = hit.location();
        Vec3 offset = hitLoc.subtract(this.position());
        Entity attacker = source.getEntity() != null ? source.getEntity() : source.getDirectEntity();
        Vec3 dir = attacker != null ? attacker.getEyePosition().subtract(hitLoc) : null;
        if (dir == null || dir.lengthSqr() < 1.0E-6D) {
            dir = new Vec3(0.0D, 1.0D, 0.0D);
        } else {
            dir = dir.normalize();
        }
        Vector3f offsetF = new Vector3f((float) offset.x, (float) offset.y, (float) offset.z);
        Vector3f normalF = new Vector3f((float) dir.x, (float) dir.y, (float) dir.z);

        // Chọn slot: ưu tiên slot đang hiện cùng hitbox (refresh), rồi tới slot trống,
        // nếu đầy hết thì ghi đè slot sắp hết thời gian nhất.
        int targetSlot = -1;
        int minTicks = Integer.MAX_VALUE;
        for (int i = 0; i < MAX_SHIELDS; i++) {
            int slotIndex = this.entityData.get(SHIELD_INDEX[i]);
            int slotTicks = this.entityData.get(SHIELD_TICKS[i]);
            if (slotIndex < 0 || slotTicks <= 0) {
                targetSlot = i;
                break;
            }
            if (slotIndex == hit.index()) {
                targetSlot = i;
                break;
            }
            if (slotTicks < minTicks) {
                minTicks = slotTicks;
                targetSlot = i;
            }
        }
        if (targetSlot < 0) {
            targetSlot = 0;
        }

        this.entityData.set(SHIELD_INDEX[targetSlot], hit.index());
        this.entityData.set(SHIELD_OFFSET[targetSlot], offsetF);
        this.entityData.set(SHIELD_NORMAL[targetSlot], normalF);
        this.entityData.set(SHIELD_DAMAGE[targetSlot], amount);
        this.entityData.set(SHIELD_TICKS[targetSlot], SHIELD_DURATION);
        this.lastHitboxSetTick = this.tickCount;
    }

    @Override
    public int getShieldHitboxIndex(int slot) {
        return this.entityData.get(SHIELD_INDEX[slot]);
    }

    @Override
    public Vector3f getShieldHitOffset(int slot) {
        return this.entityData.get(SHIELD_OFFSET[slot]);
    }

    @Override
    public Vector3f getShieldNormal(int slot) {
        return this.entityData.get(SHIELD_NORMAL[slot]);
    }

    @Override
    public float getShieldDamage(int slot) {
        return this.entityData.get(SHIELD_DAMAGE[slot]);
    }

    @Override
    public int getShieldTicks(int slot) {
        return this.entityData.get(SHIELD_TICKS[slot]);
    }

    @Override
    public @NotNull AABB getBoundingBoxForCulling() {
        // Nới rộng để model không bị cull khi camera không nhìn vào hitbox chính.
        AABB base = super.getBoundingBoxForCulling().inflate(24.0D, 8.0D, 24.0D);
        return AzHitboxes.getCullingBox(this, base);
    }

    @Override
    protected void registerGoals() {
        // Intentionally empty: entity stands still for model inspection.
    }

    @Override
    public void travel(Vec3 travelVector) {
        // Keep entity stationary.
        this.setDeltaMovement(Vec3.ZERO);
    }

    @Override
    public void tick() {
        super.tick();
        this.setDeltaMovement(Vec3.ZERO);
        this.moveAnalysis.update();
        if (!this.level().isClientSide()) {
            for (int i = 0; i < MAX_SHIELDS; i++) {
                int t = this.entityData.get(SHIELD_TICKS[i]);
                if (t > 0) {
                    int next = t - 1;
                    this.entityData.set(SHIELD_TICKS[i], next);
                    if (next <= 0) {
                        this.entityData.set(SHIELD_INDEX[i], -1);
                    }
                }
            }
        } else {
            if (this.dispatcher == null) {
                this.dispatcher = new VoidDragonAnimationDispatcher(this);
            }
            this.dispatcher.playFlyPose();
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
