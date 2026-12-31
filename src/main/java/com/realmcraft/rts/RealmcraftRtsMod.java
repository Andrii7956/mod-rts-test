package com.realmcraft.rts;

import com.realmcraft.rts.building.BaseBlueprintManager;
import com.realmcraft.rts.entity.RtsEntityRegistry;
import com.realmcraft.rts.network.MultiplayerBattleServer;
import com.realmcraft.rts.network.RtsCommandPayload;
import com.realmcraft.rts.network.WorldMapSyncPayload;
import com.realmcraft.rts.perf.SpatialHashOptimizer;
import com.realmcraft.rts.perf.TickBudgetScheduler;
import com.realmcraft.rts.quest.QuestEngine;
import com.realmcraft.rts.squad.SquadManager;
import com.realmcraft.rts.tech.TechTreeRegistry;
import com.realmcraft.rts.world.StrategicWorldMap;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RealmcraftRtsMod implements ModInitializer {
    public static final String MOD_ID = "realmcraft_rts";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final int MAX_BATTLE_UNITS_CAP = 160;
    public static final double TICK_BUDGET_MS = 6.0;
    public static final boolean SPATIAL_HASH_ENABLED = true;
    public static final boolean BATCH_PACKETS_ENABLED = true;
    public static final boolean DELTA_COMPRESSION_ENABLED = true;

    public static final SquadManager SQUADS = new SquadManager();
    public static final BaseBlueprintManager BLUEPRINTS = new BaseBlueprintManager();
    public static final TechTreeRegistry TECH_TREE = new TechTreeRegistry();
    public static final QuestEngine QUESTS = new QuestEngine();
    public static final StrategicWorldMap WORLD_MAP = new StrategicWorldMap();
    public static final SpatialHashOptimizer SPATIAL_HASH = new SpatialHashOptimizer(16);
    public static final TickBudgetScheduler TICK_SCHEDULER = new TickBudgetScheduler(TICK_BUDGET_MS, 4);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        RtsEntityRegistry.registerAll();
        TECH_TREE.bootstrapDefaults();
        QUESTS.bootstrapDefaults();
        WORLD_MAP.bootstrapRegions();

        // Fabric 1.21.1 CustomPayload registration
        PayloadTypeRegistry.playC2S().register(RtsCommandPayload.ID, RtsCommandPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(WorldMapSyncPayload.ID, WorldMapSyncPayload.CODEC);

        MultiplayerBattleServer.registerReceivers();

        ServerLifecycleEvents.SERVER_STARTED.register(server ->
            LOGGER.info("{} initialized (cap={} units, spatialHash={}, budget={}ms)",
                MOD_ID, MAX_BATTLE_UNITS_CAP, SPATIAL_HASH_ENABLED, TICK_BUDGET_MS)
        );
    }
}
