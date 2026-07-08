/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents;

import com.yourname.worldevents.events.WorldEvent;
import net.minecraft.server.world.ServerWorld;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class Scheduler {
    private final ConfigManager configManager;
    private final EventRegistry registry;
    
    private int ticksUntilNextEvent;
    private String lastEventId;
    private final Map<String, Long> cooldowns = new HashMap<>();

    public Scheduler(ConfigManager configManager, EventRegistry registry) {
        this.configManager = configManager;
        this.registry = registry;
        resetTimer();
    }

    public void tick(ServerWorld world) {
        if (WorldEventsMod.getInstance().getEventManager().isEventActive()) return;

        if (--ticksUntilNextEvent <= 0) {
            triggerRandomEvent(world);
            resetTimer();
        }
    }

    private void triggerRandomEvent(ServerWorld world) {
        WorldEvent selected = selectEvent();
        if (selected != null) {
            WorldEventsMod.getInstance().getEventManager().startEvent(selected, world);
            lastEventId = selected.getId();
            cooldowns.put(selected.getId(), System.currentTimeMillis() + 
                (configManager.getConfig().events.get(selected.getId()).cooldownMinutes * 60000L));
        }
    }

    private WorldEvent selectEvent() {
        ConfigManager.Config config = configManager.getConfig();
        List<WorldEvent> candidates = new ArrayList<>();
        int totalWeight = 0;

        for (Map.Entry<String, WorldEvent> entry : registry.getAllEvents().entrySet()) {
            String id = entry.getKey();
            ConfigManager.EventConfig eConfig = config.events.get(id);
            
            if (eConfig == null || !eConfig.enabled) continue;
            if (id.equals(lastEventId)) continue;
            if (cooldowns.getOrDefault(id, 0L) > System.currentTimeMillis()) continue;

            candidates.add(entry.getValue());
            totalWeight += eConfig.weight;
        }

        if (candidates.isEmpty() || totalWeight == 0) return null;

        int randomWeight = ThreadLocalRandom.current().nextInt(totalWeight);
        int currentWeight = 0;

        for (WorldEvent event : candidates) {
            currentWeight += config.events.get(event.getId()).weight;
            if (randomWeight < currentWeight) {
                return event;
            }
        }
        return candidates.get(candidates.size() - 1);
    }

    public void resetTimer() {
        int minutes = configManager.getConfig().intervalMinutes;
        this.ticksUntilNextEvent = minutes * 60 * 20;
    }

    public int getTicksUntilNextEvent() {
        return ticksUntilNextEvent;
    }

    public String getLastEventId() {
        return lastEventId;
    }
}
