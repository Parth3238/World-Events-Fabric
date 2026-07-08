/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents.events;

import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public abstract class AbstractWorldEvent implements WorldEvent {
    protected final int durationTicks;
    protected int currentTick = 0;
    protected ServerBossBar bossBar;

    protected AbstractWorldEvent(int durationSeconds) {
        this.durationTicks = durationSeconds * 20;
    }

    @Override
    public void start(ServerWorld world) {
        currentTick = 0;
        bossBar = new ServerBossBar(Text.literal(getName()).formatted(Formatting.GOLD), 
            net.minecraft.entity.boss.BossBar.Color.RED, net.minecraft.entity.boss.BossBar.Style.PROGRESS);
        bossBar.setDarkenSky(true);
        
        for (ServerPlayerEntity player : world.getPlayers()) {
            bossBar.addPlayer(player);
            sendActionBar(player, Text.literal("Event Started: ").formatted(Formatting.YELLOW)
                    .append(Text.literal(getName()).formatted(Formatting.GOLD)));
        }
        
        broadcastMessage(world, Text.literal("[World Events] ").formatted(Formatting.GREEN)
                .append(Text.literal(getName() + " has begun!").formatted(Formatting.YELLOW)));
    }

    @Override
    public void tick(ServerWorld world) {
        currentTick++;
        if (bossBar != null) {
            bossBar.setPercent((float) currentTick / durationTicks);
        }
        onTick(world);
    }

    @Override
    public void stop(ServerWorld world) {
        if (bossBar != null) {
            bossBar.clearPlayers();
        }
        broadcastMessage(world, Text.literal("[World Events] ").formatted(Formatting.GREEN)
                .append(Text.literal(getName() + " has ended!").formatted(Formatting.RED)));
        
        for (ServerPlayerEntity player : world.getPlayers()) {
            sendActionBar(player, Text.literal("Event Ended: ").formatted(Formatting.YELLOW)
                    .append(Text.literal(getName()).formatted(Formatting.RED)));
        }
        onStop(world);
    }

    @Override
    public boolean isFinished() {
        return currentTick >= durationTicks;
    }

    protected abstract void onTick(ServerWorld world);
    protected void onStop(ServerWorld world) {}

    protected void broadcastMessage(ServerWorld world, Text message) {
        world.getServer().getPlayerManager().broadcast(message, false);
    }

    protected void sendActionBar(ServerPlayerEntity player, Text message) {
        player.sendMessage(message, true);
    }
}
