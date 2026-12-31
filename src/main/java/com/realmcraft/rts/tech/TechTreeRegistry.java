package com.realmcraft.rts.tech;

import java.util.*;

public class TechTreeRegistry {
    public record TechNode(
        String id, String branch, int tier,
        int wood, int stone, int iron, int gold, String[] requires
    ) {}

    private final Map<String, TechNode> nodes = new LinkedHashMap<>();
    private final Map<UUID, Set<String>> unlockedByPlayer = new HashMap<>();

    public void bootstrapDefaults() {
        register(new TechNode("iron_spears", "military", 1, 50, 0, 60, 30, new String[]{}));
        register(new TechNode("fletching", "military", 1, 80, 0, 30, 40, new String[]{}));
        register(new TechNode("diamond_trim", "military", 2, 40, 40, 95, 85, new String[]{"iron_spears"}));
        register(new TechNode("efficiency_tools", "economy", 1, 75, 50, 30, 25, new String[]{}));
        register(new TechNode("reinforced_masonry", "economy", 2, 90, 130, 50, 40, new String[]{"efficiency_tools"}));
        register(new TechNode("banner_march", "economy", 3, 80, 60, 75, 110, new String[]{"reinforced_masonry", "fletching"}));
        register(new TechNode("spatial_grid", "optimization", 1, 45, 65, 45, 40, new String[]{}));
        register(new TechNode("delta_packets", "optimization", 2, 60, 80, 75, 85, new String[]{"spatial_grid"}));
    }

    private void register(TechNode node) {
        nodes.put(node.id, node);
    }

    public boolean canUnlock(UUID playerId, String techId) {
        TechNode node = nodes.get(techId);
        if (node == null) return false;
        Set<String> unlocked = unlockedByPlayer.computeIfAbsent(playerId, k -> new HashSet<>());
        if (unlocked.contains(techId)) return false;
        for (String req : node.requires) {
            if (!unlocked.contains(req)) return false;
        }
        return true;
    }

    public boolean unlock(UUID playerId, String techId) {
        if (!canUnlock(playerId, techId)) return false;
        unlockedByPlayer.computeIfAbsent(playerId, k -> new HashSet<>()).add(techId);
        return true;
    }
}
