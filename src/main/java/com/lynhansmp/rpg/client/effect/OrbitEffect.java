package com.lynhansmp.rpg.client.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.obscuria.tooltips.client.TooltipState;
import dev.obscuria.tooltips.client.tooltip.element.effect.TooltipEffect;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/** Small glowing dots orbiting the tooltip item icon. */
public record OrbitEffect(int color, int accentColor, int count, float radius, float speed) implements TooltipEffect {
    public static final MapCodec<OrbitEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    HexColor.CODEC.fieldOf("color").forGetter(OrbitEffect::color),
                    HexColor.CODEC.optionalFieldOf("accent_color", 0xAAFFFFFF).forGetter(OrbitEffect::accentColor),
                    Codec.INT.optionalFieldOf("count", 3).forGetter(OrbitEffect::count),
                    Codec.FLOAT.optionalFieldOf("radius", 10.0F).forGetter(OrbitEffect::radius),
                    Codec.FLOAT.optionalFieldOf("speed", 1.6F).forGetter(OrbitEffect::speed))
            .apply(instance, OrbitEffect::new));

    @Override
    public MapCodec<? extends TooltipEffect> codec() {
        return CODEC;
    }

    @Override
    public boolean canApply(List<TooltipEffect> existing) {
        return existing.stream().noneMatch(OrbitEffect.class::isInstance);
    }

    @Override
    public void renderIcon(TooltipState state, GuiGraphics graphics, int x, int y) {
        float time = state.timeInSeconds() * speed;
        int dots = Math.max(1, Math.min(count, 12));
        for (int i = 0; i < dots; i++) {
            float angle = time + i * (float) (Math.PI * 2.0 / dots);
            int source = i % 2 == 0 ? color : accentColor;
            drawDot(graphics, x, y, angle, radius, source, 1.0F);
            drawDot(graphics, x, y, angle - 0.28F, radius, source, 0.4F);
        }
    }

    private static void drawDot(GuiGraphics graphics, int x, int y, float angle, float radius, int source, float alphaFactor) {
        int px = Math.round(x + (float) Math.cos(angle) * radius);
        int py = Math.round(y + (float) Math.sin(angle) * radius);
        int alpha = Math.round(HexColor.alpha(source) * alphaFactor);
        if (alpha <= 0) return;
        int argb = HexColor.withAlpha(HexColor.rgb(source), alpha);
        graphics.fill(px - 1, py - 1, px + 1, py + 1, argb);
    }
}
