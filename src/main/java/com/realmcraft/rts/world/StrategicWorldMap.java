package com.realmcraft.rts.world;

import java.util.*;

public class StrategicWorldMap {
    public record Region(
        String id, String biomeId, String ownerFaction, int garrisonPower,
        int woodPerTick, int stonePerTick, int ironPerTick, int goldPerTick
    ) {}

    private final Map<String, Region> regions = new LinkedHashMap<>();

    public void bootstrapRegions() {
        register(new Region("emerald_meadows", "minecraft:plains", "player", 12, 8, 4, 2, 3));
        register(new Region("pine_ridge", "minecraft:taiga", "enemy", 10, 10, 9, 3, 2));
        register(new Region("iron_canyon", "minecraft:windswept_hills", "enemy", 16, 2, 8, 12, 4));
        register(new Region("golden_mesa", "minecraft:badlands", "enemy", 14, 2, 5, 4, 13));
        register(new Region("obsidian_gate", "minecraft:basalt_deltas", "enemy", 26, 6, 10, 12, 15));
    }

    private void register(Region r) {
        regions.put(r.id, r);
    }

    public boolean tryCapture(String regionId, String attackerFaction, int attackPower) {
        Region r = regions.get(regionId);
        if (r == null || r.ownerFaction.equals(attackerFaction)) return false;
        if (attackPower > r.garrisonPower) {
            regions.put(regionId, new Region(
                r.id, r.biomeId, attackerFaction, Math.max(8, attackPower / 2),
                r.woodPerTick, r.stonePerTick, r.ironPerTick, r.goldPerTick
            ));
            return true;
        }
        return false;
    }

    public Collection<Region> getRegions() {
        return regions.values();
    }
}
