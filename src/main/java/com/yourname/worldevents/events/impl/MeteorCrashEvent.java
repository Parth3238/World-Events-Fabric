/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents.events.impl;

import com.yourname.worldevents.events.AbstractWorldEvent;
import net.minecraft.entity.TntEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class MeteorCrashEvent extends AbstractWorldEvent {
    public MeteorCrashEvent() { super(60); }

    @Override public String getId() { return "meteor_crash"; }
    @Override public String getName() { return "Meteor Crash"; }

    @Override
    protected void onTick(ServerWorld world) {
        if (currentTick % 40 == 0) {
            List<ServerPlayerEntity> players = world.getPlayers();
            if (players.isEmpty()) return;

            ServerPlayerEntity target = players.get(ThreadLocalRandom.current().nextInt(players.size()));
            Vec3d pos = target.getPos().add(
                    ThreadLocalRandom.current().nextDouble(-15, 15),
                    40,
                    ThreadLocalRandom.current().nextDouble(-15, 15)
            );

            TntEntity tnt = new TntEntity(world, pos.x, pos.y, pos.z, target);
            tnt.setVelocity(0, -1.5, 0);
            world.spawnEntity(tnt);
        }
    }
}
