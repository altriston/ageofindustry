package com.ageofindustry.mechanical;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Needs open sky above. Power 2 at sea level (y=64), +1 per 16 blocks of height, between 1 and 6. */
public class WindmillBlock extends FacingSourceBlock {
    public static final MapCodec<WindmillBlock> CODEC = simpleCodec(WindmillBlock::new);

    public WindmillBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<WindmillBlock> codec() { return CODEC; }

    @Override
    public int production(Level level, BlockPos pos, BlockState state) {
        if (!level.canSeeSky(pos.above())) return 0;
        return Mth.clamp(2 + Math.floorDiv(pos.getY() - 64, 16), 1, 6);
    }
}
