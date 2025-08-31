package com.shin.lockon.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigLoader {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FMLPaths.CONFIGDIR.get().resolve("lockon-filter.json");
    
    public static class Config {
        public String[] blacklisted_entities = new String[]{
            "minecraft:item",
            "minecraft:experience_orb",
            "minecraft:arrow",
            "minecraft:spectral_arrow",
            "minecraft:trident",
            "minecraft:armor_stand",
            "minecraft:painting",
            "minecraft:item_frame",
            "minecraft:leash_knot",
            "minecraft:boat",
            "minecraft:minecart",
            "minecraft:tnt"
        };
        
        public String[] priority_entities = new String[]{
            "minecraft:zombie",
            "minecraft:skeleton",
            "minecraft:creeper",
            "minecraft:spider",
            "minecraft:enderman",
            "minecraft:witch",
            "minecraft:phantom",
            "minecraft:blaze",
            "minecraft:ghast",
            "minecraft:magma_cube",
            "minecraft:slime",
            "minecraft:wither_skeleton",
            "minecraft:husk",
            "minecraft:drowned",
            "minecraft:guardian",
            "minecraft:elder_guardian"
        };
    }
    
    public static Config loadConfig() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                String json = new String(Files.readAllBytes(CONFIG_PATH));
                return GSON.fromJson(json, Config.class);
            } else {
                // Cria arquivo de configuração padrão
                Config defaultConfig = new Config();
                saveConfig(defaultConfig);
                return defaultConfig;
            }
        } catch (IOException e) {
            System.err.println("[LockOn] Error loading config file: " + e.getMessage());
            return new Config();
        }
    }
    
    public static void saveConfig(Config config) {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.write(CONFIG_PATH, GSON.toJson(config).getBytes());
        } catch (IOException e) {
            System.err.println("[LockOn] Error saving config file: " + e.getMessage());
        }
    }
}