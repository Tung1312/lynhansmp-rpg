package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.data.RarityDefaults;
import com.lynhansmp.rpg.tooltip.TooltipData;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Draws the rarity badge texture for items with a rarity from data or components. */
public final class TagBadgeRenderer {
    private static final int GAP = 2;
    public static final int HEIGHT = 9;
    private static final Component UPGRADED_MARKER = Component.literal("U").withStyle(ChatFormatting.BOLD, ChatFormatting.OBFUSCATED);
    private static final BadgeInfo EMPTY_INFO = new BadgeInfo(0, 0xFFFFFF);
    private static final Map<ResourceLocation, BadgeInfo> INFOS = new ConcurrentHashMap<>();

    private TagBadgeRenderer() {}

    public static boolean hasRarity(ItemStack stack) {
        return rarity(stack) != null;
    }

    public static boolean hasTags(TooltipData data, ItemStack stack) {
        return hasRarity(stack);
    }

    public static int totalWidth(ItemStack stack) {
        int rarityWidth = width(badge(rarity(stack), "rarity"));
        int markerWidth = rarityWidth > 0 && RarityDefaults.isRarityUpgraded(stack) ? markerWidth() : 0;
        return rarityWidth + (markerWidth > 0 ? GAP + markerWidth : 0);
    }

    public static int totalWidth(TooltipData data, ItemStack stack) {
        return totalWidth(stack);
    }

    public static void renderLeft(ItemStack stack, GuiGraphics graphics, int x, int y) {
        ResourceLocation rarity = badge(rarity(stack), "rarity");
        int rarityWidth = width(rarity);
        if (rarityWidth <= 0) return;
        blit(graphics, rarity, x, y, rarityWidth);
        if (RarityDefaults.isRarityUpgraded(stack)) {
            drawMarker(graphics, stack, x + rarityWidth + GAP, y);
        }
    }

    public static void renderLeft(TooltipData data, ItemStack stack, GuiGraphics graphics, int x, int y) {
        renderLeft(stack, graphics, x, y);
    }

    public static void render(TooltipData data, ItemStack stack, GuiGraphics graphics, int x, int y, int contentWidth) {
        ResourceLocation rarity = badge(rarity(stack), "rarity");
        int rarityWidth = width(rarity);
        if (rarityWidth <= 0) return;
        boolean upgraded = RarityDefaults.isRarityUpgraded(stack);
        int total = totalWidth(data, stack);
        int cursor = x + Math.max(0, (contentWidth - total) / 2);
        blit(graphics, rarity, cursor, y, rarityWidth);
        if (upgraded) {
            drawMarker(graphics, stack, cursor + rarityWidth + GAP, y);
        }
    }

    private static void drawMarker(GuiGraphics graphics, ItemStack stack, int x, int y) {
        Font font = Minecraft.getInstance().font;
        int color = 0xFF000000 | TooltipRarity.accent(stack).getValue();
        graphics.drawString(font, UPGRADED_MARKER, x, y, color, false);
    }

    private static int markerWidth() {
        return Minecraft.getInstance().font.width(UPGRADED_MARKER);
    }

    public static int rarityColor(ItemStack stack) {
        BadgeInfo info = info(badge(rarity(stack), "rarity"));
        return info.width() > 0 ? info.color() : TooltipRarity.accent(stack).getValue();
    }

    public static int badgeColor(String kind, @Nullable String name) {
        BadgeInfo info = info(badge(name, kind));
        return info.width() > 0 ? info.color() : 0xFFFFFF;
    }

    public static int badgeWidth(String kind, @Nullable String name) {
        return width(badge(name, kind));
    }

    public static void renderAt(GuiGraphics graphics, String kind, @Nullable String name, int x, int y) {
        ResourceLocation badge = badge(name, kind);
        int width = width(badge);
        if (width <= 0) return;
        blit(graphics, badge, x, y, width);
    }

    @Nullable
    private static String rarity(ItemStack stack) {
        return TooltipRarity.effectiveRarity(stack);
    }

    @Nullable
    private static ResourceLocation badge(@Nullable String name, String kind) {
        if (name == null) return null;
        return ResourceLocation.tryBuild(LynhanSmpRpg.MOD_ID, "textures/tags/" + kind + "/" + name + ".png");
    }

    private static void blit(GuiGraphics graphics, ResourceLocation id, int x, int y, int width) {
        graphics.blit(id, x, y, 0.0F, 0.0F, width, HEIGHT, width, HEIGHT);
    }

    private static int width(@Nullable ResourceLocation id) {
        return info(id).width();
    }

    private static BadgeInfo info(@Nullable ResourceLocation id) {
        if (id == null) return EMPTY_INFO;
        return INFOS.computeIfAbsent(id, key -> {
            try (var in = Minecraft.getInstance().getResourceManager().open(key)) {
                BufferedImage image = ImageIO.read(in);
                if (image == null) return EMPTY_INFO;
                long red = 0;
                long green = 0;
                long blue = 0;
                int count = 0;
                for (int y = 0; y < image.getHeight(); y++) {
                    for (int x = 0; x < image.getWidth(); x++) {
                        int argb = image.getRGB(x, y);
                        if (((argb >>> 24) & 0xFF) < 16) continue;
                        red += (argb >> 16) & 0xFF;
                        green += (argb >> 8) & 0xFF;
                        blue += argb & 0xFF;
                        count++;
                    }
                }
                int color = count == 0 ? 0xFFFFFF
                        : (int) (((red / count) << 16) | ((green / count) << 8) | (blue / count));
                return new BadgeInfo(image.getWidth(), color);
            } catch (IOException e) {
                LynhanSmpRpg.LOG.warn("Missing tooltip tag badge: {}", key);
                return EMPTY_INFO;
            }
        });
    }

    private record BadgeInfo(int width, int color) {}
}
