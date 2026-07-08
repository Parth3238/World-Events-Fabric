/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents;

import com.yourname.worldevents.commands.WorldEventsCommand;
import com.yourname.worldevents.events.impl.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WorldEventsMod implements ModInitializer {
    public static final String MOD_ID = "world-events";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static WorldEventsMod instance;
    private ConfigManager configManager;
    private EventRegistry eventRegistry;
    private Scheduler scheduler;
    private EventManager eventManager;

    @Override
    public void onInitialize() {
        instance = this;
        LOGGER.info("=== World Events: onInitialize() called ===");
        LOGGER.info("[World Events] Mod initialized.");

        configManager = new ConfigManager();
        configManager.loadConfig();

        eventRegistry = new EventRegistry();
        registerEvents();

        scheduler = new Scheduler(configManager, eventRegistry);
        eventManager = new EventManager();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            LOGGER.info("WorldEventsCommand.register() called");
            WorldEventsCommand.register(dispatcher, eventManager, scheduler, configManager, eventRegistry);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getOverworld() != null) {
                scheduler.tick(server.getOverworld());
                eventManager.tick(server.getOverworld());
            }
        });
    }

    private void registerEvents() {
        eventRegistry.register(new MeteorCrashEvent());
        eventRegistry.register(new DragonInvasionEvent());
        eventRegistry.register(new BloodMoonEvent());
        eventRegistry.register(new MerchantCaravanEvent());
        eventRegistry.register(new PirateShipEvent());
        eventRegistry.register(new TreasureHuntEvent());
    }

    public static WorldEventsMod getInstance() { return instance; }
    public ConfigManager getConfigManager() { return configManager; }
    public EventManager getEventManager() { return eventManager; }
    public Scheduler getScheduler() { return scheduler; }
    public EventRegistry getEventRegistry() { return eventRegistry; }
}
