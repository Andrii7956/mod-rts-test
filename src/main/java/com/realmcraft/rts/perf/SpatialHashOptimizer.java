package com.realmcraft.rts.perf;

import com.realmcraft.rts.entity.RtsNpcEntity;
import java.util.*;

public class SpatialHashOptimizer {
    private final int cellSize;
    private final Map<Long, List<RtsNpcEntity>> buckets = new HashMap<>(512);

    public SpatialHashOptimizer(int cellSize) {
        this.cellSize = Math.max(8, cellSize);
    }

    private long key(int cx, int cz) {
        return (((long) cx) << 32) ^ (cz & 0xffffffffL);
    }

    public void rebuild(Collection<RtsNpcEntity> units) {
        buckets.clear();
        for (RtsNpcEntity u : units) {
            if (!u.isAlive()) continue;
            long k = key((int) Math.floor(u.getX() / cellSize), (int) Math.floor(u.getZ() / cellSize));
            buckets.computeIfAbsent(k, ignored -> new ArrayList<>(8)).add(u);
        }
    }

    public RtsNpcEntity findNearestEnemy(RtsNpcEntity self, double radius) {
        int minX = (int) Math.floor((self.getX() - radius) / cellSize);
        int maxX = (int) Math.floor((self.getX() + radius) / cellSize);
        int minZ = (int) Math.floor((self.getZ() - radius) / cellSize);
        int maxZ = (int) Math.floor((self.getZ() + radius) / cellSize);
        double bestDistSq = radius * radius;
        RtsNpcEntity best = null;

        for (int cx = minX; cx <= maxX; cx++) {
            for (int cz = minZ; cz <= maxZ; cz++) {
                List<RtsNpcEntity> bucket = buckets.get(key(cx, cz));
                if (bucket == null) continue;
                for (RtsNpcEntity other : bucket) {
                    if (other == self || other.getFactionId() == self.getFactionId() || !other.isAlive()) continue;
                    double d2 = self.squaredDistanceTo(other);
                    if (d2 < bestDistSq) {
                        bestDistSq = d2;
                        best = other;
                    }
                }
            }
        }
        return best;
    }
}
