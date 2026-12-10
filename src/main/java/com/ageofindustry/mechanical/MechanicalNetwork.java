package com.ageofindustry.mechanical;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * Simple on-demand network scan. Power flows through conductors (shafts, gearboxes).
 * A consumer scanning the network collects: sources touching it or touching any connected conductor,
 * and consumers touching connected conductors. Consumers never conduct power.
 */
public final class MechanicalNetwork {
    public record Result(int supply, int demand) {}

    private static final int MAX_CONDUCTORS = 256;

    public static Result scan(Level level, BlockPos start, int ownDemand) {
        return scan(level, start, ownDemand, false);
    }

    /** @param countAdjacentConsumers true for sources (engines): consumers touching the start block count too. */
    public static Result scan(Level level, BlockPos start, int ownDemand, boolean countAdjacentConsumers) {
        int supply = 0;
        int demand = ownDemand;
        Set<BlockPos> conductors = new HashSet<>();
        Set<BlockPos> sources = new HashSet<>();
        Set<BlockPos> consumers = new HashSet<>();
        consumers.add(start);
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();

        // first hop: consumers directly touching the start block are ignored
        for (Direction d : Direction.values()) {
            BlockPos n = start.relative(d);
            if (!level.isLoaded(n)) continue;
            BlockState st = level.getBlockState(n);
            if (!(st.getBlock() instanceof MechanicalNode node)) continue;
            switch (node.kind()) {
                case CONDUCTOR -> { if (conductors.add(n)) queue.add(n); }
                case SOURCE -> { if (sources.add(n)) supply += node.production(level, n, st); }
                case CONSUMER -> { if (countAdjacentConsumers && consumers.add(n)) demand += node.demand(level, n, st); }
            }
        }

        int visited = 0;
        while (!queue.isEmpty() && visited++ < MAX_CONDUCTORS) {
            BlockPos cur = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos n = cur.relative(d);
                if (!level.isLoaded(n)) continue;
                BlockState st = level.getBlockState(n);
                if (!(st.getBlock() instanceof MechanicalNode node)) continue;
                switch (node.kind()) {
                    case CONDUCTOR -> { if (conductors.add(n)) queue.add(n); }
                    case SOURCE -> { if (sources.add(n)) supply += node.production(level, n, st); }
                    case CONSUMER -> { if (consumers.add(n)) demand += node.demand(level, n, st); }
                }
            }
        }
        return new Result(supply, demand);
    }

    private MechanicalNetwork() {}
}
