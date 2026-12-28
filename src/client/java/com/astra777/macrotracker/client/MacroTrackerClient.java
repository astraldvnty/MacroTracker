package com.astra777.macrotracker.client;

import com.astra777.macrotracker.client.commands.MacroTrackerCommands;
import com.astra777.macrotracker.client.config.MacroTrackerConfig;
import com.astra777.macrotracker.client.event.PlayerTrackingListeners;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MacroTrackerClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("MacroTracker");
	public static final MacroTrackerConfig CONFIG = new MacroTrackerConfig();

	@Override
	public void onInitializeClient() {
		LOGGER.info("Macro Tracker has been initialized!");
		CONFIG.load();
		MacroTrackerCommands.register(CONFIG);
		PlayerTrackingListeners.register();
	}
}