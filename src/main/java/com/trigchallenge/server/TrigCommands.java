package com.trigchallenge.server;

import com.mojang.brigadier.CommandDispatcher;
import com.trigchallenge.config.TrigConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class TrigCommands {
    private TrigCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, TrigManager manager) {
        dispatcher.register(Commands.literal("trig")
                .then(Commands.literal("toggle")
                        .executes(ctx -> togglePlayer(ctx.getSource(), ctx.getSource().getPlayerOrException(), manager))
                        .then(Commands.argument("player", EntityArgument.player())
                                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                .executes(ctx -> togglePlayer(
                                        ctx.getSource(),
                                        EntityArgument.getPlayer(ctx, "player"),
                                        manager
                                ))
                        )
                )
                .then(Commands.literal("config")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            manager.sendConfigScreen(player);
                            return 1;
                        })
                )
                .then(Commands.literal("reload")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(ctx -> {
                            TrigConfig.load();
                            ctx.getSource().sendSuccess(
                                    () -> Component.translatable("command.trigchallenge.reloaded"),
                                    true
                            );
                            return 1;
                        })
                )
                .then(Commands.literal("test")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(ctx -> {
                            manager.startChallenge(ctx.getSource().getPlayerOrException());
                            return 1;
                        })
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> {
                                    manager.startChallenge(EntityArgument.getPlayer(ctx, "player"));
                                    return 1;
                                })
                        )
                )
        );
    }

    private static int togglePlayer(CommandSourceStack source, ServerPlayer target, TrigManager manager) {
        if (manager.hasActiveChallenge(target.getUUID())) {
            source.sendFailure(Component.literal("Нельзя выключить мод во время активного теста!"));
            return 0;
        }

        boolean enabled = manager.playerState().toggle(target.getUUID());
        String key = enabled ? "command.trigchallenge.toggled_on" : "command.trigchallenge.toggled_off";
        source.sendSuccess(() -> Component.translatable(key, target.getName()), true);
        return 1;
    }
}