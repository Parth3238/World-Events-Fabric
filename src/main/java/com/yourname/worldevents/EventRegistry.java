/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents;

import com.yourname.worldevents.events.WorldEvent;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class EventRegistry {
    private final Map<String, WorldEvent> events = new HashMap<>();

    public void register(WorldEvent event) {
        events.put(event.getId(), event);
        WorldEventsMod.LOGGER.info("Registered world event: {}", event.getName());
    }

    public WorldEvent getEvent(String id) {
        return events.get(id);
    }

    public Map<String, WorldEvent> getAllEvents() {
        return Collections.unmodifiableMap(events);
    }
}
