/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents;

import com.yourname.worldevents.events.WorldEvent;
import net.minecraft.server.world.ServerWorld;

public class EventManager {
    private WorldEvent currentEvent;
    private boolean isActive = false;

    public void startEvent(WorldEvent event, ServerWorld world) {
        if (isActive) stopCurrentEvent(world);
        
        this.currentEvent = event;
        this.isActive = true;
        WorldEventsMod.LOGGER.info("Starting event: {}", event.getName());
        event.start(world);
    }

    public void tick(ServerWorld world) {
        if (!isActive || currentEvent == null) return;

        currentEvent.tick(world);
        
        if (currentEvent.isFinished()) {
            stopCurrentEvent(world);
        }
    }

    public void stopCurrentEvent(ServerWorld world) {
        if (currentEvent != null) {
            WorldEventsMod.LOGGER.info("Stopping event: {}", currentEvent.getName());
            currentEvent.stop(world);
            currentEvent = null;
            isActive = false;
        }
    }

    public boolean isEventActive() {
        return isActive;
    }

    public WorldEvent getCurrentEvent() {
        return currentEvent;
    }
}
