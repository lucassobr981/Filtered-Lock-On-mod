package com.shin.lockon;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = LockOn.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class LockOnHUD {
    
    private static final Minecraft mc = Minecraft.getInstance();
    
    @SubscribeEvent
    public static void onRenderGuiOverlay(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay().id().toString().equals("minecraft:hotbar")) {
            renderLockOnHUD(event.getPoseStack());
        }
    }
    
    private static void renderLockOnHUD(PoseStack poseStack) {
        if (mc.player == null || mc.level == null) return;
        if (!LockOn.ClientConfig.enableHUD.get()) return;
        
        Entity target = LockOnHandler.getTargetedEntity();
        if (target == null || !LockOnHandler.isLockedOn()) return;
        
        Font font = mc.font;
        
        // Posição configurável do HUD
        int hudX = LockOn.ClientConfig.hudX.get();
        int hudY = LockOn.ClientConfig.hudY.get();
        double scale = LockOn.ClientConfig.hudScale.get();
        
        poseStack.pushPose();
        poseStack.scale((float)scale, (float)scale, 1.0f);
        
        // Ajusta posição baseada na escala
        int scaledX = (int)(hudX / scale);
        int scaledY = (int)(hudY / scale);
        
        // Prepara os textos que serão exibidos
        List<Component> hudTexts = new ArrayList<>();
        
        // Título
        hudTexts.add(Component.literal("§6§lTARGET LOCKED"));
        
        // Nome da entidade
        String entityName = getEntityDisplayName(target);
        hudTexts.add(Component.literal("§f" + entityName));
        
        // Distância (se habilitado)
        if (LockOn.ClientConfig.showDistance.get()) {
            double distance = mc.player.distanceTo(target);
            String distanceStr = String.format("%.1f", distance);
            hudTexts.add(Component.literal("§7Distance: §a" + distanceStr + "m"));
        }
        
        // Vida (se habilitado e for LivingEntity)
        if (LockOn.ClientConfig.showHealth.get() && target instanceof LivingEntity livingTarget) {
            float health = livingTarget.getHealth();
            float maxHealth = livingTarget.getMaxHealth();
            String healthStr = String.format("%.1f/%.1f", health, maxHealth);
            
            // Cor da vida baseada na porcentagem
            float healthPercent = health / maxHealth;
            String healthColor = "§c"; // Vermelho
            if (healthPercent > 0.6f) healthColor = "§a"; // Verde
            else if (healthPercent > 0.3f) healthColor = "§e"; // Amarelo
            
            hudTexts.add(Component.literal("§7Health: " + healthColor + healthStr));
        }
        
        // Calcula largura dinâmica ou usa largura fixa
        int hudWidth;
        if (LockOn.ClientConfig.dynamicWidth.get()) {
            hudWidth = 0;
            for (Component text : hudTexts) {
                int textWidth = font.width(text);
                if (textWidth > hudWidth) {
                    hudWidth = textWidth;
                }
            }
            hudWidth += 10; // Padding
        } else {
            hudWidth = 190; // Largura fixa
        }
        
        int hudHeight = hudTexts.size() * 12 + 4; // 12 pixels por linha + padding
        
        // Background com opacidade configurável
        int backgroundOpacity = LockOn.ClientConfig.backgroundOpacity.get();
        if (backgroundOpacity > 0) {
            int bgColor = (backgroundOpacity << 24); // Preto com opacidade configurável
            fill(poseStack, scaledX - 5, scaledY - 5, scaledX + hudWidth, scaledY + hudHeight, bgColor);
        }
        
        // Border (se habilitado)
        if (LockOn.ClientConfig.showBorder.get()) {
            int borderColor = 0xFF555555;
            drawBorder(poseStack, scaledX - 5, scaledY - 5, scaledX + hudWidth, scaledY + hudHeight, borderColor);
        }
        
        // Renderiza os textos
        int currentY = scaledY;
        for (Component text : hudTexts) {
            font.draw(poseStack, text, scaledX, currentY, 0xFFFFFF);
            currentY += 12;
        }
        
        poseStack.popPose();
    }
    
    private static String getEntityDisplayName(Entity entity) {
        // Tenta pegar o nome customizado primeiro
        if (entity.hasCustomName()) {
            return entity.getCustomName().getString();
        }
        
        // Pega o nome do tipo da entidade
        ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (entityId != null) {
            String[] parts = entityId.toString().split(":");
            if (parts.length == 2) {
                // Formata o nome (ex: "metal_slime" -> "Metal Slime")
                String name = parts[1].replace("_", " ");
                return capitalizeWords(name);
            }
        }
        
        return "Unknown Entity";
    }
    
    private static String capitalizeWords(String str) {
        String[] words = str.split(" ");
        StringBuilder result = new StringBuilder();
        
        for (String word : words) {
            if (word.length() > 0) {
                result.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) {
                    result.append(word.substring(1).toLowerCase());
                }
                result.append(" ");
            }
        }
        
        return result.toString().trim();
    }
    
    private static void fill(PoseStack poseStack, int x1, int y1, int x2, int y2, int color) {
        net.minecraft.client.gui.GuiComponent.fill(poseStack, x1, y1, x2, y2, color);
    }
    
    private static void drawBorder(PoseStack poseStack, int x1, int y1, int x2, int y2, int color) {
        // Top
        fill(poseStack, x1, y1, x2, y1 + 1, color);
        // Bottom
        fill(poseStack, x1, y2 - 1, x2, y2, color);
        // Left
        fill(poseStack, x1, y1, x1 + 1, y2, color);
        // Right
        fill(poseStack, x2 - 1, y1, x2, y2, color);
    }
}