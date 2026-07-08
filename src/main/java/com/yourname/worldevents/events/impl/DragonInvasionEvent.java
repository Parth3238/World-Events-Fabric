/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents.events.impl;

import com.yourname.worldevents.events.AbstractWorldEvent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DragonInvasionEvent extends AbstractWorldEvent {
    public DragonInvasionEvent() { super(90); }

    @Override public String getId() { return "dragon_invasion"; }
    @Override public String getName() { return "Dragon Invasion"; }

    @Override
    protected void onTick(ServerWorld world) {
        if (currentTick % 60 == 0) {
            List<ServerPlayerEntity> players = world.getPlayers();
            if (players.isEmpty()) return;

            for (int i = 0; i < 3; i++) {
                ServerPlayerEntity target = players.get(ThreadLocalRandom.current().nextInt(players.size()));
                PhantomEntity phantom = EntityType.PHANTOM.create(world);
                if (phantom != null) {
                    phantom.refreshPositionAndAngles(target.getX() + ThreadLocalRandom.current().nextDouble(-10, 10), 
                            target.getY() + 20, target.getZ() + ThreadLocalRandom.current().nextDouble(-10, 10), 0, 0);
                    world.spawnEntity(phantom);
                }
            }
        }
    }
}
