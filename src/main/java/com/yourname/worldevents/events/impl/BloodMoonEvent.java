/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents.events.impl;

import com.yourname.worldevents.events.AbstractWorldEvent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class BloodMoonEvent extends AbstractWorldEvent {
    public BloodMoonEvent() { super(120); }

    @Override public String getId() { return "blood_moon"; }
    @Override public String getName() { return "Blood Moon"; }

    @Override
    public void start(ServerWorld world) {
        super.start(world);
        world.setTimeOfDay(18000);
        world.setWeather(0, 1000, true, false);
    }

    @Override
    protected void onTick(ServerWorld world) {
        if (currentTick % 20 == 0) {
            List<ServerPlayerEntity> players = world.getPlayers();
            if (players.isEmpty()) return;

            ServerPlayerEntity target = players.get(ThreadLocalRandom.current().nextInt(players.size()));
            for (int i = 0; i < 2; i++) {
                ZombieEntity zombie = EntityType.ZOMBIE.create(world);
                if (zombie != null) {
                    zombie.refreshPositionAndAngles(target.getX() + ThreadLocalRandom.current().nextDouble(-8, 8), 
                            target.getY(), target.getZ() + ThreadLocalRandom.current().nextDouble(-8, 8), 0, 0);
                    world.spawnEntity(zombie);
                }
            }
        }
    }
}
