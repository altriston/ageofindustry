package com.ageofindustry.mechanical;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/** Produces power from water touching it: flowing water 3 each, still water 1 each, max 12. */
public class WaterWheelBlock extends FacingSourceBlock {
    public static final MapCodec<WaterWheelBlock> CODEC = simpleCodec(WaterWheelBlock::new);
    public static final int MAX_POWER = 12;

    public WaterWheelBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<WaterWheelBlock> codec() { return CODEC; }

    @Override
    public int production(Level level, BlockPos pos, BlockState state) {
        int power = 0;
        for (Direction d : Direction.values()) {
            FluidState fluid = level.getFluidState(pos.relative(d));
            if (fluid.is(FluidTags.WATER)) power += fluid.isSource() ? 1 : 3;
        }
        return Math.min(power, MAX_POWER);
    }
}
