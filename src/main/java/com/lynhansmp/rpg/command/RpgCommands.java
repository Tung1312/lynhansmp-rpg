package com.lynhansmp.rpg.command;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.data.ClassItemRestrictions;
import com.lynhansmp.rpg.data.ModAttachments;
import com.lynhansmp.rpg.data.RpgClasses;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Registers the /rpg class commands. */
public final class RpgCommands {
    private RpgCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("rpg")
                .then(Commands.literal("class")
                        .then(Commands.literal("set")
                                .then(Commands.argument("class", StringArgumentType.word())
                                        .suggests((context, builder) -> {
                                            RpgClasses.ids().forEach(builder::suggest);
                                            return builder.buildFuture();
                                        })
                                        .executes(context -> {
                                            ServerPlayer player = context.getSource().getPlayerOrException();
                                            String raw = StringArgumentType.getString(context, "class");
                                            RpgClasses.ClassDef clazz = RpgClasses.find(raw);
                                            if (clazz == null) {
                                                context.getSource().sendFailure(Component.translatable(
                                                        "command.lynhansmp_rpg.class.unknown", raw));
                                                return 0;
                                            }
                                            player.setData(ModAttachments.PLAYER_CLASS.get(), clazz.id());
                                            player.syncData(ModAttachments.PLAYER_CLASS.get());
                                            ClassItemRestrictions.enforceEquipped(player);
                                            context.getSource().sendSuccess(() -> Component.translatable(
                                                    "command.lynhansmp_rpg.class.set", clazz.name()), true);
                                            return 1;
                                        })))));
    }
}
