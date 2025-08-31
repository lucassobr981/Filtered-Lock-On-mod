package com.shin.lockon;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Mod.EventBusSubscriber(modid = LockOn.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClientCommands {
    
    private static final SuggestionProvider<CommandSourceStack> ENTITY_AND_WILDCARD_SUGGESTIONS = (context, builder) -> {
        Stream<String> entityIds = ForgeRegistries.ENTITY_TYPES.getKeys().stream()
            .map(ResourceLocation::toString);
        
        Stream<String> wildcards = ForgeRegistries.ENTITY_TYPES.getKeys().stream()
            .map(ResourceLocation::getNamespace)
            .distinct()
            .map(ns -> ns + ":*");
        
        Stream<String> allSuggestions = Stream.concat(entityIds, wildcards);
        
        return SharedSuggestionProvider.suggest(allSuggestions, builder);
    };
    
    private static final SuggestionProvider<CommandSourceStack> ENTITY_SUGGESTIONS = (context, builder) -> {
        Stream<ResourceLocation> entityIds = ForgeRegistries.ENTITY_TYPES.getKeys().stream();
        return SharedSuggestionProvider.suggest(
            entityIds.map(ResourceLocation::toString), 
            builder
        );
    };
    
    private static Set<String> processWildcard(String input) {
        if (input.endsWith(":*")) {
            String namespace = input.substring(0, input.length() - 2);
            return ForgeRegistries.ENTITY_TYPES.getKeys().stream()
                .filter(id -> id.getNamespace().equals(namespace))
                .map(ResourceLocation::toString)
                .collect(Collectors.toSet());
        } else {
            return Set.of(input);
        }
    }
    
    private static void sendMessage(String message, ChatFormatting color) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.sendSystemMessage(Component.literal(message).withStyle(color));
        }
    }
    
    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        
        dispatcher.register(Commands.literal("lockon")
            .then(Commands.literal("filter")
                .then(Commands.literal("blacklist")
                    .then(Commands.literal("add")
                        .then(Commands.argument("entity", StringArgumentType.greedyString())
                            .suggests(ENTITY_AND_WILDCARD_SUGGESTIONS)
                            .executes(context -> {
                                String input = StringArgumentType.getString(context, "entity");
                                if (LockOn.getFilterConfig() != null) {
                                    Set<String> entities = processWildcard(input);
                                    
                                    if (entities.isEmpty()) {
                                        sendMessage("No entities found matching: " + input, ChatFormatting.RED);
                                        return 0;
                                    }
                                    
                                    for (String entity : entities) {
                                        LockOn.getFilterConfig().addToBlacklist(entity);
                                    }
                                    
                                    if (entities.size() == 1) {
                                        sendMessage("Added " + entities.iterator().next() + " to blacklist", ChatFormatting.GREEN);
                                    } else {
                                        sendMessage("Added " + entities.size() + " entities to blacklist from: " + input, ChatFormatting.GREEN);
                                    }
                                } else {
                                    sendMessage("Filter system not initialized!", ChatFormatting.RED);
                                }
                                return 1;
                            })
                        )
                    )

                    .then(Commands.literal("remove")
                        .then(Commands.argument("entity", StringArgumentType.greedyString())
                            .suggests(ENTITY_SUGGESTIONS)
                            .executes(context -> {
                                String input = StringArgumentType.getString(context, "entity");
                                if (LockOn.getFilterConfig() != null) {
                                    Set<String> entities = processWildcard(input);
                                    
                                    for (String entity : entities) {
                                        LockOn.getFilterConfig().removeFromBlacklist(entity);
                                    }
                                    
                                    if (entities.size() == 1) {
                                        sendMessage("Removed " + entities.iterator().next() + " from blacklist", ChatFormatting.YELLOW);
                                    } else {
                                        sendMessage("Removed " + entities.size() + " entities from blacklist", ChatFormatting.YELLOW);
                                    }
                                } else {
                                    sendMessage("Filter system not initialized!", ChatFormatting.RED);
                                }
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("clear")
                        .executes(context -> {
                            if (LockOn.getFilterConfig() != null) {
                                int count = LockOn.getFilterConfig().getBlacklistedEntities().size();
                                LockOn.getFilterConfig().clearBlacklist();
                                sendMessage("Cleared " + count + " entities from blacklist", ChatFormatting.YELLOW);
                            } else {
                                sendMessage("Filter system not initialized!", ChatFormatting.RED);
                            }
                            return 1;
                        })
                    )
                    .then(Commands.literal("list")
                        .executes(context -> {
                            if (LockOn.getFilterConfig() != null) {
                                Set<String> blacklisted = LockOn.getFilterConfig().getBlacklistedEntities();
                                sendMessage("Blacklisted entities (" + blacklisted.size() + "):", ChatFormatting.GOLD);
                                for (String entity : blacklisted) {
                                    sendMessage("  - " + entity, ChatFormatting.RED);
                                }
                            } else {
                                sendMessage("Filter system not initialized!", ChatFormatting.RED);
                            }
                            return 1;
                        })
                    )
                )
                .then(Commands.literal("priority")
                    .then(Commands.literal("add")
                        .then(Commands.argument("entity", StringArgumentType.greedyString())
                            .suggests(ENTITY_AND_WILDCARD_SUGGESTIONS)
                            .executes(context -> {
                                String input = StringArgumentType.getString(context, "entity");
                                if (LockOn.getFilterConfig() != null) {
                                    Set<String> entities = processWildcard(input);
                                    
                                    if (entities.isEmpty()) {
                                        sendMessage("No entities found matching: " + input, ChatFormatting.RED);
                                        return 0;
                                    }
                                    
                                    for (String entity : entities) {
                                        LockOn.getFilterConfig().addToPriority(entity);
                                    }
                                    
                                    if (entities.size() == 1) {
                                        sendMessage("Added " + entities.iterator().next() + " to priority list", ChatFormatting.GREEN);
                                    } else {
                                        sendMessage("Added " + entities.size() + " entities to priority list from: " + input, ChatFormatting.GREEN);
                                    }
                                } else {
                                    sendMessage("Filter system not initialized!", ChatFormatting.RED);
                                }
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("remove")
                        .then(Commands.argument("entity", StringArgumentType.greedyString())
                            .suggests(ENTITY_SUGGESTIONS)
                            .executes(context -> {
                                String input = StringArgumentType.getString(context, "entity");
                                if (LockOn.getFilterConfig() != null) {
                                    Set<String> entities = processWildcard(input);
                                    
                                    for (String entity : entities) {
                                        LockOn.getFilterConfig().removeFromPriority(entity);
                                    }
                                    
                                    if (entities.size() == 1) {
                                        sendMessage("Removed " + entities.iterator().next() + " from priority list", ChatFormatting.YELLOW);
                                    } else {
                                        sendMessage("Removed " + entities.size() + " entities from priority list", ChatFormatting.YELLOW);
                                    }
                                } else {
                                    sendMessage("Filter system not initialized!", ChatFormatting.RED);
                                }
                                return 1;
                            })
                        )
                    )

                    .then(Commands.literal("clear")
                        .executes(context -> {
                            if (LockOn.getFilterConfig() != null) {
                                int count = LockOn.getFilterConfig().getPriorityEntities().size();
                                LockOn.getFilterConfig().clearPriority();
                                sendMessage("Cleared " + count + " entities from priority list", ChatFormatting.YELLOW);
                            } else {
                                sendMessage("Filter system not initialized!", ChatFormatting.RED);
                            }
                            return 1;
                        })
                    )
                    .then(Commands.literal("list")
                        .executes(context -> {
                            if (LockOn.getFilterConfig() != null) {
                                Set<String> priority = LockOn.getFilterConfig().getPriorityEntities();
                                sendMessage("Priority entities (" + priority.size() + "):", ChatFormatting.GOLD);
                                for (String entity : priority) {
                                    sendMessage("  - " + entity, ChatFormatting.GREEN);
                                }
                            } else {
                                sendMessage("Filter system not initialized!", ChatFormatting.RED);
                            }
                            return 1;
                        })
                    )
                )
                .then(Commands.literal("only-priority")
                    .executes(context -> {
                        boolean current = LockOn.ClientConfig.onlyPriorityEntities.get();
                        LockOn.ClientConfig.onlyPriorityEntities.set(!current);
                        
                        sendMessage("Only priority entities " + (!current ? "enabled" : "disabled"), 
                                  !current ? ChatFormatting.GREEN : ChatFormatting.RED);
                        return 1;
                    })
                )
            )
            .then(Commands.literal("hud")
                .then(Commands.literal("position")
                    .then(Commands.argument("x", IntegerArgumentType.integer(0, 2000))
                        .then(Commands.argument("y", IntegerArgumentType.integer(0, 2000))
                            .executes(context -> {
                                int x = IntegerArgumentType.getInteger(context, "x");
                                int y = IntegerArgumentType.getInteger(context, "y");
                                
                                LockOn.ClientConfig.hudX.set(x);
                                LockOn.ClientConfig.hudY.set(y);
                                
                                sendMessage("HUD position set to X: " + x + ", Y: " + y, ChatFormatting.GREEN);
                                return 1;
                            })
                        )
                    )
                )
                .then(Commands.literal("toggle")
                    .executes(context -> {
                        boolean current = LockOn.ClientConfig.enableHUD.get();
                        LockOn.ClientConfig.enableHUD.set(!current);
                        
                        sendMessage("HUD " + (!current ? "enabled" : "disabled"), 
                                  !current ? ChatFormatting.GREEN : ChatFormatting.RED);
                        return 1;
                    })
                )
                .then(Commands.literal("scale")
                    .then(Commands.argument("scale", DoubleArgumentType.doubleArg(0.5, 3.0))
                        .executes(context -> {
                            double scale = DoubleArgumentType.getDouble(context, "scale");
                            LockOn.ClientConfig.hudScale.set(scale);
                            
                            sendMessage("HUD scale set to " + scale, ChatFormatting.GREEN);
                            return 1;
                        })
                    )
                )
                .then(Commands.literal("opacity")
                    .then(Commands.argument("opacity", IntegerArgumentType.integer(0, 255))
                        .executes(context -> {
                            int opacity = IntegerArgumentType.getInteger(context, "opacity");
                            LockOn.ClientConfig.backgroundOpacity.set(opacity);
                            
                            sendMessage("HUD background opacity set to " + opacity, ChatFormatting.GREEN);
                            return 1;
                        })
                    )
                )
                .then(Commands.literal("border")
                    .executes(context -> {
                        boolean current = LockOn.ClientConfig.showBorder.get();
                        LockOn.ClientConfig.showBorder.set(!current);
                        
                        sendMessage("HUD border " + (!current ? "enabled" : "disabled"), 
                                  !current ? ChatFormatting.GREEN : ChatFormatting.RED);
                        return 1;
                    })
                )
                .then(Commands.literal("width")
                    .executes(context -> {
                        boolean current = LockOn.ClientConfig.dynamicWidth.get();
                        LockOn.ClientConfig.dynamicWidth.set(!current);
                        
                        sendMessage("Dynamic width " + (!current ? "enabled" : "disabled"), 
                                  !current ? ChatFormatting.GREEN : ChatFormatting.RED);
                        return 1;
                    })
                )
            )
            .then(Commands.literal("reload")
                .executes(context -> {
                    LockOn.reloadConfig();
                    sendMessage("LockOn configuration reloaded!", ChatFormatting.GREEN);
                    return 1;
                })
            )
        );
    }
}