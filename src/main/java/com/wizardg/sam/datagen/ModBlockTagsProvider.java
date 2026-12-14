package com.wizardg.sam.datagen;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

import static com.wizardg.sam.SAM.*;
import static com.wizardg.sam.block.ModBlocks.*;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput out, CompletableFuture<HolderLookup.Provider> lookup) {
        super(out, lookup, MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(METEORITE_ORE.get(), BLACKSTONE_METEORITE_ORE.get(), MANA_STONE.get(), SMOOTH_MANA_STONE.get(),
                MANA_STONE_BRICKS.get(), MANA_STONE_PILLAR.get(), STARLIGHT_ALTAR.get(),
                SUNDIAL.get(), STAR_CATCHER.get(), MOONLIT_FURNACE.get());

        tag(BlockTags.MINEABLE_WITH_SHOVEL).add(MANA_DIRT.get(), MANA_FARMLAND.get());
        tag(BlockTags.SUPPORTS_CROPS).add(MANA_FARMLAND.get());
        tag(BlockTags.GROWS_CROPS).add(MANA_FARMLAND.get());
        tag(BlockTags.SUPPORTS_VEGETATION).add(MANA_DIRT.get(), MANA_FARMLAND.get());

        tag(BlockTags.NEEDS_IRON_TOOL).add(METEORITE_ORE.get(), BLACKSTONE_METEORITE_ORE.get());

        // Building blocks that don't generate on the surface outside villages. Block entities count too (MeteorCrater.built)
        tag(METEOR_AVOID).addTags(BlockTags.PLANKS, BlockTags.WOOL, BlockTags.WOOL_CARPETS, BlockTags.DOORS, BlockTags.SLABS,
                BlockTags.STAIRS, BlockTags.FENCES, BlockTags.BEDS, Tags.Blocks.GLASS_BLOCKS, Tags.Blocks.GLASS_PANES);
    }
}
