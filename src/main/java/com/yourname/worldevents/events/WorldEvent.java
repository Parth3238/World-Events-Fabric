/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents.events;

import net.minecraft.server.world.ServerWorld;

public interface WorldEvent {
    String getId();
    String getName();
    void start(ServerWorld world);
    void tick(ServerWorld world);
    void stop(ServerWorld world);
    boolean isFinished();
}
