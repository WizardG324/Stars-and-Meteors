package com.wizardg.sam.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

// A glass lens standing upright like a pane, facing whoever placed it
// Once it sits on a pillar at one of a Starlight Altar's corners, the altar sets AIM to that corner, and the model changes to face the altar
public class DenseReflectingLensBlock extends Block {
    public static final EnumProperty<Aim> AIM = EnumProperty.create("aim", Aim.class);
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    private static final VoxelShape PANE_Z = Block.box(2, 2, 7, 14, 14, 9);
    private static final VoxelShape PANE_X = Block.box(7, 2, 2, 9, 14, 14);

    // A turned lens's pane is slanted, and its hitbox is just a box around it
    private static final VoxelShape AIMED = Block.box(2, 2, 2, 14, 14, 14);

    public DenseReflectingLensBlock(Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(AIM, Aim.NONE).setValue(AXIS, Direction.Axis.Z));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AIM, AXIS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getAxis());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(AIM) != Aim.NONE) return AIMED;
        return state.getValue(AXIS) == Direction.Axis.Z ? PANE_Z : PANE_X;
    }

    // Which corner of the altar the lens sits at
    public enum Aim implements StringRepresentable {
        NONE("none"), SOUTH_EAST("south_east"), NORTH_EAST("north_east"), SOUTH_WEST("south_west"), NORTH_WEST("north_west");

        private final String name;

        Aim(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
