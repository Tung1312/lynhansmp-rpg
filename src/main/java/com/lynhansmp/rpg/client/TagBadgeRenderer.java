package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.compat.IronsSpellbooksCompat;
import com.lynhansmp.rpg.data.ModDataComponents;
import com.lynhansmp.rpg.tooltip.TooltipData;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/** Draws type then rarity badge textures as the tooltip header for items with custom data. */
public final class TagBadgeRenderer {
    private static final int GAP = 2;
    public static final int HEIGHT = 9;
    private static final Map<ResourceLocation, Integer> WIDTHS = new ConcurrentHashMap<>();

    private TagBadgeRenderer() {}

    public static boolean hasTags(TooltipData data, ItemStack stack) {
        return data.type() != null || rarity(stack) != null;
    }

    public static int totalWidth(TooltipData data, ItemStack stack) {
        int typeWidth = width(badge(data.type(), "type"));
        int rarityWidth = width(badge(rarity(stack), "rarity"));
        return typeWidth + rarityWidth + (typeWidth > 0 && rarityWidth > 0 ? GAP : 0);
    }

    public static void render(TooltipData data, ItemStack stack, GuiGraphics graphics, int x, int y, int contentWidth) {
        ResourceLocation type = badge(data.type(), "type");
        ResourceLocation rarity = badge(rarity(stack), "rarity");
        int typeWidth = width(type);
        int rarityWidth = width(rarity);
        int total = totalWidth(data, stack);
        int cursor = x + Math.max(0, (contentWidth - total) / 2);
        if (typeWidth > 0) {
            blit(graphics, type, cursor, y, typeWidth);
            cursor += typeWidth + GAP;
        }
        if (rarityWidth > 0) {
            blit(graphics, rarity, cursor, y, rarityWidth);
        }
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
        if (ModList.get().isLoaded("irons_spellbooks")) {
            String scrollRarity = IronsSpellbooksCompat.scrollRarity(stack);
            if (scrollRarity != null) return scrollRarity;
        }
        String rarity = stack.get(ModDataComponents.RARITY.get());
        return rarity == null || rarity.isBlank() ? null : rarity;
    }

    @Nullable
    private static ResourceLocation badge(@Nullable String name, String kind) {
        if (name == null) return null;
        return ResourceLocation.tryBuild(LynhanSmpRpg.MOD_ID, "texture/tags/" + kind + "/" + name + ".png");
    }

    private static void blit(GuiGraphics graphics, ResourceLocation id, int x, int y, int width) {
        graphics.blit(id, x, y, 0.0F, 0.0F, width, HEIGHT, width, HEIGHT);
    }

    private static int width(@Nullable ResourceLocation id) {
        if (id == null) return 0;
        return WIDTHS.computeIfAbsent(id, key -> {
            try (var in = Minecraft.getInstance().getResourceManager().open(key)) {
                BufferedImage image = ImageIO.read(in);
                return image == null ? 0 : image.getWidth();
            } catch (IOException e) {
                LynhanSmpRpg.LOG.warn("Missing tooltip tag badge: {}", key);
                return 0;
            }
        });
    }
}
