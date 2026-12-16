package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.tooltip.TooltipData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/** Auto-sized two-column stats, spell icon grid, and legacy skills/passives. */
public final class ClientLynhanTooltipBody implements ClientTooltipComponent {
    private static final int LINE_HEIGHT = 10;
    private static final int STAT_GAP = 12;
    private static final int ABILITY_INDENT = 8;
    private static final int SEPARATOR_HEIGHT = 7;
    private static final int SPELL_ICON_SIZE = 16;
    private static final int SPELL_GAP = 4;
    private static final int SPELL_COLUMNS = 6;
    private static final int SPELL_GRID_GAP = 3;
    private static final int SPELL_DETAIL_GAP = 4;
    private static final int SPELL_ROW_PADDING = 3;
    private static final int SPELL_ICON_LEFT_PADDING = 2;
    private static final int UNLEARNED_ICON_BOTTOM_PADDING = 4;
    private static final int SECTION_PADDING = 4;
    private static final ResourceLocation LOCK_ICON =
            ResourceLocation.fromNamespaceAndPath("lynhansmp_rpg", "texture/tooltips/qmark.png");

    private final LynhanTooltipBody body;
    private Layout layout;
    private Font layoutFont;

    public ClientLynhanTooltipBody(LynhanTooltipBody body) {
        this.body = body;
    }

    @Override
    public int getWidth(Font font) {
        int width = layout(font).width;
        int override = body.data().width();
        return override > 0 ? Math.max(width, override) : width;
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
        for (CenteredLine line : layout.centeredLines) {
            int lineX = x + Math.max(0, (width - font.width(line.sequence)) / 2);
            drawLine(font, line.sequence, lineX, y + line.dy, matrix, buffer);
        }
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
            TooltipSeparator.draw(graphics, x, y + dy, width);
        }
        if (layout.spellGridY >= 0 && !body.spells().isEmpty()) {
            renderSpellGrid(graphics, x, y, width, layout);
        }
        for (ImbuedIcon imbued : layout.imbuedIcons) {
            ResourceLocation icon = imbued.unlearned()
                    ? GrayscaleSpellIcons.get(imbued.icon())
                    : imbued.icon();
            if (imbued.icon() != null) {
                graphics.renderOutline(x + imbued.dx() - 2, y + imbued.dy() - 2,
                        SPELL_ICON_SIZE + 4, SPELL_ICON_SIZE + 4, imbued.color());
            }
            if (icon != null) {
                graphics.blit(icon, x + imbued.dx(), y + imbued.dy(), 0.0F, 0.0F,
                        SPELL_ICON_SIZE, SPELL_ICON_SIZE, SPELL_ICON_SIZE, SPELL_ICON_SIZE);
            }
            if (imbued.unlearned()) {
                blitLockIcon(graphics, x + imbued.dx(), y + imbued.dy());
            }
        }
        for (RowBadge badge : layout.rowBadges) {
            int dx = badge.alignRight()
                    ? Math.max(0, width - TagBadgeRenderer.badgeWidth(badge.kind(), badge.name()))
                    : badge.dx();
            TagBadgeRenderer.renderAt(graphics, badge.kind(), badge.name(), x + dx, y + badge.dy());
        }
    }

    private void renderSpellGrid(GuiGraphics graphics, int x, int y, int width, Layout layout) {
        List<SpellEntry> spells = body.spells();
        int count = spells.size();
        int selected = body.selectedSpell();
        if (selected < 0 || selected >= count) selected = -1;
        int columns = Math.max(1, layout.spellCols);
        for (int i = 0; i < count; i++) {
            int row = i / columns;
            int col = i % columns;
            int rowCount = Math.min(columns, count - row * columns);
            int rowWidth = rowCount * SPELL_ICON_SIZE + Math.max(0, rowCount - 1) * SPELL_GAP;
            int startX = x + Math.max(0, (width - rowWidth) / 2);
            int iconX = startX + col * (SPELL_ICON_SIZE + SPELL_GAP);
            int iconY = y + layout.spellGridY + row * (SPELL_ICON_SIZE + SPELL_GAP);
            if (i == selected) {
                graphics.fill(iconX - 2, iconY - 2, iconX + SPELL_ICON_SIZE + 2, iconY + SPELL_ICON_SIZE + 2, 0x40FFFFFF);
                graphics.renderOutline(iconX - 2, iconY - 2, SPELL_ICON_SIZE + 4, SPELL_ICON_SIZE + 4,
                        0xFF000000 | body.data().accent().getValue());
            }
            SpellEntry spell = spells.get(i);
            ResourceLocation icon = spell.unlearned()
                    ? GrayscaleSpellIcons.get(spell.icon())
                    : spell.icon();
            if (icon != null) {
                graphics.blit(icon, iconX, iconY, 0.0F, 0.0F,
                        SPELL_ICON_SIZE, SPELL_ICON_SIZE, SPELL_ICON_SIZE, SPELL_ICON_SIZE);
            }
            if (spell.unlearned()) {
                blitLockIcon(graphics, iconX, iconY);
            }
        }
    }

    private static void blitLockIcon(GuiGraphics graphics, int x, int y) {
        graphics.blit(LOCK_ICON, x, y, 0.0F, 0.0F,
                SPELL_ICON_SIZE, SPELL_ICON_SIZE, SPELL_ICON_SIZE, SPELL_ICON_SIZE);
    }

    private int contentWidth(Layout layout) {
        int captured = ObscureTooltipCenter.contentWidth();
        if (captured > 0) return captured;
        int override = body.data().width();
        return override > 0 ? Math.max(layout.width, override) : layout.width;
    }

    private static void drawLine(Font font, FormattedCharSequence sequence, int x, int y,
                                 Matrix4f matrix, MultiBufferSource.BufferSource buffer) {
        font.drawInBatch(sequence, (float) x, (float) y, 0xFFFFFFFF, true, matrix, buffer,
                Font.DisplayMode.NORMAL, 0, 0xF000F0);
    }

    private Layout layout(Font font) {
        if (layout != null && layoutFont == font) return layout;
        TooltipData data = body.data();
        Layout built;
        if (data.passive().isEmpty()) {
            built = buildLayout(font, 0);
        } else {
            Layout measured = buildLayout(font, 0);
            int passiveWidth = measured.width;
            if (data.width() > 0) passiveWidth = Math.max(passiveWidth, data.width());
            if (passiveWidth <= 0) passiveWidth = maxContentWidth(data);
            built = buildLayout(font, Math.max(1, passiveWidth));
            built.width = Math.max(built.width, passiveWidth);
        }
        layout = built;
        layoutFont = font;
        return built;
    }

    private Layout buildLayout(Font font, int passiveWidth) {
        Layout built = new Layout();
        TooltipData data = body.data();
        int maxWidth = maxContentWidth(data);
        TextColor accent = body.accent();

        for (Component line : body.autoStats()) {
            built.addText(font, line, 0, maxWidth);
        }
        for (Component note : body.abilityLines()) {
            built.addText(font, note.copy(), 0, maxWidth);
        }

        for (TooltipData.Stat stat : body.stats()) {
            Component label = stat.labelComponent();
            FormattedCharSequence value = sequence(stat.valueComponent());
            int valueWidth = font.width(value);
            int availableLabel = Math.max(1, maxWidth - STAT_GAP - valueWidth);
            List<FormattedCharSequence> labels = font.width(sequence(label)) <= availableLabel
                    ? List.of(sequence(label))
                    : font.split(label, availableLabel);
            built.addStat(labels, value, statRowWidth(font, labels, valueWidth, maxWidth));
        }
        if (!body.stats().isEmpty()) {
            built.y += SECTION_PADDING;
        }

        if (passiveWidth > 0 && !data.passive().isEmpty()) {
            for (Component line : data.passive()) {
                Component bullet = Component.literal("✦ ").withStyle(Style.EMPTY.withColor(accent))
                        .append(line.copy());
                built.addFixedWidthText(font, bullet, passiveWidth);
            }
            built.y += SECTION_PADDING;
        }

        if (body.enchantmentLine() != null) {
            built.addText(font, body.enchantmentLine().copy(), 0, maxWidth);
            built.y += SECTION_PADDING;
        }

        boolean hasSpells = !body.spells().isEmpty();
        boolean hasImbue = !body.imbueLines().isEmpty();
        boolean hasAbilities = !hasSpells && !hasImbue && (!data.skills().isEmpty() || !data.passives().isEmpty());
        boolean spellbookGrid = hasSpells && "spellbook".equals(data.type());
        boolean hasImbuedSection = !spellbookGrid && (hasSpells || hasImbue);
        if (spellbookGrid || hasImbuedSection || hasAbilities) {
            built.separator(built.y + 2);
            built.y += SEPARATOR_HEIGHT;
        }
        if (spellbookGrid) {
            addSpells(built, font, body.spells(), body.selectedSpell(), maxWidth);
        } else if (hasImbuedSection) {
            for (Component line : body.imbueLines()) {
                built.addCentered(font, line.copy(), maxWidth);
            }
            if (hasImbue && hasSpells) built.y += 2;
            if (hasSpells) addImbuedSpells(built, font, accent, body.spells(), maxWidth);
        } else if (hasAbilities) {
            addAbilities(built, font, accent, "tooltip.lynhansmp_rpg.skills", data.skills(), maxWidth);
            if (!data.passives().isEmpty()) {
                if (!data.skills().isEmpty()) built.y += 2;
                addAbilities(built, font, accent, "tooltip.lynhansmp_rpg.passives", data.passives(), maxWidth);
            }
        }

        return built;
    }

    private static void addSpells(Layout layout, Font font, List<SpellEntry> spells, int selected, int maxWidth) {
        int count = spells.size();
        int maxFit = Math.max(1, (maxWidth + SPELL_GAP) / (SPELL_ICON_SIZE + SPELL_GAP));
        int columns = Math.min(Math.min(SPELL_COLUMNS, count), maxFit);
        int rows = (count + columns - 1) / columns;
        int gridTop = layout.y + SPELL_GRID_GAP;
        int gridHeight = rows * SPELL_ICON_SIZE + Math.max(0, rows - 1) * SPELL_GAP;
        int gridWidth = columns * SPELL_ICON_SIZE + Math.max(0, columns - 1) * SPELL_GAP;
        layout.spellGridY = gridTop;
        layout.spellRows = rows;
        layout.spellCols = columns;
        layout.width = Math.max(layout.width, gridWidth);
        layout.y = gridTop + gridHeight + SPELL_DETAIL_GAP;
        layout.height = Math.max(layout.height, layout.y);

        if (selected < 0 || selected >= count) return;
        SpellEntry spell = spells.get(selected);
        int detailTop = layout.y;
        if (spell.unlearned()) {
            layout.y = layout.addTextAt(font, spell.title().copy(), 0, detailTop, maxWidth);
            layout.height = Math.max(layout.height, layout.y);
            return;
        }
        int schoolWidth = spell.school() == null ? 0 : TagBadgeRenderer.badgeWidth("school", spell.school());
        int gap = schoolWidth > 0 ? 4 : 0;
        int titleMaxWidth = Math.max(1, maxWidth - schoolWidth - gap);
        int titleWidth = maxLineWidth(font, spell.title(), titleMaxWidth);
        int titleBottom = layout.addTextAt(font, spell.title().copy(), 0, detailTop, titleMaxWidth);
        layout.y = titleBottom;
        layout.height = Math.max(layout.height, layout.y);
        if (schoolWidth > 0) {
            layout.width = Math.max(layout.width, titleWidth + gap + schoolWidth);
            layout.rowBadges.add(new RowBadge("school", spell.school(), 0, detailTop, true));
            layout.height = Math.max(layout.height, detailTop + TagBadgeRenderer.HEIGHT);
        }
        int statsY = layout.y;
        for (SpellEntry.Stat stat : spell.stats()) {
            statsY = addSpellStat(layout, font, stat, statsY, maxWidth);
        }
        layout.y = statsY;
        layout.height = Math.max(layout.height, layout.y);
        if (SpellDescriptionToggle.isEnabled() && spell.description() != null) {
            layout.addText(font, spell.description().copy(), ABILITY_INDENT, maxWidth);
        }
    }

    private static void addImbuedSpells(Layout layout, Font font, TextColor accent,
                                        List<SpellEntry> spells, int maxWidth) {
        int iconX = SPELL_ICON_LEFT_PADDING;
        int nameX = iconX + SPELL_ICON_SIZE + 4;
        for (int i = 0; i < spells.size(); i++) {
            if (i > 0) layout.y += 4;
            SpellEntry spell = spells.get(i);
            int rowTop = layout.y;
            int borderColor = spellColor(spell.title(), accent);
            layout.imbuedIcons.add(new ImbuedIcon(spell.icon(), iconX, rowTop, borderColor, spell.unlearned()));
            int titleBottom = layout.addTextAt(font, spell.title().copy(), nameX, rowTop, maxWidth);
            int bottom = Math.max(titleBottom, rowTop + SPELL_ICON_SIZE);
            if (spell.unlearned()) {
                bottom += UNLEARNED_ICON_BOTTOM_PADDING;
            } else {
                int schoolWidth = spell.school() == null ? 0 : TagBadgeRenderer.badgeWidth("school", spell.school());
                if (schoolWidth > 0) {
                    int tagY = Math.max(rowTop + LINE_HEIGHT, titleBottom);
                    layout.width = Math.max(layout.width, schoolWidth);
                    layout.rowBadges.add(new RowBadge("school", spell.school(), 0, tagY, true));
                    bottom = Math.max(bottom, tagY + LINE_HEIGHT);
                }
                bottom += SPELL_ROW_PADDING;
                if (SpellDescriptionToggle.isEnabled() && spell.description() != null) {
                    Component description = spell.description().copy().withStyle(ChatFormatting.DARK_GRAY);
                    bottom = layout.addTextAt(font, description, 0, bottom, maxWidth);
                }
                for (SpellEntry.Stat stat : spell.stats()) {
                    bottom = addSpellStat(layout, font, stat, bottom, maxWidth);
                }
            }
            layout.y = bottom;
            layout.height = Math.max(layout.height, layout.y);
        }
    }

    private static int spellColor(Component title, TextColor fallback) {
        TextColor color = firstColor(title);
        return 0xFF000000 | (color != null ? color.getValue() : fallback.getValue());
    }

    @Nullable
    private static TextColor firstColor(Component component) {
        TextColor color = component.getStyle().getColor();
        if (color != null) return color;
        for (Component sibling : component.getSiblings()) {
            color = firstColor(sibling);
            if (color != null) return color;
        }
        return null;
    }

    private static int addSpellStat(Layout layout, Font font, SpellEntry.Stat stat, int startY, int maxWidth) {
        if (stat.value() == null) {
            return layout.addTextAt(font, stat.label().copy(), 0, startY, maxWidth);
        }
        Component label = stat.label();
        FormattedCharSequence value = sequence(stat.value());
        int valueWidth = font.width(value);
        int availableLabel = Math.max(1, maxWidth - STAT_GAP - valueWidth);
        List<FormattedCharSequence> labels = font.width(sequence(label)) <= availableLabel
                ? List.of(sequence(label))
                : font.split(label, availableLabel);
        layout.addStatAt(labels, value, startY, statRowWidth(font, labels, valueWidth, maxWidth));
        return startY + LINE_HEIGHT * labels.size();
    }

    private static void addAbilities(Layout layout, Font font, TextColor accent,
                                     String titleKey, List<TooltipData.Ability> abilities, int maxWidth) {
        if (abilities.isEmpty()) return;
        Component title = Component.translatable(titleKey)
                .withStyle(ChatFormatting.BOLD)
                .withStyle(Style.EMPTY.withColor(accent));
        layout.addText(font, title, 0, maxWidth);
        for (int i = 0; i < abilities.size(); i++) {
            TooltipData.Ability ability = abilities.get(i);
            if (i > 0) layout.y += 2;
            Component name = Component.literal("» ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(ability.name().copy().withStyle(Style.EMPTY.withColor(accent)));
            layout.addText(font, name, 0, maxWidth);
            for (Component line : ability.description()) {
                Component styled = line.getStyle().getColor() == null ? line.copy().withStyle(ChatFormatting.GRAY) : line.copy();
                layout.addText(font, styled, ABILITY_INDENT, maxWidth);
            }
            if (ability.meta() != null) {
                Component meta = ability.meta().copy().withStyle(ChatFormatting.DARK_GRAY);
                layout.addText(font, meta, ABILITY_INDENT, maxWidth);
            }
        }
    }

    private static int statRowWidth(Font font, List<FormattedCharSequence> labels, int valueWidth, int maxWidth) {
        int maxLabel = 0;
        for (FormattedCharSequence label : labels) {
            maxLabel = Math.max(maxLabel, font.width(label));
        }
        return Math.min(maxWidth, maxLabel + STAT_GAP + valueWidth);
    }

    private static int maxContentWidth(TooltipData data) {
        if (data.width() > 0) return data.width();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getWindow() == null) return Integer.MAX_VALUE;
        return Math.max(1, minecraft.getWindow().getGuiScaledWidth() / 3);
    }

    private static int maxLineWidth(Font font, Component component, int maxWidth) {
        if (font.width(sequence(component)) <= maxWidth) {
            return font.width(sequence(component));
        }
        int width = 0;
        for (FormattedCharSequence row : font.split(component, Math.max(1, maxWidth))) {
            width = Math.max(width, font.width(row));
        }
        return width;
    }

    private static FormattedCharSequence sequence(Component component) {
        return component.getVisualOrderText();
    }

    private static final class Layout {
        final List<TextLine> lines = new ArrayList<>();
        final List<CenteredLine> centeredLines = new ArrayList<>();
        final List<StatLine> stats = new ArrayList<>();
        final List<Integer> separators = new ArrayList<>();
        final List<ImbuedIcon> imbuedIcons = new ArrayList<>();
        final List<RowBadge> rowBadges = new ArrayList<>();
        int width;
        int height;
        int y;
        int spellGridY = -1;
        int spellRows;
        int spellCols = SPELL_COLUMNS;

        void addText(Font font, Component component, int dx, int maxWidth) {
            y = addTextAt(font, component, dx, y, maxWidth);
            height = Math.max(height, y);
        }

        void addFixedWidthText(Font font, Component component, int maxWidth) {
            y = addTextAt(font, component, 0, y, maxWidth, false);
            height = Math.max(height, y);
        }

        void addCentered(Font font, Component component, int maxWidth) {
            int available = Math.max(1, maxWidth);
            int textWidth = font.width(sequence(component));
            List<FormattedCharSequence> rows = textWidth <= available
                    ? List.of(sequence(component))
                    : font.split(component, available);
            for (FormattedCharSequence row : rows) {
                centeredLines.add(new CenteredLine(row, y));
                width = Math.max(width, font.width(row));
                y += LINE_HEIGHT;
            }
            height = Math.max(height, y);
        }

        int addTextAt(Font font, Component component, int dx, int startY, int maxWidth) {
            return addTextAt(font, component, dx, startY, maxWidth, true);
        }

        int addTextAt(Font font, Component component, int dx, int startY, int maxWidth, boolean trackWidth) {
            if (component.getString().isEmpty()) {
                height = Math.max(height, startY + LINE_HEIGHT);
                return startY + LINE_HEIGHT;
            }
            int available = Math.max(1, maxWidth - dx);
            int textWidth = font.width(sequence(component));
            List<FormattedCharSequence> rows = textWidth <= available
                    ? List.of(sequence(component))
                    : font.split(component, available);
            int lineY = startY;
            for (FormattedCharSequence row : rows) {
                lines.add(new TextLine(row, dx, lineY));
                if (trackWidth) width = Math.max(width, dx + font.width(row));
                lineY += LINE_HEIGHT;
            }
            height = Math.max(height, lineY);
            return lineY;
        }

        void addRawLine(Font font, FormattedCharSequence row, int dx, int dy) {
            lines.add(new TextLine(row, dx, dy));
            width = Math.max(width, dx + font.width(row));
            height = Math.max(height, dy + LINE_HEIGHT);
        }

        void addStat(List<FormattedCharSequence> labels, FormattedCharSequence value, int rowWidth) {
            addStatAt(labels, value, y, rowWidth);
            y += LINE_HEIGHT * labels.size();
            height = Math.max(height, y);
        }

        void addStatAt(List<FormattedCharSequence> labels, FormattedCharSequence value, int atY, int rowWidth) {
            stats.add(new StatLine(labels, value, atY));
            width = Math.max(width, rowWidth);
            height = Math.max(height, atY + LINE_HEIGHT * labels.size());
        }

        void separator(int atY) {
            separators.add(atY);
            height = Math.max(height, atY + 1);
        }
    }

    private record TextLine(FormattedCharSequence sequence, int dx, int dy) {}
    private record CenteredLine(FormattedCharSequence sequence, int dy) {}
    private record StatLine(List<FormattedCharSequence> labels, FormattedCharSequence value, int dy) {}
    private record ImbuedIcon(@org.jetbrains.annotations.Nullable ResourceLocation icon, int dx, int dy,
                              int color, boolean unlearned) {}
    private record RowBadge(String kind, String name, int dx, int dy, boolean alignRight) {}
}
