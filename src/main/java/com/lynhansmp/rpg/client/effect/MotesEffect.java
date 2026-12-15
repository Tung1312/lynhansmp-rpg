package com.lynhansmp.rpg.client.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.obscuria.tooltips.client.TooltipState;
import dev.obscuria.tooltips.client.tooltip.element.effect.TooltipEffect;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/** Twinkling motes floating inside the tooltip panel. */
public record MotesEffect(int color, int accentColor, int count, float speed) implements TooltipEffect {
    public static final MapCodec<MotesEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    HexColor.CODEC.fieldOf("color").forGetter(MotesEffect::color),
                    HexColor.CODEC.optionalFieldOf("accent_color", 0xCCFFFFFF).forGetter(MotesEffect::accentColor),
                    Codec.INT.optionalFieldOf("count", 8).forGetter(MotesEffect::count),
                    Codec.FLOAT.optionalFieldOf("speed", 1.0F).forGetter(MotesEffect::speed))
            .apply(instance, MotesEffect::new));

    @Override
    public MapCodec<? extends TooltipEffect> codec() {
        return CODEC;
    }

    @Override
    public boolean canApply(List<TooltipEffect> existing) {
        return existing.stream().noneMatch(MotesEffect.class::isInstance);
    }

    @Override
    public void renderBack(TooltipState state, GuiGraphics graphics, int x, int y, int width, int height) {
        if (width <= 2 || height <= 2) return;
        float time = state.timeInSeconds();
        int motes = Math.max(0, Math.min(count, 64));
        for (int i = 0; i < motes; i++) {
            float fx = 0.06F + 0.88F * hash(i, 1);
            float fy = 0.08F + 0.84F * hash(i, 2);
            float drift = (float) Math.sin(time * speed * (0.6F + hash(i, 3) * 0.8F) + i * 1.7F) * 1.8F;
            int px = x + 2 + Math.round(fx * Math.max(1, width - 4));
            int py = y + 2 + Math.round(fy * Math.max(1, height - 4) + drift);
            float pulse = 0.5F + 0.5F * (float) Math.sin(time * speed * (1.3F + hash(i, 4)) + i * 2.1F);
            if (pulse < 0.22F) continue;
            int source = i % 2 == 0 ? color : accentColor;
            int alpha = Math.round(HexColor.alpha(source) * pulse * pulse);
            if (alpha <= 0) continue;
            int argb = HexColor.withAlpha(HexColor.rgb(source), alpha);
            int arm = pulse > 0.7F ? 2 : 1;
            graphics.fill(px - arm, py, px + arm + 1, py + 1, argb);
            graphics.fill(px, py - arm, px + 1, py + arm + 1, argb);
            if (pulse > 0.85F) {
                int core = HexColor.withAlpha(0xFFFFFF, Math.min(255, alpha + 40));
                graphics.fill(px, py, px + 1, py + 1, core);
            }
        }
    }

    private static float hash(int index, int salt) {
        double value = Math.sin((index + 1) * 12.9898 + salt * 78.233) * 43758.5453;
        return (float) (value - Math.floor(value));
    }
}
