package com.shin.lockon.config;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class FilterConfig {
    // Lista de entidades que serao ignoradas pelo LockOn
    private Set<String> blacklistedEntities;
    
    // Lista de entidades que serao priorizadas
    private Set<String> priorityEntities;
    
    private ConfigLoader.Config config;
    
    public FilterConfig(ConfigLoader.Config config) {
        this.config = config;
        this.blacklistedEntities = new HashSet<>(Arrays.asList(config.blacklisted_entities));
        this.priorityEntities = new HashSet<>(Arrays.asList(config.priority_entities));
    }
    
    public boolean shouldTargetEntity(Entity entity, Player player) {
        // Verifica se e uma entidade viva
        if (!(entity instanceof LivingEntity)) {
            return false;
        }
        
        // Nao targeta a si mesmo
        if (entity == player) {
            return false;
        }
        
        // Obtem o ID da entidade
        ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        String entityIdString = entityId != null ? entityId.toString() : "";
        
        // DEBUG: Log da entidade sendo verificada
        System.out.println("[LockOn DEBUG] Checking entity: " + entityIdString);
        
        // Verifica se esta na blacklist PRIMEIRO
        if (isBlacklisted(entityIdString)) {
            System.out.println("[LockOn DEBUG] Entity is blacklisted: " + entityIdString);
            return false;
        }
        
        // Se "only priority entities" estiver ativo
        if (com.shin.lockon.LockOn.ClientConfig.onlyPriorityEntities.get()) {
            System.out.println("[LockOn DEBUG] Only priority mode enabled");
            boolean isInPriorityList = isPriority(entityIdString);
            System.out.println("[LockOn DEBUG] Is in priority list: " + isInPriorityList + " for " + entityIdString);
            
            // APENAS aceita se estiver na lista de prioridade
            return isInPriorityList;
        }
        
        // Se chegou aqui, aplica os filtros normais
        if (com.shin.lockon.LockOn.ClientConfig.ignorePlayers.get() && entity instanceof Player) {
            return false;
        }
        
        if (com.shin.lockon.LockOn.ClientConfig.ignorePeacefulMobs.get() && entity instanceof Animal) {
            return false;
        }
        
        if (com.shin.lockon.LockOn.ClientConfig.ignoreTamedMobs.get() && entity instanceof TamableAnimal) {
            TamableAnimal tameable = (TamableAnimal) entity;
            if (tameable.isTame()) {
                return false;
            }
        }
        
        return true;
    }
    
    public boolean isBlacklisted(String entityId) {
        return blacklistedEntities.contains(entityId);
    }
    
    public boolean isPriority(String entityId) {
        return priorityEntities.contains(entityId);
    }
    
    public boolean isPriorityEntity(Entity entity) {
        // Prioriza mobs hostis se configurado
        if (com.shin.lockon.LockOn.ClientConfig.prioritizeHostileMobs.get() && entity instanceof Monster) {
            return true;
        }
        
        ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        String entityIdString = entityId != null ? entityId.toString() : "";
        return isPriority(entityIdString);
    }
    
    public void addToBlacklist(String entityId) {
        blacklistedEntities.add(entityId);
        saveToConfig();
    }
    
    public void removeFromBlacklist(String entityId) {
        blacklistedEntities.remove(entityId);
        saveToConfig();
    }
    
    public void addToPriority(String entityId) {
        priorityEntities.add(entityId);
        saveToConfig();
    }
    
    public void removeFromPriority(String entityId) {
        priorityEntities.remove(entityId);
        saveToConfig();
    }
    
    private void saveToConfig() {
        config.blacklisted_entities = blacklistedEntities.toArray(new String[0]);
        config.priority_entities = priorityEntities.toArray(new String[0]);
        ConfigLoader.saveConfig(config);
    }
    
    public Set<String> getBlacklistedEntities() {
        return new HashSet<>(blacklistedEntities);
    }
    
    public Set<String> getPriorityEntities() {
        return new HashSet<>(priorityEntities);
    }

    public void clearBlacklist() {
        blacklistedEntities.clear();
        saveToConfig();
    }

    public void clearPriority() {
        priorityEntities.clear();
        saveToConfig();
    }
}