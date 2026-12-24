package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Draws the custom LynhanSMP inventory panel (replaces the vanilla survival inventory). */
public final class InventoryTabs {
    private static final int PANEL_HEIGHT = 205;
    private static final int PANEL_TOP_OFFSET = 39;
    private static final int RENDER_OFFSET_X = -6;
    private static final int RENDER_OFFSET_Y = -90;
    private static final int FACE_OFFSET_X = 45;
    private static final int FACE_OFFSET_Y = -12;
    private static final int FACE_SIZE = 32;
    private static final ResourceLocation INVENTORY_GUI =
            ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "textures/gui/inventory.png");
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final ResourceLocation[] EMPTY_ARMOR_TEXTURES = {
            guiTexture("empty_slots/helmet"), guiTexture("empty_slots/chestplate"),
            guiTexture("empty_slots/leggings"), guiTexture("empty_slots/boots")};
    private static final int[] ARMOR_Y_OFFSETS = {-13, 5, 23, 41};

    private InventoryTabs() {}

    private static ResourceLocation guiTexture(String path) {
        return ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "textures/gui/" + path + ".png");
    }

    /** Top position that vertically centers the 211px-tall custom inventory panel on screen. */
    public static int inventoryTopPos(int screenHeight) {
        return (screenHeight - PANEL_HEIGHT) / 2 + PANEL_TOP_OFFSET;
    }

    public static int panelTop(int topPos) {
        return topPos - PANEL_TOP_OFFSET;
    }

    public static int panelBottom(int topPos) {
        return panelTop(topPos) + PANEL_HEIGHT;
    }

    public static void renderInventoryBackground(GuiGraphics graphics, int leftPos, int topPos) {
        graphics.blit(INVENTORY_GUI, leftPos + RENDER_OFFSET_X, topPos + RENDER_OFFSET_Y,
                0.0F, 0.0F, 256, 256, 256, 256);
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            PlayerFaceRenderer.draw(graphics, minecraft.player.getSkin(),
                    leftPos + FACE_OFFSET_X, topPos + FACE_OFFSET_Y, FACE_SIZE);
            for (int i = 0; i < ARMOR_SLOTS.length; i++) {
                if (minecraft.player.getItemBySlot(ARMOR_SLOTS[i]).isEmpty()) {
                    graphics.blit(EMPTY_ARMOR_TEXTURES[i], leftPos + 21, topPos + ARMOR_Y_OFFSETS[i],
                            0.0F, 0.0F, 16, 16, 16, 16);
                }
            }
        }
    }

    public static void renderInventoryTooltip(GuiGraphics graphics, int leftPos, int topPos, int mouseX, int mouseY) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) return;
        int faceX = leftPos + FACE_OFFSET_X;
        int faceY = topPos + FACE_OFFSET_Y;
        if (mouseX >= faceX && mouseX < faceX + FACE_SIZE
                && mouseY >= faceY && mouseY < faceY + FACE_SIZE) {
            graphics.renderComponentTooltip(minecraft.font, faceTooltip(player), mouseX, mouseY);
        }
    }

    private static List<Component> branchTooltip(int branch, LocalPlayer player) {
        return switch (branch) {
            case 0 -> {
                List<Component> list = new java.util.ArrayList<>();
                list.add(statLine("Max Health", format(player.getMaxHealth())));
                yield list;
            }
            case 1 -> {
                List<Component> list = new java.util.ArrayList<>();
                list.add(statLine("Attack Damage", format(player.getAttributeValue(Attributes.ATTACK_DAMAGE))));
                list.add(statLine("Attack Speed", format(player.getAttributeValue(Attributes.ATTACK_SPEED))));
                list.add(statLine("Crit Damage", "150%"));
                yield list;
            }
            case 2 -> {
                List<Component> list = new java.util.ArrayList<>();
                list.add(statLine("Armor", format(player.getArmorValue())));
                list.add(statLine("Armor Toughness", format(player.getAttributeValue(Attributes.ARMOR_TOUGHNESS))));
                list.add(statLine("Knockback Resistance",
                        format(player.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) * 100.0) + "%"));
                list.add(statLine("Spell Resistance",
                        format(ironAttribute(player, "spell_resist") * 100.0) + "%"));
                yield list;
            }
            case 3 -> {
                List<Component> list = new java.util.ArrayList<>();
                list.add(statLine("Max Mana", format(ironAttribute(player, "max_mana"))));
                list.add(statLine("Mana Regen", format(ironAttribute(player, "mana_regen") * 100.0) + "%"));
                list.add(statLine("Spell Power", format(ironAttribute(player, "spell_power") * 100.0) + "%"));
                yield list;
            }
            case 4 -> {
                List<Component> list = new java.util.ArrayList<>();
                list.add(statLine("Movement Speed", format(player.getAttributeValue(Attributes.MOVEMENT_SPEED))));
                yield list;
            }
            default -> {
                List<Component> list = new java.util.ArrayList<>();
                list.add(statLine("Luck", format(player.getAttributeValue(Attributes.LUCK))));
                yield list;
            }
        };
    }

    private static List<Component> faceTooltip(LocalPlayer player) {
        List<Component> lines = new java.util.ArrayList<>();
        lines.add(player.getName().copy().withStyle(ChatFormatting.GOLD));
        lines.add(Component.empty());
        for (int branch = 0; branch < 6; branch++) {
            lines.addAll(branchTooltip(branch, player));
        }
        return lines;
    }

    private static double ironAttribute(LocalPlayer player, String id) {
        return BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", id))
                .map(player::getAttributeValue)
                .orElse(0.0);
    }

    private static Component statLine(String label, String value) {
        return Component.literal(label + ": ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(value).withStyle(ChatFormatting.GREEN));
    }

    private static String format(double value) {
        if (Math.abs(value - Math.rint(value)) < 1.0E-6) return Long.toString(Math.round(value));
        String text = String.format(Locale.ROOT, "%.2f", value);
        int end = text.length();
        while (end > 0 && text.charAt(end - 1) == '0') end--;
        if (end > 0 && text.charAt(end - 1) == '.') end--;
        return text.substring(0, end);
    }
}
