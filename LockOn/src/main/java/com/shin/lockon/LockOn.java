package com.shin.lockon;

import com.shin.lockon.config.FilterConfig;
import com.shin.lockon.config.ConfigLoader;
import com.shin.lockon.commands.LockOnCommands;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraft.commands.Commands;
import org.apache.commons.lang3.tuple.Pair;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(LockOn.MODID)
public class LockOn {
    // Directly reference a log4j logger.

    public static final String MODID = "lockon";
    private static FilterConfig filterConfig;
    private static ConfigLoader.Config loadedConfig;

    public LockOn() {
        ModLoadingContext.get().registerConfig(Type.CLIENT, CLIENT_SPEC);
        
        // Registra o evento de setup comum
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
        
        if (FMLEnvironment.dist == Dist.CLIENT) {
            FMLJavaModLoadingContext.get().getModEventBus().addListener(LockOnHandler::client);
            FMLJavaModLoadingContext.get().getModEventBus().addListener(LockOnHandler::keyBind);
        }
        
        // Registra esta classe para eventos do Forge
        MinecraftForge.EVENT_BUS.register(this);
    }
    
    private void setup(final FMLCommonSetupEvent event) {
        // Carrega a configuração de filtros
        loadedConfig = ConfigLoader.loadConfig();
        filterConfig = new FilterConfig(loadedConfig);
    }
    
    
    public static FilterConfig getFilterConfig() {
        return filterConfig;
    }
    
    public static void reloadConfig() {
        loadedConfig = ConfigLoader.loadConfig();
        filterConfig = new FilterConfig(loadedConfig);
    }

    public static final ClientConfig CLIENT;
    public static final ForgeConfigSpec CLIENT_SPEC;

    static {
        final Pair<ClientConfig, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(ClientConfig::new);
        CLIENT_SPEC = specPair.getRight();
        CLIENT = specPair.getLeft();
    }

    public static class ClientConfig {
        public static ForgeConfigSpec.BooleanValue renderIcons;
        public static ForgeConfigSpec.ConfigValue<? extends String> color;
        public static ForgeConfigSpec.DoubleValue width;
        public static ForgeConfigSpec.IntValue range;
        public static ForgeConfigSpec.DoubleValue height;
        
        // Configurações de filtro
        public static ForgeConfigSpec.BooleanValue enableEntityFilter;
        public static ForgeConfigSpec.BooleanValue ignorePeacefulMobs;
        public static ForgeConfigSpec.BooleanValue ignoreTamedMobs;
        public static ForgeConfigSpec.BooleanValue ignorePlayers;
        public static ForgeConfigSpec.BooleanValue requireLineOfSight;
        public static ForgeConfigSpec.BooleanValue prioritizeHostileMobs;
        public static ForgeConfigSpec.BooleanValue onlyPriorityEntities; // NOVA CONFIGURAÇÃO
        
        // CONFIGURAÇÕES DE HUD
        public static ForgeConfigSpec.BooleanValue enableHUD;
        public static ForgeConfigSpec.IntValue hudX;
        public static ForgeConfigSpec.IntValue hudY;
        public static ForgeConfigSpec.BooleanValue showDistance;
        public static ForgeConfigSpec.BooleanValue showHealth;
        public static ForgeConfigSpec.DoubleValue hudScale;
        public static ForgeConfigSpec.IntValue backgroundOpacity;
        public static ForgeConfigSpec.BooleanValue dynamicWidth;
        public static ForgeConfigSpec.BooleanValue showBorder;
        
        public ClientConfig(ForgeConfigSpec.Builder builder) {
            builder.push("client");
            
            // Configurações existentes
            renderIcons = builder
                    .comment("Render the lock on icon around the targeted enemy")
                    .define("render_icon", true);
            color = builder
                    .comment("Color of lock on, #RRGGBBAA format")
                    .define("color","#FFFF00FF");
            range = builder
                    .comment("Range at which mobs can be locked on to")
                    .defineInRange("range",16,0,500);
            width = builder
                    .comment("Width of triangle")
                    .defineInRange("width",1,0,10d);
            height = builder
                    .comment("Height of triangle")
                    .defineInRange("height",.25f,0,10d);
            
            builder.pop();
            
            // Configurações de filtro
            builder.push("filter");
            
            enableEntityFilter = builder
                    .comment("Enable entity filtering system")
                    .define("enable_filter", true);
            ignorePeacefulMobs = builder
                    .comment("Ignore peaceful mobs (animals, villagers, etc)")
                    .define("ignore_peaceful", false);
            ignoreTamedMobs = builder
                    .comment("Ignore tamed mobs (pets)")
                    .define("ignore_tamed", true);
            ignorePlayers = builder
                    .comment("Ignore other players")
                    .define("ignore_players", false);
            requireLineOfSight = builder
                    .comment("Require line of sight to lock on")
                    .define("require_line_of_sight", true);
            prioritizeHostileMobs = builder
                    .comment("Prioritize hostile mobs when selecting targets")
                    .define("prioritize_hostile", true);
            onlyPriorityEntities = builder
                    .comment("Only target entities in the priority list")
                    .define("only_priority_entities", false);
            
            builder.pop();
            
            // CONFIGURAÇÕES DE HUD
            builder.push("hud");
            
            enableHUD = builder
                    .comment("Enable the target HUD display")
                    .define("enable_hud", true);
            hudX = builder
                    .comment("HUD X position on screen (0 = left edge)")
                    .defineInRange("hud_x", 20, 0, 2000);
            hudY = builder
                    .comment("HUD Y position on screen (0 = top edge)")
                    .defineInRange("hud_y", 20, 0, 2000);
            showDistance = builder
                    .comment("Show distance to target in HUD")
                    .define("show_distance", true);
            showHealth = builder
                    .comment("Show target health in HUD")
                    .define("show_health", true);
            hudScale = builder
                    .comment("HUD scale multiplier")
                    .defineInRange("hud_scale", 1.0, 0.5, 3.0);
            backgroundOpacity = builder
                    .comment("Background opacity (0 = transparent, 255 = opaque)")
                    .defineInRange("background_opacity", 128, 0, 255);
            dynamicWidth = builder
                    .comment("Adjust HUD width based on content")
                    .define("dynamic_width", true);
            showBorder = builder
                    .comment("Show border around HUD")
                    .define("show_border", true);
            
            builder.pop();
        }
    }

    /*public static Optional<Entity> rayTrace(PlayerEntity player) {
        double distance = 64;
        Vector3d vector3d = player.getEyePosition(1);
        Vector3d vector3d1 = player.getLook(1.0F);
        Vector3d vector3d2 = vector3d.add(vector3d1.x * distance, vector3d1.y * distance, vector3d1.z * distance);
        Entity pointedEntity = null;
        List<Entity> list = player.world.getEntitiesInAABBexcluding(player, player.getBoundingBox()
                        .expand(vector3d1.x * distance, vector3d1.y * distance, vector3d1.z * distance).grow(1.0D, 1.0D, 1.0D),
                EntityPredicates.NOT_SPECTATING);
        double d2 = distance;

        for (int j = 0; j < list.size(); ++j) {
            Entity entity1 = list.get(j);
            AxisAlignedBB axisalignedbb = entity1.getBoundingBox().grow(entity1.getCollisionBorderSize());
            EntityRayTraceResult entityraytraceresult = ProjectileHelper.rayTraceEntities(player.world, player, vector3d, vector3d2, axisalignedbb,
                    (entity) -> !entity.isSpectator() && entity.canBeCollidedWith());
            if (axisalignedbb.contains(vector3d)) {
                if (d2 >= 0.0D) {
                    pointedEntity = entity1;
                    d2 = 0.0D;
                }
            } else if (entityraytraceresult != null) {
                double d3 = vector3d.distanceTo(entityraytraceresult.getHitVec());

                if (d3 < d2 || d2 == 0.0D) {
                    if (entity1.getLowestRidingEntity() == player.getLowestRidingEntity() && !entity1.canRiderInteract()) {
                        if (d2 == 0.0D) {
                            pointedEntity = entity1;
                        }
                    } else {
                        pointedEntity = entity1;
                        d2 = d3;
                    }
                }
            }
        }
        return Optional.ofNullable(pointedEntity);
    }*/
}