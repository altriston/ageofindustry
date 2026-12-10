package com.ageofindustry.mechanical;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;

/** Solid junction block that joins shafts from every side. */
public class GearboxBlock extends Block implements MechanicalNode {
    public static final MapCodec<GearboxBlock> CODEC = simpleCodec(GearboxBlock::new);

    public GearboxBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() { return CODEC; }

    @Override
    public Kind kind() { return Kind.CONDUCTOR; }
}
