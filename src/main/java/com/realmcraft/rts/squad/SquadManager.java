package com.realmcraft.rts.squad;

import com.realmcraft.rts.entity.RtsNpcEntity;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SquadManager {
    public enum Formation { LINE, WEDGE, SHIELDWALL, SCATTER }

    public record Squad(int id, String label, Formation formation, List<Integer> entityIds) {}

    private final Map<Integer, Squad> squads = new ConcurrentHashMap<>();

    public void assignSquad(int squadId, String label, List<RtsNpcEntity> units, Formation formation) {
        List<Integer> ids = new ArrayList<>(units.size());
        for (RtsNpcEntity u : units) ids.add(u.getId());
        squads.put(squadId, new Squad(squadId, label, formation, ids));
    }

    public void orderFormationMove(List<RtsNpcEntity> units, BlockPos center, Formation formation, boolean attackMove) {
        int count = units.size();
        if (count == 0) return;

        double spacing = switch (formation) {
            case SHIELDWALL -> 1.8;
            case SCATTER -> 3.6;
            case WEDGE -> 2.4;
            case LINE -> 2.5;
        };

        int cols = Math.max(3, (int) Math.ceil(Math.sqrt(count * (formation == Formation.SHIELDWALL ? 2.8 : 2.1))));
        for (int i = 0; i < count; i++) {
            double dx;
            double dz;
            if (formation == Formation.WEDGE) {
                int rank = (i == 0) ? 0 : (i + 1) / 2;
                int side = (i == 0) ? 0 : (i % 2 == 1 ? -1 : 1);
                dx = -rank * spacing * 0.85;
                dz = side * rank * spacing * 0.72;
            } else {
                int col = i % cols;
                int row = i / cols;
                dx = -row * spacing;
                dz = (col - (cols - 1) / 2.0) * spacing;
            }
            BlockPos slot = center.add((int) Math.round(dx), 0, (int) Math.round(dz));
            units.get(i).issueMoveOrder(slot, attackMove);
        }
    }
}
