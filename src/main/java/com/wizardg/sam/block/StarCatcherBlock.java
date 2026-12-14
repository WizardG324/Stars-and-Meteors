package com.wizardg.sam.block;

import com.wizardg.sam.block.entity.StarCatcherBlockEntity;
import com.wizardg.sam.menu.StarCatcherMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

// Pulls in the falling stars spawned for whoever placed it while they're within StarCatcherBlockEntity.RANGE blocks, catching them in the net on top
public class StarCatcherBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 0, 2, 14, 3, 14),
            Block.box(4, 3, 4, 12, 8, 12),
            Block.box(1, 8, 1, 15, 11, 15),
            Block.box(1, 11, 1, 3, 16, 3), Block.box(13, 11, 1, 15, 16, 3),
            Block.box(1, 11, 13, 3, 16, 15), Block.box(13, 11, 13, 15, 16, 15),
            Block.box(3, 13, 3, 13, 16, 13));

    public StarCatcherBlock(Properties props) {
        super(props);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        if (by instanceof Player player && level.getBlockEntity(pos) instanceof StarCatcherBlockEntity catcher) catcher.setOwner(player.getUUID());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof StarCatcherBlockEntity catcher) {
            player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new StarCatcherMenu(id, inv, ContainerLevelAccess.create(level, pos), catcher.inventory()), getName()));
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StarCatcherBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
