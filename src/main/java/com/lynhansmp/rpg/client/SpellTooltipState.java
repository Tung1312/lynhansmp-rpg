package com.lynhansmp.rpg.client;

import net.minecraft.Util;
import net.minecraft.world.item.ItemStack;

/** Tracks which spell is selected in the currently hovered spellbook tooltip. */
public final class SpellTooltipState {
    private static final long FRESH_MS = 1000;
    private static ItemStack activeStack = ItemStack.EMPTY;
    private static int spellCount;
    private static int selected;
    private static long lastSeen;

    private SpellTooltipState() {}

    public static int update(ItemStack stack, int count) {
        long now = Util.getMillis();
        boolean same = !activeStack.isEmpty()
                && ItemStack.isSameItemSameComponents(activeStack, stack)
                && spellCount == count
                && now - lastSeen <= FRESH_MS;
        if (!same) selected = 0;
        activeStack = stack.copyWithCount(1);
        spellCount = count;
        lastSeen = now;
        if (selected >= count) selected = 0;
        return selected;
    }

    public static void clear() {
        activeStack = ItemStack.EMPTY;
        spellCount = 0;
        selected = 0;
        lastSeen = 0;
    }

    public static boolean next() {
        long now = Util.getMillis();
        if (spellCount <= 0 || now - lastSeen > FRESH_MS) return false;
        selected = Math.floorMod(selected + 1, spellCount);
        lastSeen = now;
        return true;
    }
}
