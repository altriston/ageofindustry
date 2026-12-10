package com.ageofindustry.steam;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Finds the boilers connected to a block through steam pipes. */
public final class SteamNetwork {
    private static final int MAX_PIPES = 128;

    public static List<BlockPos> findBoilers(Level level, BlockPos start) {
        List<BlockPos> boilers = new ArrayList<>();
        Set<BlockPos> pipes = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        expand(level, start, boilers, pipes, queue);
        int visited = 0;
        while (!queue.isEmpty() && visited++ < MAX_PIPES) {
            expand(level, queue.poll(), boilers, pipes, queue);
        }
        return boilers;
    }

    private static void expand(Level level, BlockPos pos, List<BlockPos> boilers, Set<BlockPos> pipes, ArrayDeque<BlockPos> queue) {
        for (Direction d : Direction.values()) {
            BlockPos n = pos.relative(d);
            if (!level.isLoaded(n)) continue;
            BlockState st = level.getBlockState(n);
            if (!(st.getBlock() instanceof SteamNode node)) continue;
            switch (node.steamKind()) {
                case PIPE -> { if (pipes.add(n)) queue.add(n); }
                case BOILER -> { if (!boilers.contains(n)) boilers.add(n); }
                case ENGINE -> { }
            }
        }
    }

    private SteamNetwork() {}
}
