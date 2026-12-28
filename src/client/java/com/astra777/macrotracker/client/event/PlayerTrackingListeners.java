package com.astra777.macrotracker.client.event;

import com.astra777.macrotracker.client.MacroTrackerClient;
import com.astra777.macrotracker.client.config.MacroTrackerConfig;
import com.astra777.macrotracker.client.utilities.MacroTrackerMessages;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerTrackingListeners {
    private static final Set<UUID> notified = new HashSet<>();
    private static int tick = 0;

    private static void checkPlayer(String name, UUID uuid) {
        MacroTrackerConfig config = MacroTrackerClient.CONFIG;

        if (!config.isTrackedPlayer(name)) return;
        if (!notified.add(uuid)) return;

        Minecraft.getInstance().player.playSound(SoundEvents.NOTE_BLOCK_CHIME.value(),1f, 0.5f);

        MacroTrackerMessages.sendPrefixedMessage(
            Component.empty()
                .append(Component.literal("Player " + name + " is in your lobby! ")
                    .withStyle(style -> style
                        .withColor(ChatFormatting.RED)
                        .withUnderlined(false)
                        .withBold(false)
                    ))
                .append(Component.literal("[SHARE TO PARTY]"))
                .withStyle(style -> style
                    .withColor(ChatFormatting.BLUE)
                    .withUnderlined(true)
                    .withBold(true)
                    .withClickEvent(
                        new ClickEvent.RunCommand("/pc [MT] Macroer " + name + " found")
                    )
                    .withHoverEvent(
                        new HoverEvent.ShowText(
                            Component.literal("Click to share to party")
                        )
                    )
                )
        );
    }

    public static void register() {
        ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (!(entity instanceof Player player)) return;

            checkPlayer(
                player.getGameProfile().name(),
                player.getUUID()
            );
        });

        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> {
            notified.clear();
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            tick++;

            if (tick >= 40) {
                checkForMacroers(client);
            }
        });
    }

    private static void checkForMacroers(Minecraft client) {
        tick = 0;

        if (client.getConnection() == null) return;
        client.getConnection().getListedOnlinePlayers().forEach(player -> {
            String name = player.getProfile().name();
            UUID uuid = player.getProfile().id();
            checkPlayer(name, uuid);
        });
    }
}
