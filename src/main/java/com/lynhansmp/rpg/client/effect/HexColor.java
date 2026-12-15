package com.lynhansmp.rpg.client.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Locale;

/** Hex color codec for custom Obscure Tooltips effects. */
public final class HexColor {
    public static final Codec<Integer> CODEC = Codec.STRING.comapFlatMap(HexColor::decode, HexColor::encode);

    private HexColor() {}

    private static DataResult<Integer> decode(String raw) {
        String value = raw.trim();
        if (value.startsWith("#")) value = value.substring(1);
        if (value.length() == 6) value = "FF" + value;
        if (value.length() != 8) {
            return DataResult.error(() -> "Expected #RRGGBB or #AARRGGBB: " + raw);
        }
        try {
            return DataResult.success((int) Long.parseLong(value, 16));
        } catch (NumberFormatException e) {
            return DataResult.error(() -> "Invalid color: " + raw);
        }
    }

    private static String encode(int argb) {
        return String.format(Locale.ROOT, "#%08X", argb);
    }

    public static int rgb(int argb) {
        return argb & 0xFFFFFF;
    }

    public static int alpha(int argb) {
        return (argb >>> 24) & 0xFF;
    }

    public static int withAlpha(int rgb, int alpha) {
        int clamped = Math.max(0, Math.min(255, alpha));
        return (clamped << 24) | (rgb & 0xFFFFFF);
    }
}
