package com.lynhansmp.rpg.client;

import com.lynhansmp.rpg.LynhanSmpRpg;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import org.lwjgl.glfw.GLFW;

/** Cycles the selected spell when Ctrl is pressed while a spellbook tooltip is visible. */
@EventBusSubscriber(modid = LynhanSmpRpg.MOD_ID, value = Dist.CLIENT)
public final class SpellKeyHandler {
    private SpellKeyHandler() {}

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        if (event.getAction() != GLFW.GLFW_PRESS) return;
        int key = event.getKey();
        if (key == GLFW.GLFW_KEY_F9) {
            SpellDescriptionToggle.toggle();
            return;
        }
        if (key != GLFW.GLFW_KEY_LEFT_CONTROL && key != GLFW.GLFW_KEY_RIGHT_CONTROL) return;
        SpellTooltipState.next();
    }
}
