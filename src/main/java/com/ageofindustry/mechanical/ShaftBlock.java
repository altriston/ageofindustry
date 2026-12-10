package com.ageofindustry.mechanical;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Thin shaft that connects to every neighbouring mechanical block. */
public class ShaftBlock extends Block implements MechanicalNode {
    public static final MapCodec<ShaftBlock> CODEC = simpleCodec(ShaftBlock::new);

    /** Same order as Direction.get3DDataValue(): DOWN, UP, NORTH, SOUTH, WEST, EAST. */
    private static final BooleanProperty[] PROPS = {
            BlockStateProperties.DOWN, BlockStateProperties.UP, BlockStateProperties.NORTH,
            BlockStateProperties.SOUTH, BlockStateProperties.WEST, BlockStateProperties.EAST};

    private static final VoxelShape CENTER = Block.box(6, 6, 6, 10, 10, 10);
    private static final VoxelShape[] ARMS = {
            Block.box(6, 0, 6, 10, 6, 10), Block.box(6, 10, 6, 10, 16, 10),
            Block.box(6, 6, 0, 10, 10, 6), Block.box(6, 6, 10, 10, 10, 16),
            Block.box(0, 6, 6, 6, 10, 10), Block.box(10, 6, 6, 16, 10, 10)};

    public ShaftBlock(Properties properties) {
        super(properties);
        BlockState def = stateDefinition.any();
        for (BooleanProperty p : PROPS) def = def.setValue(p, false);
        registerDefaultState(def);
    }

    @Override
    protected MapCodec<? extends Block> codec() { return CODEC; }

    @Override
    public Kind kind() { return Kind.CONDUCTOR; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PROPS);
    }

    private static boolean connectsTo(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof MechanicalNode;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState state = defaultBlockState();
        for (Direction d : Direction.values()) {
            state = state.setValue(PROPS[d.get3DDataValue()], connectsTo(ctx.getLevel(), ctx.getClickedPos().relative(d)));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.setValue(PROPS[dir.get3DDataValue()], neighborState.getBlock() instanceof MechanicalNode);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        VoxelShape shape = CENTER;
        for (int i = 0; i < 6; i++) {
            if (state.getValue(PROPS[i])) shape = Shapes.or(shape, ARMS[i]);
        }
        return shape;
    }

    public static BooleanProperty property(Direction d) { return PROPS[d.get3DDataValue()]; }
}
