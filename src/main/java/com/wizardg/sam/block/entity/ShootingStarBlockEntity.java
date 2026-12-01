package com.wizardg.sam.block.entity;

import com.wizardg.sam.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ShootingStarBlockEntity extends BlockEntity {
    public ShootingStarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.SHOOTING_STAR_BE.get(), pos, state);
    }
}
