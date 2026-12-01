package com.wizardg.sam.block;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

// A 12px-wide post running along its AXIS.
// TOP and BOTTOM say whether the next post along the axis continues the column, so the model only draws the capital and base at the column's ends
public class ManaStonePillarBlock extends RotatedPillarBlock {
    public static final BooleanProperty TOP = BooleanProperty.create("top");
    public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");
    private static final Map<Direction.Axis, VoxelShape> SHAPES = Map.of(
            Direction.Axis.Y, Block.box(2, 0, 2, 14, 16, 14),
            Direction.Axis.X, Block.box(0, 2, 2, 16, 14, 14),
            Direction.Axis.Z, Block.box(2, 2, 0, 14, 14, 16));

    public ManaStonePillarBlock(Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(TOP, false).setValue(BOTTOM, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(TOP, BOTTOM);
    }

    // Where the model's top ends up after the blockstate's rotation
    private static Direction top(Direction.Axis axis) {
        return switch (axis) {
            case X -> Direction.EAST;
            case Y -> Direction.UP;
            case Z -> Direction.NORTH;
        };
    }

    private BlockState connect(BlockState state, BlockGetter level, BlockPos pos) {
        Direction up = top(state.getValue(AXIS));

        return state.setValue(TOP, continues(state, level.getBlockState(pos.relative(up))))
                .setValue(BOTTOM, continues(state, level.getBlockState(pos.relative(up.getOpposite()))));
    }

    private boolean continues(BlockState state, BlockState neighbor) {
        return neighbor.is(this) && neighbor.getValue(AXIS) == state.getValue(AXIS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return connect(super.getStateForPlacement(context), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        if (direction.getAxis() != state.getValue(AXIS)) return state;
        return state.setValue(direction == top(state.getValue(AXIS)) ? TOP : BOTTOM, continues(state, neighbor));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(AXIS));
    }
}
