package com.wizardg.sam.block.entity;

import com.wizardg.sam.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

// Runs a sundial's day skip as a fast-forward, so the sun and moon visibly race round instead of the day vanishing
public class SundialBlockEntity extends BlockEntity {
    // Clock ticks added per game tick: a 24000-tick day passes in 8 seconds
    private static final int STEP = 150;
    private int skipLeft;

    public SundialBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.SUNDIAL_BE.get(), pos, state);
    }

    public void skip(int ticks) {
        skipLeft += ticks;
        setChanged();
    }

    public void serverTick(ServerLevel level) {
        if (skipLeft <= 0) return;

        level.dimensionType().defaultClock().ifPresentOrElse(clock -> advance(level, clock), () -> skipLeft = 0);
        setChanged();
    }

    private void advance(ServerLevel level, Holder<WorldClock> clock) {
        int step = Math.min(skipLeft, STEP);
        level.getServer().clockManager().addTicks(clock, step);
        skipLeft -= step;
    }

    // Broken mid-skip: the rest of the day still passes
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (skipLeft > 0 && level instanceof ServerLevel server) {
            server.dimensionType().defaultClock().ifPresent(clock -> server.getServer().clockManager().addTicks(clock, skipLeft));
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("SkipLeft", skipLeft);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        skipLeft = input.getIntOr("SkipLeft", 0);
    }
}
