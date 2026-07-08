/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents.events.impl;

import com.yourname.worldevents.events.AbstractWorldEvent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class MerchantCaravanEvent extends AbstractWorldEvent {
    public MerchantCaravanEvent() { super(120); }

    @Override public String getId() { return "merchant_caravan"; }
    @Override public String getName() { return "Merchant Caravan"; }

    @Override
    protected void onTick(ServerWorld world) {
        if (currentTick == 20) {
            List<ServerPlayerEntity> players = world.getPlayers();
            if (players.isEmpty()) return;

            ServerPlayerEntity target = players.get(ThreadLocalRandom.current().nextInt(players.size()));
            
            WanderingTraderEntity trader = EntityType.WANDERING_TRADER.create(world);
            if (trader != null) {
                trader.refreshPositionAndAngles(target.getX(), target.getY(), target.getZ(), 0, 0);
                world.spawnEntity(trader);

                for (int i = 0; i < 2; i++) {
                    LlamaEntity llama = EntityType.LLAMA.create(world);
                    if (llama != null) {
                        llama.refreshPositionAndAngles(target.getX() + i * 2, target.getY(), target.getZ(), 0, 0);
                        world.spawnEntity(llama);
                    }
                }
            }
        }
    }
}
