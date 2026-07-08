/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ConfigManager {
    private final Path configPath;
    private final Gson gson;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private Config config;

    public ConfigManager() {
        this.configPath = FabricLoader.getInstance().getConfigDir().resolve("world_events.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public void loadConfig() {
        lock.writeLock().lock();
        try {
            if (!Files.exists(configPath)) {
                config = createDefaultConfig();
                saveConfig();
            } else {
                try (FileReader reader = new FileReader(configPath.toFile())) {
                    config = gson.fromJson(reader, Config.class);
                    if (config == null) config = createDefaultConfig();
                } catch (Exception e) {
                    WorldEventsMod.LOGGER.error("Failed to load config, using defaults.", e);
                    config = createDefaultConfig();
                }
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void saveConfig() {
        lock.readLock().lock();
        try {
            try (FileWriter writer = new FileWriter(configPath.toFile())) {
                gson.toJson(config, writer);
            }
        } catch (IOException e) {
            WorldEventsMod.LOGGER.error("Failed to save config.", e);
        } finally {
            lock.readLock().unlock();
        }
    }

    public Config getConfig() {
        lock.readLock().lock();
        try {
            return config;
        } finally {
            lock.readLock().unlock();
        }
    }

    private Config createDefaultConfig() {
        Config c = new Config();
        c.intervalMinutes = 60;
        c.events = new HashMap<>();
        c.events.put("meteor_crash", new EventConfig(true, 10, 30));
        c.events.put("dragon_invasion", new EventConfig(true, 10, 30));
        c.events.put("blood_moon", new EventConfig(true, 15, 60));
        c.events.put("merchant_caravan", new EventConfig(true, 10, 30));
        c.events.put("pirate_ship", new EventConfig(true, 10, 30));
        c.events.put("treasure_hunt", new EventConfig(true, 15, 30));
        return c;
    }

    public static class Config {
        public int intervalMinutes;
        public Map<String, EventConfig> events;
    }

    public static class EventConfig {
        public boolean enabled;
        public int weight;
        public int cooldownMinutes;

        public EventConfig(boolean enabled, int weight, int cooldownMinutes) {
            this.enabled = enabled;
            this.weight = weight;
            this.cooldownMinutes = cooldownMinutes;
        }
    }
}
