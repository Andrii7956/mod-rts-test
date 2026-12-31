package com.realmcraft.rts.quest;

import java.util.*;

public class QuestEngine {
    public record Quest(String id, String objectiveType, int target, int wood, int stone, int iron, int gold) {}

    private final Map<String, Quest> quests = new LinkedHashMap<>();
    private final Map<UUID, Map<String, Integer>> progress = new HashMap<>();

    public void bootstrapDefaults() {
        register(new Quest("quest_build_outpost", "build", 2, 140, 100, 50, 40));
        register(new Quest("quest_first_squad", "recruit", 6, 110, 60, 90, 70));
        register(new Quest("quest_tech_step", "research", 2, 120, 100, 80, 100));
        register(new Quest("quest_border_skirmish", "defeatEnemies", 12, 140, 120, 130, 120));
        register(new Quest("quest_world_lord", "captureRegions", 3, 220, 180, 160, 200));
    }

    private void register(Quest q) {
        quests.put(q.id, q);
    }

    public int advance(UUID playerId, String objectiveType, int amount) {
        int completedCount = 0;
        var map = progress.computeIfAbsent(playerId, k -> new HashMap<>());
        for (Quest q : quests.values()) {
            if (!q.objectiveType.equals(objectiveType)) continue;
            int next = Math.min(q.target, map.getOrDefault(q.id, 0) + amount);
            map.put(q.id, next);
            if (next >= q.target) completedCount++;
        }
        return completedCount;
    }

    public Collection<Quest> getAll() {
        return quests.values();
    }
}
