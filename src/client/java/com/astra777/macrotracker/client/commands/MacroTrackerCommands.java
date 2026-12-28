package com.astra777.macrotracker.client.commands;

import com.astra777.macrotracker.client.MacroTrackerClient;
import com.astra777.macrotracker.client.config.MacroTrackerConfig;
import com.astra777.macrotracker.client.access.EntityFlagAccess;
import com.astra777.macrotracker.client.utilities.MacroTrackerMessages;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.entity.Entity;

import java.util.Map;

public class MacroTrackerCommands {
        public static void register(MacroTrackerConfig config) {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, _) -> {

            var listCommand = ClientCommands.literal("list")
                .executes(commandContext -> {
                    commandContext.getSource().sendFeedback(Component.literal(""));
                    MacroTrackerMessages.sendPrefixedMessage(
                        commandContext.getSource(),
                        Component.literal("Your tracked macroers:")
                            .withStyle(ChatFormatting.RED)
                    );

                    Map<String, String> trackedPlayers = config.getTrackedPlayers();

                    if (!trackedPlayers.isEmpty()) {
                        for (Map.Entry<String, String> entry : trackedPlayers.entrySet()) {
                            String name = entry.getKey();
                            String comment = entry.getValue();
                            commandContext.getSource().sendFeedback(
                                Component.empty()
                                    .append(Component.literal(" » ")
                                        .withStyle(ChatFormatting.DARK_GRAY))
                                    .append(Component.literal(name)
                                        .withStyle(style -> style
                                           .withColor(ChatFormatting.GRAY)
                                           .withUnderlined(true)
                                           .withClickEvent(
                                               new ClickEvent.RunCommand("/pv " + name)
                                           )
                                           .withHoverEvent(
                                               new HoverEvent.ShowText(
                                                   Component.literal("Click to PV " + name + " (requires a PV mod)")
                                               )
                                           )
                                        ))
                                    .append(Component.literal(": ")
                                        .withStyle(ChatFormatting.GRAY))
                                    .append(Component.literal(comment)
                                        .withStyle(ChatFormatting.WHITE))
                            );
                        }
                        commandContext.getSource().sendFeedback(Component.literal(""));
                    } else {
                        commandContext.getSource().sendFeedback(
                            Component.literal("No tracked macroers! Add some with /mt add <name> <comment>!\n")
                                .withStyle(ChatFormatting.GRAY)
                        );
                    }

                    return 1;
                });

            var addCommand = ClientCommands.literal("add")
                .then(ClientCommands.argument("name", StringArgumentType.word())
                    .suggests(((commandContext, suggestionsBuilder) -> {
                        commandContext.getSource().getOnlinePlayerNames().stream()
                            .filter(name -> !name.startsWith("!"))
                            .forEach(suggestionsBuilder::suggest);
                        return suggestionsBuilder.buildFuture();
                    }))
                .then(ClientCommands.argument("comment", StringArgumentType.greedyString())
                .executes(commandContext -> {
                    String name = StringArgumentType.getString(commandContext, "name");
                    String comment = StringArgumentType.getString(commandContext, "comment");
                    config.addTrackedPlayer(name, comment);

                    MacroTrackerMessages.sendPrefixedMessage(
                        commandContext.getSource(),
                        Component.literal("Added " + name + " to your tracked players!")
                            .withStyle(ChatFormatting.GREEN)
                    );
                    return 1;
                })));

            var removeCommand = ClientCommands.literal("remove")
                .then(ClientCommands.argument("name", StringArgumentType.word())
                    .suggests(((_, suggestionsBuilder) -> {
                        config.getTrackedPlayers().keySet().forEach(suggestionsBuilder::suggest);
                        return suggestionsBuilder.buildFuture();
                    }))
                .executes(commandContext -> {
                    String name = StringArgumentType.getString(commandContext, "name");
                    boolean wasRemoved = config.removeTrackedPlayer(name);

                    if (wasRemoved) {
                        MacroTrackerMessages.sendPrefixedMessage(
                           commandContext.getSource(),
                           Component.literal("Removed " + name + " from your tracked players!")
                               .withStyle(ChatFormatting.GREEN)
                        );
                    } else {
                        MacroTrackerMessages.sendPrefixedMessage(
                            commandContext.getSource(),
                            Component.literal("This player isn't tracked!")
                                .withStyle(ChatFormatting.RED)
                        );
                    }
                    return 1;
                }));

            LiteralCommandNode<FabricClientCommandSource> node =
                ClientCommands.literal("mt")
                    .then(listCommand)
                    .then(addCommand)
                    .then(removeCommand)
                    .build();

            dispatcher.getRoot().addChild(node);
            dispatcher.register(ClientCommands.literal("macrotracker").redirect(node));
        });
    }
}
