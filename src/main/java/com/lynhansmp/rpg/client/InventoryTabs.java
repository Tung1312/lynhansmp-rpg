package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

/** Draws Creative-style Inventory/Stats tabs and the stats panel. */
public final class InventoryTabs {
    public static final int TAB_WIDTH = 26;
    public static final int TAB_HEIGHT = 32;
    public static final int STATS_PANEL_HEIGHT = 221;
    private static final int TAB_STRIDE = 27;
    private static final int STATS_TOP_OFFSET = -55;
    private static final int STATS_PANEL_TOP = 35;
    private static final ResourceLocation STATS_GUI =
            ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "textures/gui/stats_gui.png");
    private static final int CELL_X = 104;
    private static final int CELL_Y = 69;
    private static final int CELL_STRIDE = 18;
    private static final int CELL_SIZE = 16;
    private static final ResourceLocation[] STAT_ICONS = {
            statIcon("health_stat"),
            statIcon("attack_stat"),
            statIcon("defense_stat"),
            statIcon("wisdom"),
            statIcon("speed_stat"),
            statIcon("magic_find_stat"),
    };

    private InventoryTabs() {}

    private static ResourceLocation statIcon(String name) {
        return ResourceLocation.fromNamespaceAndPath(
                LynhanSmpRpg.MOD_ID, "textures/gui/stats/" + name + ".png");
    }

    public static int inventoryTabX(int leftPos) {
        return leftPos;
    }

    public static int statsTabX(int leftPos) {
        return leftPos + TAB_STRIDE;
    }

    public static int tabY(int topPos, boolean statsActive) {
        return topPos + (statsActive ? STATS_TOP_OFFSET : 0) - 28;
    }

    /** Top position that vertically centers the 221px-tall stats panel on screen. */
    public static int statsTopPos(int screenHeight) {
        return (screenHeight - STATS_PANEL_HEIGHT) / 2 - STATS_TOP_OFFSET;
    }

    public static boolean inside(double mouseX, double mouseY, int x, int y) {
        return mouseX >= x && mouseX < x + TAB_WIDTH && mouseY >= y && mouseY < y + TAB_HEIGHT;
    }

    /** Survival inventory keeps main inventory (9..35) and hotbar (36..44); hides crafting/armor/offhand. */
    public static boolean isVisibleSlot(Slot slot) {
        return slot.index >= 9 && slot.index <= 44;
    }

    public static void renderStatsBackground(GuiGraphics graphics, int leftPos, int topPos) {
        int y = topPos + STATS_TOP_OFFSET - STATS_PANEL_TOP;
        graphics.blit(STATS_GUI, leftPos - 6, y, 0.0F, 0.0F, 256, 256, 256, 256);
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            PlayerFaceRenderer.draw(graphics, minecraft.player.getSkin(), leftPos + 45, topPos - 20, 32);
        }
        for (int i = 0; i < STAT_ICONS.length; i++) {
            int col = i % 3;
            int row = i / 3;
            graphics.blit(STAT_ICONS[i], leftPos - 6 + CELL_X + col * CELL_STRIDE,
                    topPos - 90 + CELL_Y + row * CELL_STRIDE, 0.0F, 0.0F, CELL_SIZE, CELL_SIZE,
                    CELL_SIZE, CELL_SIZE);
        }
    }

    public static void renderStatsTooltip(GuiGraphics graphics, int leftPos, int topPos, int mouseX, int mouseY) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) return;
        for (int i = 0; i < STAT_ICONS.length; i++) {
            int col = i % 3;
            int row = i / 3;
            int x = leftPos - 6 + CELL_X + col * CELL_STRIDE;
            int y = topPos - 90 + CELL_Y + row * CELL_STRIDE;
            if (mouseX >= x && mouseX < x + CELL_SIZE && mouseY >= y && mouseY < y + CELL_SIZE) {
                graphics.renderComponentTooltip(minecraft.font, branchTooltip(i, player), mouseX, mouseY);
                return;
            }
        }
        int faceX = leftPos + 45;
        int faceY = topPos - 20;
        if (mouseX >= faceX && mouseX < faceX + 32 && mouseY >= faceY && mouseY < faceY + 32) {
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
        for (int branch = 0; branch < STAT_ICONS.length; branch++) {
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

    /** Draws the inactive tab before the panel so the panel covers its bottom edge, like Creative. */
    public static void renderUnselectedTab(GuiGraphics graphics, int leftPos, int topPos, boolean statsActive) {
        int y = tabY(topPos, statsActive);
        if (statsActive) {
            renderTab(graphics, inventoryTabX(leftPos), y, playerHead(), 0, false);
        } else {
            renderTab(graphics, statsTabX(leftPos), y, new ItemStack(Items.WRITABLE_BOOK), 1, false);
        }
    }

    /** Draws the active tab after the panel so its bottom edge overlaps the panel seam, like Creative. */
    public static void renderSelectedTab(GuiGraphics graphics, int leftPos, int topPos, boolean statsActive) {
        int y = tabY(topPos, statsActive);
        if (statsActive) {
            renderTab(graphics, statsTabX(leftPos), y, new ItemStack(Items.WRITABLE_BOOK), 1, true);
        } else {
            renderTab(graphics, inventoryTabX(leftPos), y, playerHead(), 0, true);
        }
    }

    private static ItemStack playerHead() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
        stack.set(DataComponents.PROFILE, new ResolvableProfile(minecraft.player.getGameProfile()));
        return stack;
    }

    private static void renderTab(GuiGraphics graphics, int x, int y, ItemStack icon, int column, boolean selected) {
        ResourceLocation sprite = ResourceLocation.withDefaultNamespace(
                "container/creative_inventory/tab_top_"
                        + (selected ? "selected_" : "unselected_") + (column + 1));
        graphics.blitSprite(sprite, x, y, TAB_WIDTH, TAB_HEIGHT);
        if (icon.isEmpty()) return;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 100.0F);
        graphics.renderItem(icon, x + 5, y + 8 + (selected ? 1 : -1));
        graphics.pose().popPose();
    }
}
