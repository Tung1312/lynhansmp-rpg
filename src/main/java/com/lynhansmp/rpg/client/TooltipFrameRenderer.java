package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Draws rarity-based tooltip frames with vanilla GuiGraphics nine-slice blitting. */
public final class TooltipFrameRenderer {
    private static final int TEXTURE_SIZE = 100;
    private static final int BORDER = 24;
    private static final int SOURCE_INNER = TEXTURE_SIZE - BORDER * 2;
    private static final Map<String, ResourceLocation> FRAME_IDS = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, Boolean> AVAILABLE = new ConcurrentHashMap<>();

    private TooltipFrameRenderer() {}

    public static void render(GuiGraphics graphics, ItemStack stack, int x, int y, int width, int height) {
        if (stack.isEmpty() || width <= 0 || height <= 0) return;
        String rarity = TooltipRarity.effectiveRarity(stack);
        if (rarity == null || rarity.isBlank()) {
            rarity = "common";
        } else {
            rarity = rarity.toLowerCase(Locale.ROOT);
        }
        ResourceLocation texture = frameId(rarity);
        if (!available(texture)) {
            if ("common".equals(rarity)) return;
            texture = frameId("common");
            if (!available(texture)) return;
        }
        // Obscure's panel outer bounds are +4px per side; the frame texture has a 5px transparent margin.
        drawNineSlice(graphics, texture, x - 6, y - 6, width + 12, height + 12);
    }

    private static ResourceLocation frameId(String rarity) {
        return FRAME_IDS.computeIfAbsent(rarity, key -> ResourceLocation.fromNamespaceAndPath(
                LynhanSmpRpg.MOD_ID, "tooltips/frame/" + key + "_frame.png"));
    }

    private static boolean available(ResourceLocation id) {
        return AVAILABLE.computeIfAbsent(id,
                key -> Minecraft.getInstance().getResourceManager().getResource(key).isPresent());
    }

    private static void drawNineSlice(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height) {
        int innerW = width - BORDER * 2;
        int innerH = height - BORDER * 2;
        if (innerW > 0 && innerH > 0) {
            blitRegion(graphics, texture, x + BORDER, y + BORDER, innerW, innerH,
                    BORDER, BORDER, SOURCE_INNER, SOURCE_INNER);
        }
        if (innerW > 0) {
            blitRegion(graphics, texture, x + BORDER, y, innerW, BORDER,
                    BORDER, 0, SOURCE_INNER, BORDER);
            blitRegion(graphics, texture, x + BORDER, y + height - BORDER, innerW, BORDER,
                    BORDER, TEXTURE_SIZE - BORDER, SOURCE_INNER, BORDER);
        }
        if (innerH > 0) {
            blitRegion(graphics, texture, x, y + BORDER, BORDER, innerH,
                    0, BORDER, BORDER, SOURCE_INNER);
            blitRegion(graphics, texture, x + width - BORDER, y + BORDER, BORDER, innerH,
                    TEXTURE_SIZE - BORDER, BORDER, BORDER, SOURCE_INNER);
        }
        blitRegion(graphics, texture, x, y, BORDER, BORDER,
                0, 0, BORDER, BORDER);
        blitRegion(graphics, texture, x + width - BORDER, y, BORDER, BORDER,
                TEXTURE_SIZE - BORDER, 0, BORDER, BORDER);
        blitRegion(graphics, texture, x, y + height - BORDER, BORDER, BORDER,
                0, TEXTURE_SIZE - BORDER, BORDER, BORDER);
        blitRegion(graphics, texture, x + width - BORDER, y + height - BORDER, BORDER, BORDER,
                TEXTURE_SIZE - BORDER, TEXTURE_SIZE - BORDER, BORDER, BORDER);
    }

    private static void blitRegion(GuiGraphics graphics, ResourceLocation texture,
                                   int dstX, int dstY, int dstW, int dstH,
                                   int srcX, int srcY, int srcW, int srcH) {
        if (dstW <= 0 || dstH <= 0) return;
        graphics.pose().pushPose();
        graphics.pose().translate(dstX, dstY, 0.0F);
        graphics.pose().scale(dstW / (float) srcW, dstH / (float) srcH, 1.0F);
        graphics.blit(texture, 0, 0, (float) srcX, (float) srcY, srcW, srcH, TEXTURE_SIZE, TEXTURE_SIZE);
        graphics.pose().popPose();
    }
}
