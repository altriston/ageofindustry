package com.ageofindustry.mechanical;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Implemented by blocks that take part in a mechanical power network. */
public interface MechanicalNode {
    enum Kind {
        /** Shafts, gearboxes: pass power between neighbours. */
        CONDUCTOR,
        /** Windmill, water wheel, steam engine: produce power. */
        SOURCE,
        /** Machines: consume power. */
        CONSUMER
    }

    Kind kind();

    default int production(Level level, BlockPos pos, BlockState state) { return 0; }

    default int demand(Level level, BlockPos pos, BlockState state) { return 0; }
}
