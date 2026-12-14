package com.lynhansmp.rpg.client;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** One spell shown in a spellbook tooltip. */
public record SpellEntry(ResourceLocation icon, Component title, @Nullable Component description, List<Component> stats) {}
