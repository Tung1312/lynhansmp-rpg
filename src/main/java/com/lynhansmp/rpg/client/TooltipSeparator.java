package com.lynhansmp.rpg.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;

/** Shared Obscure-style gradient separator. */
public final class TooltipSeparator {
    private TooltipSeparator() {}

    public static void draw(GuiGraphics graphics, int x, int y, int width) {
        draw(graphics, x, y, width, 0xFFFFFF);
    }

    public static void draw(GuiGraphics graphics, int x, int y, int width, int rgb) {
        if (width <= 0) return;
        int mid = width / 2;
        int color = rgb & 0xFFFFFF;
        Matrix4f matrix = graphics.pose().last().pose();
        VertexConsumer consumer = graphics.bufferSource().getBuffer(RenderType.gui());
        horizontalQuad(consumer, matrix, x, y, x + mid, y + 1, color, 0x60000000 | color);
        horizontalQuad(consumer, matrix, x + mid, y, x + width, y + 1, 0x60000000 | color, color);
        graphics.flush();
    }

    private static void horizontalQuad(
            VertexConsumer consumer, Matrix4f matrix, int x1, int y1, int x2, int y2, int leftColor, int rightColor) {
        consumer.addVertex(matrix, x1, y1, 0).setColor(leftColor);
        consumer.addVertex(matrix, x1, y2, 0).setColor(leftColor);
        consumer.addVertex(matrix, x2, y2, 0).setColor(rightColor);
        consumer.addVertex(matrix, x2, y1, 0).setColor(rightColor);
    }
}
