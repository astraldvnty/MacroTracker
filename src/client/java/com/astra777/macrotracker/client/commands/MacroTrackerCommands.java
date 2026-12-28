package com.astra777.macrotracker.client.commands;

import com.astra777.macrotracker.client.MacroTrackerClient;
import com.astra777.macrotracker.client.config.MacroTrackerConfig;
import com.astra777.macrotracker.client.access.EntityFlagAccess;
import com.astra777.macrotracker.client.utilities.MacroTrackerMessages;
import com.mojang.brigadier.arguments.IntegerArgumentType;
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
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MacroTrackerCommands {
    private static final int PAGE_SIZE = 10;

    private static Component listFooter(int page, int totalPages) {
        MutableComponent footer = Component.literal("    ").withStyle(ChatFormatting.DARK_GRAY);

        if (page > 1) {
            footer.append(
                Component.literal("[< Previous]")
                    .withStyle(style -> style
                        .withColor(ChatFormatting.DARK_GRAY)
                        .withClickEvent(new ClickEvent.RunCommand("/mt list " + (page - 1))))
            );
        } else {
            footer.append(
                Component.literal("[< Previous]").withStyle(ChatFormatting.DARK_GRAY)
            );
        }

        footer.append("   ");

        if (page < totalPages) {
            footer.append(
                Component.literal("[Next >]")
                    .withStyle(style -> style
                        .withColor(ChatFormatting.DARK_GRAY)
                        .withClickEvent(new ClickEvent.RunCommand("/mt list " + (page + 1))))
            );
        } else {
            footer.append(
                Component.literal("[Next >]").withStyle(ChatFormatting.DARK_GRAY)
            );
        }

        return footer;
    }

    private static void sendListPage(
            FabricClientCommandSource source,
            MacroTrackerConfig config,
            int requestedPage
    ) {
        Map<String, String> players = config.getTrackedPlayers();
        int totalPages = (players.size() + PAGE_SIZE - 1) / PAGE_SIZE;
        int page = Math.max(1, Math.min(requestedPage, totalPages));
        int from = (page - 1) * PAGE_SIZE;
        int to = Math.min(from + PAGE_SIZE, players.size());

        Component pageLine = Component.literal("Your tracked macroers ")
                .withStyle(ChatFormatting.RED);
        if (!players.isEmpty()) {
            pageLine = Component.empty()
                .append(pageLine)
                .append(Component.literal("(Page " + page + "/" + totalPages + ")")
                    .withStyle(ChatFormatting.GRAY));
        }

        source.sendFeedback(Component.literal(""));
        MacroTrackerMessages.sendPrefixedMessage(
            source,
            pageLine
        );

        List<Component> components = new ArrayList<>();

        if (players.isEmpty()) {
            source.sendFeedback(
                Component.literal("No tracked macroers! Add some with /mt add <name> <comment>!\n")
                    .withStyle(ChatFormatting.GRAY)
            );
            return;
        }

        for (
            Map.Entry<String, String> entry :
            players.entrySet().stream().toList().subList(from, to)
        ) {
            String name = entry.getKey();
            String comment = entry.getValue();
            components.add(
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
                    .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(comment).withStyle(ChatFormatting.WHITE))
            );
        }
        components.add(listFooter(page, totalPages));
        components.add(Component.literal(""));

        MutableComponent message = Component.empty();
        for (int i = 0; i<components.size(); i++) {
            if (i>0) {
                message.append("\n");
            }
            message.append(components.get(i));
        }

        source.sendFeedback(message);
    }

    public static void register(MacroTrackerConfig config) {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, _) -> {
            var listCommand = ClientCommands.literal("list")
                .executes(commandContext -> {
                    sendListPage(commandContext.getSource(), config, 1);
                    return 1;
                })
                .then(ClientCommands.argument("page", IntegerArgumentType.integer(1))
                .executes(commandContext -> {
                    int page = IntegerArgumentType.getInteger(commandContext, "page");
                    sendListPage(commandContext.getSource(), config, page);
                    return 1;
                }));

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
