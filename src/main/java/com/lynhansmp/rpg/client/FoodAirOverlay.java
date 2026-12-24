package com.lynhansmp.rpg.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodData;

/** Shows the hunger bar only when sprinting is blocked, with hunger and air bars centered below the crosshair. */
public final class FoodAirOverlay implements LayeredDraw.Layer {
    public static final FoodAirOverlay instance = new FoodAirOverlay();

    private static final ResourceLocation FOOD_EMPTY = sprite("food_empty");
    private static final ResourceLocation FOOD_HALF = sprite("food_half");
    private static final ResourceLocation FOOD_FULL = sprite("food_full");
    private static final ResourceLocation FOOD_EMPTY_HUNGER = sprite("food_empty_hunger");
    private static final ResourceLocation FOOD_HALF_HUNGER = sprite("food_half_hunger");
    private static final ResourceLocation FOOD_FULL_HUNGER = sprite("food_full_hunger");
    private static final ResourceLocation AIR = sprite("air");
    private static final ResourceLocation AIR_BURSTING = sprite("air_bursting");
    private static final int ROW_STEP = 13;

    private FoodAirOverlay() {}

    private static ResourceLocation sprite(String name) {
        return ResourceLocation.withDefaultNamespace("hud/" + name);
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.options.hideGui || player.isSpectator()
                || minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()) {
            return;
        }

        FoodData food = player.getFoodData();
        boolean holdingFood = player.getMainHandItem().has(DataComponents.FOOD)
                || player.getOffhandItem().has(DataComponents.FOOD);
        boolean showFood = (food.getFoodLevel() <= 6 || player.hasEffect(MobEffects.HUNGER) || holdingFood)
                && !player.getAbilities().mayfly;
        int maxAir = player.getMaxAirSupply();
        int air = Math.min(player.getAirSupply(), maxAir);
        boolean showAir = player.isEyeInFluid(FluidTags.WATER) || air < maxAir;
        if (!showFood && !showAir) return;

        int y = graphics.guiHeight() / 2 + 20;
        if (showFood) {
            renderFood(graphics, player, food, y);
            y += ROW_STEP;
        }
        if (showAir) {
            renderAir(graphics, air, maxAir, y);
        }
    }

    private static void renderFood(GuiGraphics graphics, LocalPlayer player, FoodData food, int y) {
        int level = food.getFoodLevel();
        boolean hunger = player.hasEffect(MobEffects.HUNGER);
        ResourceLocation empty = hunger ? FOOD_EMPTY_HUNGER : FOOD_EMPTY;
        ResourceLocation half = hunger ? FOOD_HALF_HUNGER : FOOD_HALF;
        ResourceLocation full = hunger ? FOOD_FULL_HUNGER : FOOD_FULL;
        int right = graphics.guiWidth() / 2 + 40;
        for (int j = 0; j < 10; j++) {
            int x = right - j * 8 - 9;
            graphics.blitSprite(empty, x, y, 9, 9);
            if (j * 2 + 1 < level) {
                graphics.blitSprite(full, x, y, 9, 9);
            } else if (j * 2 + 1 == level) {
                graphics.blitSprite(half, x, y, 9, 9);
            }
        }
    }

    private static void renderAir(GuiGraphics graphics, int air, int maxAir, int y) {
        int fullCount = Mth.ceil((double) (air - 2) * 10.0 / (double) maxAir);
        int burstCount = Mth.ceil((double) air * 10.0 / (double) maxAir) - fullCount;
        int right = graphics.guiWidth() / 2 + 40;
        for (int j = 0; j < fullCount + burstCount; j++) {
            int x = right - j * 8 - 9;
            graphics.blitSprite(j < fullCount ? AIR : AIR_BURSTING, x, y, 9, 9);
        }
    }
}
