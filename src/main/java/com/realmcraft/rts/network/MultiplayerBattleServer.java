package com.realmcraft.rts.network;

import com.realmcraft.rts.RealmcraftRtsMod;
import com.realmcraft.rts.entity.RtsNpcEntity;
import com.realmcraft.rts.squad.SquadManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.ArrayList;
import java.util.List;

public final class MultiplayerBattleServer {
    public static void registerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(RtsCommandPayload.ID, (payload, context) -> {
            context.server().execute(() -> handleCommand(context.player(), payload));
        });
    }

    private static void handleCommand(ServerPlayerEntity player, RtsCommandPayload payload) {
        ServerWorld world = player.getServerWorld();
        switch (payload.action()) {
            case "MOVE", "ATTACK_MOVE" -> {
                List<RtsNpcEntity> owned = new ArrayList<>();
                for (int entityId : payload.unitIds()) {
                    var e = world.getEntityById(entityId);
                    if (e instanceof RtsNpcEntity npc && player.getUuid().equals(npc.getCommanderId())) {
                        owned.add(npc);
                    }
                }
                SquadManager.Formation f = parseFormation(payload.extra());
                RealmcraftRtsMod.SQUADS.orderFormationMove(owned, payload.target(), f, "ATTACK_MOVE".equals(payload.action()));
            }
            case "BUILD" -> {
                boolean ok = RealmcraftRtsMod.BLUEPRINTS.placeStructure(world, payload.extra(), payload.target());
                if (ok) RealmcraftRtsMod.QUESTS.advance(player.getUuid(), "build", 1);
            }
            case "RESEARCH" -> {
                if (RealmcraftRtsMod.TECH_TREE.unlock(player.getUuid(), payload.extra())) {
                    RealmcraftRtsMod.QUESTS.advance(player.getUuid(), "research", 1);
                }
            }
            default -> RealmcraftRtsMod.LOGGER.warn("Unknown RTS action: {}", payload.action());
        }
    }

    private static SquadManager.Formation parseFormation(String raw) {
        return switch (raw.toUpperCase()) {
            case "WEDGE" -> SquadManager.Formation.WEDGE;
            case "SHIELDWALL" -> SquadManager.Formation.SHIELDWALL;
            case "SCATTER" -> SquadManager.Formation.SCATTER;
            default -> SquadManager.Formation.LINE;
        };
    }
}
