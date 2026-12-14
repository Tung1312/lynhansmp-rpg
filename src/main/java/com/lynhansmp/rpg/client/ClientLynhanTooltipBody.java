package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.tooltip.TooltipData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;

/** Two-column stats, spell icon grid, and legacy skills/passives, wrapped within data width. */
public final class ClientLynhanTooltipBody implements ClientTooltipComponent {
    private static final int LINE_HEIGHT = 10;
    private static final int STAT_GAP = 12;
    private static final int ABILITY_INDENT = 8;
    private static final int SEPARATOR_HEIGHT = 7;
    private static final int SPELL_ICON_SIZE = 16;
    private static final int SPELL_GAP = 4;
    private static final int SPELL_COLUMNS = 8;
    private static final int SPELL_GRID_GAP = 3;
    private static final int SPELL_DETAIL_GAP = 4;

    private final LynhanTooltipBody body;
    private Layout layout;
    private Font layoutFont;

    public ClientLynhanTooltipBody(LynhanTooltipBody body) {
        this.body = body;
    }

    @Override
    public int getWidth(Font font) {
        int width = body.data().width();
        return width > 0 ? width : layout(font).width;
    }

    @Override
    public int getHeight() {
        return layout(Minecraft.getInstance().font).height;
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffer) {
        Layout layout = layout(font);
        for (TextLine line : layout.lines) {
            drawLine(font, line.sequence, x + line.dx, y + line.dy, matrix, buffer);
        }
        int width = contentWidth(layout);
        for (StatLine row : layout.stats) {
            for (int i = 0; i < row.labels.size(); i++) {
                drawLine(font, row.labels.get(i), x, y + row.dy + i * LINE_HEIGHT, matrix, buffer);
            }
            int valueX = x + width - font.width(row.value);
            drawLine(font, row.value, valueX, y + row.dy, matrix, buffer);
        }
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        Layout layout = layout(font);
        int width = contentWidth(layout);
        if (width <= 0) return;
        for (int dy : layout.separators) {
            drawSeparator(graphics, x, y + dy, width);
        }
        if (layout.spellGridY >= 0 && !body.spells().isEmpty()) {
            renderSpellGrid(graphics, x, y, width, layout);
        }
    }

    private void renderSpellGrid(GuiGraphics graphics, int x, int y, int width, Layout layout) {
        List<SpellEntry> spells = body.spells();
        int count = spells.size();
        int selected = Math.floorMod(body.selectedSpell(), count);
        for (int i = 0; i < count; i++) {
            int row = i / SPELL_COLUMNS;
            int col = i % SPELL_COLUMNS;
            int rowCount = Math.min(SPELL_COLUMNS, count - row * SPELL_COLUMNS);
            int rowWidth = rowCount * SPELL_ICON_SIZE + Math.max(0, rowCount - 1) * SPELL_GAP;
            int startX = x + Math.max(0, (width - rowWidth) / 2);
            int iconX = startX + col * (SPELL_ICON_SIZE + SPELL_GAP);
            int iconY = y + layout.spellGridY + row * (SPELL_ICON_SIZE + SPELL_GAP);
            if (i == selected) {
                graphics.fill(iconX - 2, iconY - 2, iconX + SPELL_ICON_SIZE + 2, iconY + SPELL_ICON_SIZE + 2, 0x40FFFFFF);
                graphics.renderOutline(iconX - 2, iconY - 2, SPELL_ICON_SIZE + 4, SPELL_ICON_SIZE + 4,
                        0xFF000000 | body.data().accent().getValue());
            }
            var icon = spells.get(i).icon();
            if (icon != null) {
                graphics.blit(icon, iconX, iconY, 0.0F, 0.0F,
                        SPELL_ICON_SIZE, SPELL_ICON_SIZE, SPELL_ICON_SIZE, SPELL_ICON_SIZE);
            }
        }
    }

    private int contentWidth(Layout layout) {
        int captured = ObscureTooltipCenter.contentWidth();
        int width = body.data().width();
        return captured > 0 ? captured : width > 0 ? width : layout.width;
    }

    private static void drawLine(Font font, FormattedCharSequence sequence, int x, int y,
                                 Matrix4f matrix, MultiBufferSource.BufferSource buffer) {
        font.drawInBatch(sequence, (float) x, (float) y, 0xFFFFFFFF, true, matrix, buffer,
                Font.DisplayMode.NORMAL, 0, 0xF000F0);
    }

    private static void drawSeparator(GuiGraphics graphics, int x, int y, int width) {
        Matrix4f matrix = graphics.pose().last().pose();
        VertexConsumer consumer = graphics.bufferSource().getBuffer(RenderType.gui());
        int mid = width / 2;
        if (mid > 0) {
            horizontalQuad(consumer, matrix, x, y, x + mid, y + 1, 0x00FFFFFF, 0x60FFFFFF);
        }
        horizontalQuad(consumer, matrix, x + mid, y, x + width, y + 1, 0x60FFFFFF, 0x00FFFFFF);
        graphics.flush();
    }

    private static void horizontalQuad(VertexConsumer consumer, Matrix4f matrix,
                                       int x1, int y1, int x2, int y2, int leftColor, int rightColor) {
        consumer.addVertex(matrix, x1, y2, 0).setColor(leftColor);
        consumer.addVertex(matrix, x1, y1, 0).setColor(leftColor);
        consumer.addVertex(matrix, x2, y1, 0).setColor(rightColor);
        consumer.addVertex(matrix, x2, y2, 0).setColor(rightColor);
    }

    private Layout layout(Font font) {
        if (layout != null && layoutFont == font) return layout;
        Layout built = new Layout();
        TooltipData data = body.data();
        int maxWidth = data.width() > 0 ? data.width() : Integer.MAX_VALUE;

        for (Component line : body.autoStats()) {
            built.addWrapped(font, line, 0, maxWidth);
        }

        for (TooltipData.Stat stat : data.stats()) {
            Component label = stat.labelComponent();
            Component value = stat.valueComponent();
            int valueWidth = width(font, value);
            int availableLabel = Math.max(40, maxWidth - STAT_GAP - valueWidth);
            List<FormattedCharSequence> labels = width(font, label) <= availableLabel
                    ? List.of(sequence(label))
                    : font.split(label, availableLabel);
            FormattedCharSequence valueSequence = sequence(value);
            built.addStat(labels, valueSequence, statRowWidth(font, labels, valueWidth, maxWidth));
        }

        if (!body.spells().isEmpty()) {
            built.separator(built.y + 2);
            built.y += SEPARATOR_HEIGHT;
            Component title = Component.translatable("tooltip.lynhansmp_rpg.inscribed_spell")
                    .withStyle(ChatFormatting.BOLD)
                    .withStyle(Style.EMPTY.withColor(data.accent()));
            built.addWrapped(font, title, 0, maxWidth);
            addSpells(built, font, body.spells(), body.selectedSpell(), maxWidth);
        } else {
            boolean hasAbilities = !data.skills().isEmpty() || !data.passives().isEmpty();
            if (hasAbilities) {
                built.separator(built.y + 2);
                built.y += SEPARATOR_HEIGHT;
                addAbilities(built, font, data, "tooltip.lynhansmp_rpg.skills", data.skills(), maxWidth);
                if (!data.passives().isEmpty()) {
                    if (!data.skills().isEmpty()) built.y += 2;
                    addAbilities(built, font, data, "tooltip.lynhansmp_rpg.passives", data.passives(), maxWidth);
                }
            }
        }
        layout = built;
        layoutFont = font;
        return built;
    }

    private static void addSpells(Layout layout, Font font, List<SpellEntry> spells, int selected, int maxWidth) {
        int count = spells.size();
        int maxCols = Math.min(SPELL_COLUMNS, count);
        int rows = (count + SPELL_COLUMNS - 1) / SPELL_COLUMNS;
        int gridTop = layout.y + SPELL_GRID_GAP;
        int gridHeight = rows * SPELL_ICON_SIZE + Math.max(0, rows - 1) * SPELL_GAP;
        int gridWidth = maxCols * SPELL_ICON_SIZE + Math.max(0, maxCols - 1) * SPELL_GAP;
        layout.spellGridY = gridTop;
        layout.spellRows = rows;
        layout.width = Math.max(layout.width, gridWidth);
        layout.y = gridTop + gridHeight + SPELL_DETAIL_GAP;
        layout.height = Math.max(layout.height, layout.y);

        SpellEntry spell = spells.get(Math.floorMod(selected, count));
        Component name = Component.literal("» ").withStyle(ChatFormatting.DARK_GRAY)
                .append(spell.title().copy());
        layout.addWrapped(font, name, 0, maxWidth);
        if (spell.description() != null) {
            layout.addWrapped(font, spell.description().copy(), ABILITY_INDENT,
                    maxWidth - ABILITY_INDENT);
        }
        for (Component stat : spell.stats()) {
            layout.addWrapped(font, stat.copy(), ABILITY_INDENT,
                    maxWidth - ABILITY_INDENT);
        }
    }

    private static int statRowWidth(Font font, List<FormattedCharSequence> labels, int valueWidth, int maxWidth) {
        int maxLabel = 0;
        for (FormattedCharSequence label : labels) {
            maxLabel = Math.max(maxLabel, font.width(label));
        }
        return Math.min(maxWidth, maxLabel + STAT_GAP + valueWidth);
    }

    private static void addAbilities(Layout layout, Font font, TooltipData data,
                                     String titleKey, List<TooltipData.Ability> abilities, int maxWidth) {
        if (abilities.isEmpty()) return;
        Component title = Component.translatable(titleKey)
                .withStyle(ChatFormatting.BOLD)
                .withStyle(Style.EMPTY.withColor(data.accent()));
        layout.addWrapped(font, title, 0, maxWidth);
        for (int i = 0; i < abilities.size(); i++) {
            TooltipData.Ability ability = abilities.get(i);
            if (i > 0) layout.y += 2;
            Component name = Component.literal("» ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(ability.name().copy().withStyle(Style.EMPTY.withColor(data.accent())));
            layout.addWrapped(font, name, 0, maxWidth);
            for (Component line : ability.description()) {
                Component styled = line.getStyle().getColor() == null ? line.copy().withStyle(ChatFormatting.GRAY) : line.copy();
                layout.addWrapped(font, styled, ABILITY_INDENT, maxWidth - ABILITY_INDENT);
            }
            if (ability.meta() != null) {
                Component meta = ability.meta().copy().withStyle(ChatFormatting.DARK_GRAY);
                layout.addWrapped(font, meta, ABILITY_INDENT, maxWidth - ABILITY_INDENT);
            }
        }
    }

    private static int width(Font font, Component component) {
        return font.width(sequence(component));
    }

    private static FormattedCharSequence sequence(Component component) {
        return component.getVisualOrderText();
    }

    private static final class Layout {
        final List<TextLine> lines = new ArrayList<>();
        final List<StatLine> stats = new ArrayList<>();
        final List<Integer> separators = new ArrayList<>();
        int width;
        int height;
        int y;
        int spellGridY = -1;
        int spellRows;

        void addWrapped(Font font, Component component, int dx, int maxWidth) {
            if (component.getString().isEmpty()) {
                y += LINE_HEIGHT;
                height = y;
                return;
            }
            int textWidth = width(font, component);
            List<FormattedCharSequence> rows = textWidth <= maxWidth
                    ? List.of(sequence(component))
                    : font.split(component, Math.max(1, maxWidth));
            for (FormattedCharSequence row : rows) {
                lines.add(new TextLine(row, dx, y));
                width = Math.max(width, dx + font.width(row));
                y += LINE_HEIGHT;
                height = y;
            }
        }

        void addStat(List<FormattedCharSequence> labels, FormattedCharSequence value, int rowWidth) {
            stats.add(new StatLine(labels, value, y));
            width = Math.max(width, rowWidth);
            int rowHeight = LINE_HEIGHT * labels.size();
            y += rowHeight;
            height = y;
        }

        void separator(int atY) {
            separators.add(atY);
            height = Math.max(height, atY + 1);
        }
    }

    private record TextLine(FormattedCharSequence sequence, int dx, int dy) {}
    private record StatLine(List<FormattedCharSequence> labels, FormattedCharSequence value, int dy) {}
}
