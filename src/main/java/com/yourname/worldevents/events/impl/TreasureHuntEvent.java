/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents.events.impl;

import com.yourname.worldevents.events.AbstractWorldEvent;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TreasureHuntEvent extends AbstractWorldEvent {
    public TreasureHuntEvent() { super(120); }

    @Override public String getId() { return "treasure_hunt"; }
    @Override public String getName() { return "Treasure Hunt"; }

    @Override
    protected void onTick(ServerWorld world) {
        if (currentTick == 20) {
            List<ServerPlayerEntity> players = world.getPlayers();
            if (players.isEmpty()) return;

            ServerPlayerEntity target = players.get(ThreadLocalRandom.current().nextInt(players.size()));
            BlockPos pos = target.getBlockPos().add(
                    ThreadLocalRandom.current().nextInt(-20, 20), 0, ThreadLocalRandom.current().nextInt(-20, 20));
            
            while (world.isAir(pos) && pos.getY() > world.getBottomY()) {
                pos = pos.down();
            }
            pos = pos.up();

            world.setBlockState(pos, Blocks.CHEST.getDefaultState());
            BlockEntity be = world.getBlockEntity(pos);
            if (be instanceof ChestBlockEntity chest) {
                chest.setStack(0, Items.DIAMOND.getDefaultStack());
                chest.setStack(1, Items.EMERALD.getDefaultStack());
                chest.setStack(2, Items.GOLD_INGOT.getDefaultStack());
            }
        }
    }
}
