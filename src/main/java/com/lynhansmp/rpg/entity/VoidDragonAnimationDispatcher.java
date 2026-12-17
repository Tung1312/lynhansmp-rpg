package com.lynhansmp.rpg.entity;

import mod.azure.azurelib.common.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.common.animation.play_behavior.AzPlayBehaviors;

/** Gửi lệnh animation AzureLib cho void dragon. */
public final class VoidDragonAnimationDispatcher {
    private static final AzCommand FLY_POSE = AzCommand.create("base_controller", "fly_pose", AzPlayBehaviors.LOOP);

    private final VoidDragonEntity entity;

    public VoidDragonAnimationDispatcher(VoidDragonEntity entity) {
        this.entity = entity;
    }

    public void playFlyPose() {
        FLY_POSE.sendForEntity(entity);
    }
}
