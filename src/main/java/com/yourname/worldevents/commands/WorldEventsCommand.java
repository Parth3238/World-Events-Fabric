/*
 * Copyright (c) 2026 Parth Agrawal
 * SPDX-License-Identifier: MIT
 */
package com.yourname.worldevents.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.yourname.worldevents.ConfigManager;
import com.yourname.worldevents.EventManager;
import com.yourname.worldevents.EventRegistry;
import com.yourname.worldevents.Scheduler;
import com.yourname.worldevents.WorldEventsMod;
import com.yourname.worldevents.events.WorldEvent;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class WorldEventsCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, EventManager eventManager, 
                                Scheduler scheduler, ConfigManager configManager, EventRegistry registry) {
        WorldEventsMod.LOGGER.info("=== WorldEventsCommand.register() executed ===");
        WorldEventsMod.LOGGER.info("[World Events] Registering commands...");
        
        dispatcher.register(CommandManager.literal("worldevents")
            .requires(source -> source.hasPermissionLevel(2))
            .executes(context -> showInfo(context, eventManager, scheduler))
            .then(CommandManager.literal("start")
                .then(CommandManager.argument("event", StringArgumentType.word())
                    .suggests((context, builder) -> CommandSource.suggestMatching(getEventSuggestions(registry), builder))
                    .executes(context -> startEvent(context, eventManager, registry))))
            .then(CommandManager.literal("stop")
                .executes(context -> stopEvent(context, eventManager)))
            .then(CommandManager.literal("reload")
                .executes(context -> reloadConfig(context, configManager, scheduler)))
            .then(CommandManager.literal("next")
                .executes(context -> nextEvent(context, scheduler)))
            .then(CommandManager.literal("list")
                .executes(context -> listEvents(context, registry, configManager)))
            .then(CommandManager.literal("info")
                .executes(context -> showInfo(context, eventManager, scheduler)))
        );
    }

    private static int startEvent(CommandContext<ServerCommandSource> context, EventManager manager, EventRegistry registry) {
        String requested = StringArgumentType.getString(context, "event");
        String eventId = resolveEventId(requested, registry);
        WorldEvent event = registry.getEvent(eventId);
        
        if (event == null) {
            context.getSource().sendError(Text.literal("Event not found: " + requested));
            return 0;
        }

        if (context.getSource().getWorld() != null) {
            manager.startEvent(event, context.getSource().getWorld());
            context.getSource().sendFeedback(() -> Text.literal("Started event: " + event.getName()).formatted(Formatting.GREEN), true);
        }
        return 1;
    }

    private static Set<String> getEventSuggestions(EventRegistry registry) {
        Set<String> suggestions = new HashSet<>(registry.getAllEvents().keySet());
        suggestions.add("meteor");
        suggestions.add("bloodmoon");
        suggestions.add("dragon");
        suggestions.add("merchant");
        suggestions.add("pirate");
        suggestions.add("treasure");
        return suggestions;
    }

    private static String resolveEventId(String input, EventRegistry registry) {
        switch (input.toLowerCase()) {
            case "meteor": return "meteor_crash";
            case "bloodmoon": return "blood_moon";
            case "dragon": return "dragon_invasion";
            case "merchant": return "merchant_caravan";
            case "pirate": return "pirate_ship";
            case "treasure": return "treasure_hunt";
            default: return input;
        }
    }

    private static int stopEvent(CommandContext<ServerCommandSource> context, EventManager manager) {
        if (context.getSource().getWorld() != null) {
            manager.stopCurrentEvent(context.getSource().getWorld());
            context.getSource().sendFeedback(() -> Text.literal("Stopped current event.").formatted(Formatting.GREEN), true);
        }
        return 1;
    }

    private static int reloadConfig(CommandContext<ServerCommandSource> context, ConfigManager configManager, Scheduler scheduler) {
        configManager.loadConfig();
        scheduler.resetTimer();
        context.getSource().sendFeedback(() -> Text.literal("Configuration reloaded successfully.").formatted(Formatting.GREEN), true);
        return 1;
    }

    private static int nextEvent(CommandContext<ServerCommandSource> context, Scheduler scheduler) {
        int ticks = scheduler.getTicksUntilNextEvent();
        int minutes = ticks / (20 * 60);
        int seconds = (ticks / 20) % 60;
        
        context.getSource().sendFeedback(() -> Text.literal("Next event in: " + minutes + "m " + seconds + "s").formatted(Formatting.YELLOW), false);
        return 1;
    }

    private static int listEvents(CommandContext<ServerCommandSource> context, EventRegistry registry, ConfigManager configManager) {
        context.getSource().sendFeedback(() -> Text.literal("--- World Events List ---").formatted(Formatting.GOLD), false);
        
        ConfigManager.Config config = configManager.getConfig();
        for (Map.Entry<String, WorldEvent> entry : registry.getAllEvents().entrySet()) {
            String id = entry.getKey();
            ConfigManager.EventConfig eConfig = config.events.get(id);
            boolean enabled = eConfig != null && eConfig.enabled;
            
            String status = enabled ? Formatting.GREEN + "Enabled" : Formatting.RED + "Disabled";
            context.getSource().sendFeedback(() -> Text.literal("- " + entry.getValue().getName() + " (" + id + ") [" + status + "]").formatted(Formatting.GRAY), false);
        }
        return 1;
    }

    private static int showInfo(CommandContext<ServerCommandSource> context, EventManager manager, Scheduler scheduler) {
        if (manager.isEventActive()) {
            context.getSource().sendFeedback(() -> Text.literal("Current Event: " + manager.getCurrentEvent().getName()).formatted(Formatting.GOLD), false);
        } else {
            context.getSource().sendFeedback(() -> Text.literal("No event is currently active.").formatted(Formatting.GRAY), false);
        }
        
        int ticks = scheduler.getTicksUntilNextEvent();
        int minutes = ticks / (20 * 60);
        context.getSource().sendFeedback(() -> Text.literal("Next event in: " + minutes + " minutes").formatted(Formatting.YELLOW), false);
        return 1;
    }

    
}
