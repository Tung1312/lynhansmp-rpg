package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** Caches desaturated copies of spell icons for unlearned spell display. */
public final class GrayscaleSpellIcons {
    private static final Map<ResourceLocation, ResourceLocation> CACHE = new ConcurrentHashMap<>();

    private GrayscaleSpellIcons() {}

    @Nullable
    public static ResourceLocation get(@Nullable ResourceLocation icon) {
        if (icon == null) return null;
        return CACHE.computeIfAbsent(icon, GrayscaleSpellIcons::create);
    }

    private static ResourceLocation create(ResourceLocation icon) {
        Minecraft minecraft = Minecraft.getInstance();
        try (var in = minecraft.getResourceManager().open(icon)) {
            NativeImage image = NativeImage.read(NativeImage.Format.RGBA, in);
            image.applyToAllPixels(pixel -> {
                int r = pixel & 0xFF;
                int g = (pixel >>> 8) & 0xFF;
                int b = (pixel >>> 16) & 0xFF;
                int a = (pixel >>> 24) & 0xFF;
                int gray = (r * 30 + g * 59 + b * 11) / 100;
                return (a << 24) | (gray << 16) | (gray << 8) | gray;
            });
            DynamicTexture texture = new DynamicTexture(image);
            String name = "lynhansmp_gray_" + icon.getNamespace() + "_" + icon.getPath()
                    .replaceAll("[^a-z0-9/._-]", "_");
            return minecraft.getTextureManager().register(name, texture);
        } catch (IOException | RuntimeException e) {
            LynhanSmpRpg.LOG.warn("Failed to create grayscale spell icon for {}: {}", icon, e.getMessage());
            return icon;
        }
    }
}
