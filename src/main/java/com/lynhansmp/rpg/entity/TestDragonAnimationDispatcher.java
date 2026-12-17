package com.lynhansmp.rpg.entity;

import mod.azure.azurelib.common.animation.dispatch.command.AzCommand;

/** Gửi lệnh animation AzureLib tới client. */
public final class TestDragonAnimationDispatcher {
    private static final AzCommand FLY = AzCommand.create("base_controller", "animation.dragon.fly");

    private final TestDragonEntity entity;

    public TestDragonAnimationDispatcher(TestDragonEntity entity) {
        this.entity = entity;
    }

    public void playFly() {
        FLY.sendForEntity(entity);
    }
}
