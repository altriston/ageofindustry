package com.ageofindustry.steam;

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

/** Pipe that connects to every neighbouring steam block (boiler, engine, other pipes). */
public class SteamPipeBlock extends Block implements SteamNode {
    public static final MapCodec<SteamPipeBlock> CODEC = simpleCodec(SteamPipeBlock::new);

    /** Same order as Direction.get3DDataValue(): DOWN, UP, NORTH, SOUTH, WEST, EAST. */
    private static final BooleanProperty[] PROPS = {
            BlockStateProperties.DOWN, BlockStateProperties.UP, BlockStateProperties.NORTH,
            BlockStateProperties.SOUTH, BlockStateProperties.WEST, BlockStateProperties.EAST};

    private static final VoxelShape CENTER = Block.box(5, 5, 5, 11, 11, 11);
    private static final VoxelShape[] ARMS = {
            Block.box(5, 0, 5, 11, 5, 11), Block.box(5, 11, 5, 11, 16, 11),
            Block.box(5, 5, 0, 11, 11, 5), Block.box(5, 5, 11, 11, 11, 16),
            Block.box(0, 5, 5, 5, 11, 11), Block.box(11, 5, 5, 16, 11, 11)};

    public SteamPipeBlock(Properties properties) {
        super(properties);
        BlockState def = stateDefinition.any();
        for (BooleanProperty p : PROPS) def = def.setValue(p, false);
        registerDefaultState(def);
    }

    @Override
    protected MapCodec<? extends Block> codec() { return CODEC; }

    @Override
    public Kind steamKind() { return Kind.PIPE; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PROPS);
    }

    private static boolean connectsTo(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof SteamNode;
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
        return state.setValue(PROPS[dir.get3DDataValue()], neighborState.getBlock() instanceof SteamNode);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        VoxelShape shape = CENTER;
        for (int i = 0; i < 6; i++) {
            if (state.getValue(PROPS[i])) shape = Shapes.or(shape, ARMS[i]);
        }
        return shape;
    }
}
