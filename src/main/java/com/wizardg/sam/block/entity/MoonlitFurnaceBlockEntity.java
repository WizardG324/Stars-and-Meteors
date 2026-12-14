package com.wizardg.sam.block.entity;

import com.wizardg.sam.SkyEvents;
import com.wizardg.sam.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// A furnace that smelts in 8 s by day and at blast furnace speed (5 s) at night
public class MoonlitFurnaceBlockEntity extends AbstractFurnaceBlockEntity {
    public static final int DAY_TICKS = 160, NIGHT_TICKS = 100;

    public MoonlitFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.MOONLIT_FURNACE_BE.get(), pos, state, RecipeType.SMELTING);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MoonlitFurnaceBlockEntity furnace) {
        // Vanilla resets the total to the recipe's time after each item, so it's set again before every tick
        int total = SkyEvents.isStarTime(level) ? NIGHT_TICKS : DAY_TICKS;
        furnace.dataAccess.set(DATA_COOKING_TOTAL_TIME, total);

        // Vanilla only finishes when progress == total, so progress made by day mustn't overshoot the night total
        if (furnace.dataAccess.get(DATA_COOKING_PROGRESS) >= total) furnace.dataAccess.set(DATA_COOKING_PROGRESS, total - 1);
        serverTick((ServerLevel) level, pos, state, furnace);
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new FurnaceMenu(containerId, inventory, this, dataAccess);
    }
}
