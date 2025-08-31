package com.shin.lockon.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.shin.lockon.LockOn;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LockOnCommands {
    
    // Provider de sugestões que inclui TODAS as entidades E os wildcards
    private static final SuggestionProvider<CommandSourceStack> ENTITY_AND_WILDCARD_SUGGESTIONS = (context, builder) -> {
        // Todas as entidades individuais
        Stream<String> entityIds = ForgeRegistries.ENTITY_TYPES.getKeys().stream()
            .map(ResourceLocation::toString);
        
        // Wildcards por namespace
        Stream<String> wildcards = ForgeRegistries.ENTITY_TYPES.getKeys().stream()
            .map(ResourceLocation::getNamespace)
            .distinct()
            .map(ns -> ns + ":*");
        
        // Combina ambos
        Stream<String> allSuggestions = Stream.concat(entityIds, wildcards);
        
        return SharedSuggestionProvider.suggest(allSuggestions, builder);
    };
    
    // Provider apenas para entidades existentes (para remove)
    private static final SuggestionProvider<CommandSourceStack> ENTITY_SUGGESTIONS = (context, builder) -> {
        Stream<ResourceLocation> entityIds = ForgeRegistries.ENTITY_TYPES.getKeys().stream();
        return SharedSuggestionProvider.suggest(
            entityIds.map(ResourceLocation::toString), 
            builder
        );
    };
    
    // Método para processar wildcards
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

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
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
                                        context.getSource().sendFailure(
                                            Component.literal("No entities found matching: " + input)
                                                .withStyle(ChatFormatting.RED)
                                        );
                                        return 0;
                                    }
                                    
                                    for (String entity : entities) {
                                        LockOn.getFilterConfig().addToBlacklist(entity);
                                    }
                                    
                                    if (entities.size() == 1) {
                                        context.getSource().sendSuccess(
                                            Component.literal("Added " + entities.iterator().next() + " to blacklist")
                                                .withStyle(ChatFormatting.GREEN), 
                                            false
                                        );
                                    } else {
                                        context.getSource().sendSuccess(
                                            Component.literal("Added " + entities.size() + " entities to blacklist from: " + input)
                                                .withStyle(ChatFormatting.GREEN), 
                                            false
                                        );
                                    }
                                } else {
                                    context.getSource().sendFailure(
                                        Component.literal("Filter system not initialized!")
                                            .withStyle(ChatFormatting.RED)
                                    );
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
                                        context.getSource().sendSuccess(
                                            Component.literal("Removed " + entities.iterator().next() + " from blacklist")
                                                .withStyle(ChatFormatting.YELLOW), 
                                            false
                                        );
                                    } else {
                                        context.getSource().sendSuccess(
                                            Component.literal("Removed " + entities.size() + " entities from blacklist")
                                                .withStyle(ChatFormatting.YELLOW), 
                                            false
                                        );
                                    }
                                } else {
                                    context.getSource().sendFailure(
                                        Component.literal("Filter system not initialized!")
                                            .withStyle(ChatFormatting.RED)
                                    );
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
                                context.getSource().sendSuccess(
                                    Component.literal("Cleared " + count + " entities from blacklist")
                                        .withStyle(ChatFormatting.YELLOW), 
                                    false
                                );
                            } else {
                                context.getSource().sendFailure(
                                    Component.literal("Filter system not initialized!")
                                        .withStyle(ChatFormatting.RED)
                                );
                            }
                            return 1;
                        })
                    )
                    .then(Commands.literal("list")
                        .executes(context -> {
                            if (LockOn.getFilterConfig() != null) {
                                Set<String> blacklisted = LockOn.getFilterConfig().getBlacklistedEntities();
                                context.getSource().sendSuccess(
                                    Component.literal("Blacklisted entities (" + blacklisted.size() + "):")
                                        .withStyle(ChatFormatting.GOLD), 
                                    false
                                );
                                for (String entity : blacklisted) {
                                    context.getSource().sendSuccess(
                                        Component.literal("  - " + entity)
                                            .withStyle(ChatFormatting.RED), 
                                        false
                                    );
                                }
                            } else {
                                context.getSource().sendFailure(
                                    Component.literal("Filter system not initialized!")
                                        .withStyle(ChatFormatting.RED)
                                );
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
                                        context.getSource().sendFailure(
                                            Component.literal("No entities found matching: " + input)
                                                .withStyle(ChatFormatting.RED)
                                        );
                                        return 0;
                                    }
                                    
                                    for (String entity : entities) {
                                        LockOn.getFilterConfig().addToPriority(entity);
                                    }
                                    
                                    if (entities.size() == 1) {
                                        context.getSource().sendSuccess(
                                            Component.literal("Added " + entities.iterator().next() + " to priority list")
                                                .withStyle(ChatFormatting.GREEN), 
                                            false
                                        );
                                    } else {
                                        context.getSource().sendSuccess(
                                            Component.literal("Added " + entities.size() + " entities to priority list from: " + input)
                                                .withStyle(ChatFormatting.GREEN), 
                                            false
                                        );
                                    }
                                } else {
                                    context.getSource().sendFailure(
                                        Component.literal("Filter system not initialized!")
                                            .withStyle(ChatFormatting.RED)
                                    );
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
                                        context.getSource().sendSuccess(
                                            Component.literal("Removed " + entities.iterator().next() + " from priority list")
                                                .withStyle(ChatFormatting.YELLOW), 
                                            false
                                        );
                                    } else {
                                        context.getSource().sendSuccess(
                                            Component.literal("Removed " + entities.size() + " entities from priority list")
                                                .withStyle(ChatFormatting.YELLOW), 
                                            false
                                        );
                                    }
                                } else {
                                    context.getSource().sendFailure(
                                        Component.literal("Filter system not initialized!")
                                            .withStyle(ChatFormatting.RED)
                                    );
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
                                context.getSource().sendSuccess(
                                    Component.literal("Cleared " + count + " entities from priority list")
                                        .withStyle(ChatFormatting.YELLOW), 
                                    false
                                );
                            } else {
                                context.getSource().sendFailure(
                                    Component.literal("Filter system not initialized!")
                                        .withStyle(ChatFormatting.RED)
                                );
                            }
                            return 1;
                        })
                    )
                    .then(Commands.literal("list")
                        .executes(context -> {
                            if (LockOn.getFilterConfig() != null) {
                                Set<String> priority = LockOn.getFilterConfig().getPriorityEntities();
                                context.getSource().sendSuccess(
                                    Component.literal("Priority entities (" + priority.size() + "):")
                                        .withStyle(ChatFormatting.GOLD), 
                                    false
                                );
                                for (String entity : priority) {
                                    context.getSource().sendSuccess(
                                        Component.literal("  - " + entity)
                                            .withStyle(ChatFormatting.GREEN), 
                                        false
                                    );
                                }
                            } else {
                                context.getSource().sendFailure(
                                    Component.literal("Filter system not initialized!")
                                        .withStyle(ChatFormatting.RED)
                                );
                            }
                            return 1;
                        })
                    )
                )
                .then(Commands.literal("only-priority")
                    .executes(context -> {
                        boolean current = LockOn.ClientConfig.onlyPriorityEntities.get();
                        LockOn.ClientConfig.onlyPriorityEntities.set(!current);
                        
                        context.getSource().sendSuccess(
                            Component.literal("Only priority entities " + (!current ? "enabled" : "disabled"))
                                .withStyle(!current ? ChatFormatting.GREEN : ChatFormatting.RED), 
                            false
                        );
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
                                
                                context.getSource().sendSuccess(
                                    Component.literal("HUD position set to X: " + x + ", Y: " + y)
                                        .withStyle(ChatFormatting.GREEN), 
                                    false
                                );
                                return 1;
                            })
                        )
                    )
                )
                .then(Commands.literal("toggle")
                    .executes(context -> {
                        boolean current = LockOn.ClientConfig.enableHUD.get();
                        LockOn.ClientConfig.enableHUD.set(!current);
                        
                        context.getSource().sendSuccess(
                            Component.literal("HUD " + (!current ? "enabled" : "disabled"))
                                .withStyle(!current ? ChatFormatting.GREEN : ChatFormatting.RED), 
                            false
                        );
                        return 1;
                    })
                )
                .then(Commands.literal("scale")
                    .then(Commands.argument("scale", DoubleArgumentType.doubleArg(0.5, 3.0))
                        .executes(context -> {
                            double scale = DoubleArgumentType.getDouble(context, "scale");
                            LockOn.ClientConfig.hudScale.set(scale);
                            
                            context.getSource().sendSuccess(
                                Component.literal("HUD scale set to " + scale)
                                    .withStyle(ChatFormatting.GREEN), 
                                false
                            );
                            return 1;
                        })
                    )
                )
                .then(Commands.literal("opacity")
                    .then(Commands.argument("opacity", IntegerArgumentType.integer(0, 255))
                        .executes(context -> {
                            int opacity = IntegerArgumentType.getInteger(context, "opacity");
                            LockOn.ClientConfig.backgroundOpacity.set(opacity);
                            
                            context.getSource().sendSuccess(
                                Component.literal("HUD background opacity set to " + opacity)
                                    .withStyle(ChatFormatting.GREEN), 
                                false
                            );
                            return 1;
                        })
                    )
                )
                .then(Commands.literal("border")
                    .executes(context -> {
                        boolean current = LockOn.ClientConfig.showBorder.get();
                        LockOn.ClientConfig.showBorder.set(!current);
                        
                        context.getSource().sendSuccess(
                            Component.literal("HUD border " + (!current ? "enabled" : "disabled"))
                                .withStyle(!current ? ChatFormatting.GREEN : ChatFormatting.RED), 
                            false
                        );
                        return 1;
                    })
                )
                .then(Commands.literal("width")
                    .executes(context -> {
                        boolean current = LockOn.ClientConfig.dynamicWidth.get();
                        LockOn.ClientConfig.dynamicWidth.set(!current);
                        
                        context.getSource().sendSuccess(
                            Component.literal("Dynamic width " + (!current ? "enabled" : "disabled"))
                                .withStyle(!current ? ChatFormatting.GREEN : ChatFormatting.RED), 
                            false
                        );
                        return 1;
                    })
                )
            )
            .then(Commands.literal("reload")
                .executes(context -> {
                    LockOn.reloadConfig();
                    context.getSource().sendSuccess(
                        Component.literal("LockOn configuration reloaded!")
                            .withStyle(ChatFormatting.GREEN), 
                        false
                    );
                    return 1;
                })
            )
        );
    }
}