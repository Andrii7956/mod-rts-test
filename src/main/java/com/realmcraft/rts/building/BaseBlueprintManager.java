package com.realmcraft.rts.building;

import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;

public class BaseBlueprintManager {
    public record Blueprint(
        String id, int radiusBlocks, int maxHp,
        int wood, int stone, int iron, int gold, int popProvided
    ) {}

    private final Map<String, Blueprint> blueprints = new HashMap<>();

    public BaseBlueprintManager() {
        register("citadel", 5, 1400, 240, 220, 100, 80, 12);
        register("house", 2, 340, 65, 25, 0, 0, 8);
        register("barracks", 3, 620, 110, 70, 25, 0, 6);
        register("archery", 3, 480, 125, 50, 15, 10, 4);
        register("workshop", 3, 560, 100, 95, 55, 45, 4);
        register("watchtower", 2, 460, 70, 85, 15, 0, 0);
    }

    private void register(String id, int radius, int hp, int w, int s, int i, int g, int pop) {
        blueprints.put(id, new Blueprint(id, Math.max(2, radius), hp, w, s, i, g, pop));
    }

    public boolean placeStructure(ServerWorld world, String id, BlockPos origin) {
        Blueprint bp = blueprints.get(id);
        if (bp == null) return false;

        int r = bp.radiusBlocks;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                BlockPos floor = origin.add(dx, -1, dz);
                world.setBlockState(floor, (dx + dz) % 2 == 0 ? Blocks.COBBLESTONE.getDefaultState() : Blocks.STONE_BRICKS.getDefaultState());
                if (Math.abs(dx) == r || Math.abs(dz) == r) {
                    world.setBlockState(origin.add(dx, 0, dz), Blocks.SPRUCE_PLANKS.getDefaultState());
                    world.setBlockState(origin.add(dx, 1, dz), Blocks.OAK_FENCE.getDefaultState());
                }
            }
        }
        if ("watchtower".equals(id)) {
            for (int y = 0; y <= 5; y++) {
                world.setBlockState(origin.up(y), Blocks.COBBLESTONE_WALL.getDefaultState());
            }
            world.setBlockState(origin.up(6), Blocks.LANTERN.getDefaultState());
        }
        return true;
    }

    public Blueprint get(String id) {
        return blueprints.get(id);
    }
}
