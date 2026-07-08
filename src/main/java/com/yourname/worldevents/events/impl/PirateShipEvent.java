/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents.events.impl;

import com.yourname.worldevents.events.AbstractWorldEvent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class PirateShipEvent extends AbstractWorldEvent {
    public PirateShipEvent() { super(90); }

    @Override public String getId() { return "pirate_ship"; }
    @Override public String getName() { return "Pirate Ship"; }

    @Override
    protected void onTick(ServerWorld world) {
        if (currentTick == 20) {
            List<ServerPlayerEntity> players = world.getPlayers();
            if (players.isEmpty()) return;

            ServerPlayerEntity target = players.get(ThreadLocalRandom.current().nextInt(players.size()));
            
            for (int i = 0; i < 5; i++) {
                DrownedEntity drowned = EntityType.DROWNED.create(world);
                if (drowned != null) {
                    drowned.refreshPositionAndAngles(target.getX() + ThreadLocalRandom.current().nextDouble(-5, 5), 
                            target.getY(), target.getZ() + ThreadLocalRandom.current().nextDouble(-5, 5), 0, 0);
                    drowned.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, Items.TRIDENT.getDefaultStack());
                    world.spawnEntity(drowned);
                }
            }
        }
    }
}
