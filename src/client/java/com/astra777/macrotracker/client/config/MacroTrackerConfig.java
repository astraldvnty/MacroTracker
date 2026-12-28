package com.astra777.macrotracker.client.config;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import com.astra777.macrotracker.client.MacroTrackerClient;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

public class MacroTrackerConfig {
    private final Map<String, String> trackedPlayers = new HashMap<>();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public Map<String, String> getTrackedPlayers() {
        return Collections.unmodifiableMap(trackedPlayers);
    }

    // UPDATING / CHECKING
    public String getComment(String player) {
        String name = getStoredPlayerName(player);
        if (name == null) return null;

        return trackedPlayers.get(name);
    }
    public String getStoredPlayerName(String player) {
        return trackedPlayers.keySet().stream()
                .filter(existing -> existing.equalsIgnoreCase(player))
                .findFirst()
                .orElse(null);
    }

    public void addTrackedPlayer(String player, String comment) {
        String name = getStoredPlayerName(player);
        if (name == null) {
            name = player;
        }
        trackedPlayers.put(name, comment);
        save();
    }
    public boolean removeTrackedPlayer(String player) {
        String name = getStoredPlayerName(player);
        if (name == null) return false;

        trackedPlayers.remove(name);
        save();
        return true;
    }
    public boolean isTrackedPlayer(String player) {
        String name = getStoredPlayerName(player);
        return name != null;
    }

    // CONFIG
    public void save() {
        try {
            Path path = FabricLoader.getInstance().getConfigDir().resolve("macrotracker.json");
            Files.createDirectories(path.getParent());

            String json = gson.toJson(trackedPlayers);
            Files.writeString(path, json);
        } catch (IOException e) {
            MacroTrackerClient.LOGGER.error("Error writing config file", e);
        }
    }

    public void load() {
        try {
            Path path = FabricLoader.getInstance().getConfigDir().resolve("macrotracker.json");
            if (!Files.exists(path)) return; // STOP IF FILE DOESN'T EXIST

            String json = Files.readString(path);
            Type token = new TypeToken<Map<String, String>>() {}.getType();
            Map<String, String> tracked = gson.fromJson(json, token);
            if (tracked == null) return; // STOP IF THERE IS NO CONTENT / INVALID JSON

            trackedPlayers.clear();
            trackedPlayers.putAll(tracked);
        } catch (IOException e) {
            MacroTrackerClient.LOGGER.error("Error reading config file", e);
        } catch (JsonSyntaxException e) {
            MacroTrackerClient.LOGGER.error("Error parsing config file (possible invalid JSON)", e);
        }
    }
}
