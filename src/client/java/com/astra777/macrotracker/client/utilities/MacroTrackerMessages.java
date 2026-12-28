package com.astra777.macrotracker.client.utilities;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class MacroTrackerMessages {
    static Component prefix = Component.literal("[MT] ")
            .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);

    public static void sendMessage(Component message) {
        Minecraft.getInstance().player.sendSystemMessage(message);
    }

    public static void sendPrefixedMessage(Component message) {
        Minecraft.getInstance().player.sendSystemMessage(
            Component.empty()
                .append(prefix)
                .append(message)
        );
    }

    public static void sendPrefixedMessage(FabricClientCommandSource source, Component message) {
        source.sendFeedback(
            Component.empty()
                .append(prefix)
                .append(message)
        );
    }
}
