package com.wizardg.sam.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import org.jspecify.annotations.Nullable;

// Tills into Mana Infused Farmland
public class ManaDirtBlock extends Block {
    public static final MapCodec<ManaDirtBlock> CODEC = simpleCodec(ManaDirtBlock::new);

    public ManaDirtBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<ManaDirtBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility ability, boolean simulate) {
        if (ability == ItemAbilities.HOE_TILL && context.getItemInHand().canPerformAction(ability) && HoeItem.onlyIfAirAbove(context)) {
            return ModBlocks.MANA_FARMLAND.get().defaultBlockState();
        }
        return super.getToolModifiedState(state, context, ability, simulate);
    }
}
