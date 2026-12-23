package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.data.ModItems;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.sirgrantd.sg_economy.api.SGEconomyApi;

public final class HealthBarOverlay implements LayeredDraw.Layer {
    public static final HealthBarOverlay instance = new HealthBarOverlay();

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            LynhanSmpRpg.MOD_ID, "textures/gui/health_bar.png");
    private static final int COIN_ICON_SIZE = 16;
    private static final int COIN_ICON_GAP = 1;
    private static final int BAR_TOP_INSET = 5;
    private static final int TEX_SIZE = 128;
    private static final int BAR_WIDTH = 98;
    private static final int BAR_HEIGHT = 21;
    private static final int NORMAL_V = 21;
    private static final int ABSORPTION_V = 42;
    private static final int POISON_V = 63;
    private static final int WITHER_V = 84;
    private static final int FROZEN_V = 105;
    private static final int TEXT_RED = ChatFormatting.RED.getColor();
    private static final int TEXT_POISON = 0x7F9844;
    private static final int TEXT_WITHER = ChatFormatting.GRAY.getColor();
    private static final int TEXT_YELLOW = ChatFormatting.YELLOW.getColor();
    private static final long DELTA_DISPLAY_MS = 2000L;
    private static UUID lastPlayerId;
    private static double lastBalance;
    private static boolean hasLastBalance;
    private static double balanceDelta;
    private static int balanceDeltaSign = 1;
    private static long balanceDeltaStart;

    private HealthBarOverlay() {}

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }

        float health = player.getHealth();
        float absorption = player.getAbsorptionAmount();
        float maxHealth = player.getMaxHealth();
        float capacity = Math.max(maxHealth, health + absorption);
        if (capacity <= 0f) {
            return;
        }

        // Match vanilla heart colors: poison wins over wither, and wither also darkens absorption hearts.
        int healthV;
        int absorptionV;
        if (player.hasEffect(MobEffects.POISON)) {
            healthV = POISON_V;
            absorptionV = ABSORPTION_V;
        } else if (player.hasEffect(MobEffects.WITHER)) {
            healthV = WITHER_V;
            absorptionV = WITHER_V;
        } else if (player.isFullyFrozen()) {
            healthV = FROZEN_V;
            absorptionV = ABSORPTION_V;
        } else {
            healthV = NORMAL_V;
            absorptionV = ABSORPTION_V;
        }

        int x = graphics.guiWidth() / 2 - BAR_WIDTH - 1;
        // Match Iron's default Hunger anchor (lowered 8px in ManaBarOverlayMixin): 39 base + 10 hidden food row.
        int y = graphics.guiHeight() - 49 - 3;
        if (player.isEyeInFluid(FluidTags.WATER)
                || Math.min(player.getAirSupply(), player.getMaxAirSupply()) < player.getMaxAirSupply()) {
            y -= 10;
        }
        minecraft.gui.leftHeight += 10;

        if (ModList.get().isLoaded("sg_economy")) {
            int coinY = y + BAR_TOP_INSET - 1 - COIN_ICON_SIZE;
            graphics.renderItem(new ItemStack(ModItems.GOLD_COIN.get()), x, coinY);
            double balance = SGEconomyApi.getBalance(player);
            boolean decimal = SGEconomyApi.isDecimalSystem();
            if (!hasLastBalance || !player.getUUID().equals(lastPlayerId)) {
                hasLastBalance = true;
                lastPlayerId = player.getUUID();
                lastBalance = balance;
            } else if (!player.isDeadOrDying()) {
                if (balance > lastBalance + 1.0E-6) {
                    balanceDelta = balance - lastBalance;
                    balanceDeltaSign = 1;
                    balanceDeltaStart = System.currentTimeMillis();
                } else if (balance < lastBalance - 1.0E-6) {
                    balanceDelta = lastBalance - balance;
                    balanceDeltaSign = -1;
                    balanceDeltaStart = System.currentTimeMillis();
                }
                lastBalance = balance;
            }
            String moneyText = formatMoney(balance, decimal);
            int moneyX = x + COIN_ICON_SIZE + COIN_ICON_GAP;
            int moneyY = coinY + 4;
            graphics.drawString(minecraft.font, moneyText, moneyX, moneyY, ChatFormatting.GOLD.getColor(), true);
            long elapsed = System.currentTimeMillis() - balanceDeltaStart;
            if (balanceDelta > 1.0E-6 && elapsed < DELTA_DISPLAY_MS) {
                float alpha = 1.0F - (float) elapsed / DELTA_DISPLAY_MS;
                int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
                // Font.adjustColor forces alpha >= 0xFC000000 to opaque, so never draw alpha below 4.
                if (a >= 4) {
                    int baseColor = balanceDeltaSign < 0
                            ? ChatFormatting.RED.getColor()
                            : ChatFormatting.YELLOW.getColor();
                    int color = (a << 24) | (baseColor & 0xFFFFFF);
                    String deltaText = "(" + (balanceDeltaSign < 0 ? "-" : "+")
                            + formatMoney(balanceDelta, decimal) + ")";
                    graphics.drawString(minecraft.font, deltaText,
                            moneyX + minecraft.font.width(moneyText) + 4, moneyY, color, true);
                }
            }
        }

        int healthPx = Mth.clamp((int) Math.ceil(BAR_WIDTH * Math.max(0f, health) / capacity), 0, BAR_WIDTH);
        int totalPx = Mth.clamp((int) Math.ceil(BAR_WIDTH * Math.max(0f, health + absorption) / capacity), 0, BAR_WIDTH);

        graphics.blit(TEXTURE, x, y, 0f, 0f, BAR_WIDTH, BAR_HEIGHT, TEX_SIZE, TEX_SIZE);
        if (healthPx > 0) {
            graphics.blit(TEXTURE, x, y, 0f, healthV, healthPx, BAR_HEIGHT, TEX_SIZE, TEX_SIZE);
        }
        int absorptionPx = totalPx - healthPx;
        if (absorptionPx > 0) {
            graphics.blit(TEXTURE, x + healthPx, y, healthPx, absorptionV,
                    absorptionPx, BAR_HEIGHT, TEX_SIZE, TEX_SIZE);
        }

        String text = Mth.ceil(health + absorption) + "/" + Mth.ceil(maxHealth);
        int textColor;
        if (player.hasEffect(MobEffects.POISON)) {
            textColor = TEXT_POISON;
        } else if (player.hasEffect(MobEffects.WITHER)) {
            textColor = TEXT_WITHER;
        } else if (absorption > 0f) {
            textColor = TEXT_YELLOW;
        } else {
            textColor = TEXT_RED;
        }
        int textX = x + BAR_WIDTH / 2 - minecraft.font.width(text) / 2;
        graphics.drawString(minecraft.font, text, textX, y + 11, textColor, true);
    }

    private static String formatMoney(double amount, boolean decimal) {
        return decimal
                ? String.format(Locale.ROOT, "%,.2f", amount)
                : String.format(Locale.ROOT, "%,d", Math.round(amount));
    }
}
