package com.wizardg.sam.block;

import com.wizardg.sam.block.entity.MoonlitFurnaceBlockEntity;
import com.wizardg.sam.block.entity.ShootingStarBlockEntity;
import com.wizardg.sam.block.entity.StarCatcherBlockEntity;
import com.wizardg.sam.block.entity.StarlightAltarBlockEntity;
import com.wizardg.sam.block.entity.SundialBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.wizardg.sam.SAM.MODID;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);

    private ModBlocks() {}

    public static final DeferredBlock<ShootingStarBlock> SHOOTING_STAR = BLOCKS.registerBlock("shooting_star", ShootingStarBlock::new,
            p -> p.mapColor(MapColor.GOLD).instabreak().noCollision().noOcclusion().sound(SoundType.AMETHYST)
                    .lightLevel(s -> 15).pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> METEORITE_ORE = BLOCKS.registerSimpleBlock("meteorite_ore", p -> p
            .mapColor(MapColor.COLOR_BLACK).strength(4.0f, 9.0f).sound(SoundType.ANCIENT_DEBRIS)
            .requiresCorrectToolForDrops().lightLevel(s -> 3));

    // Lines meteor craters, which are walled in blackstone
    public static final DeferredBlock<Block> BLACKSTONE_METEORITE_ORE = BLOCKS.registerSimpleBlock("blackstone_meteorite_ore", p -> p
            .mapColor(MapColor.COLOR_BLACK).strength(4.0f, 9.0f).sound(SoundType.ANCIENT_DEBRIS)
            .requiresCorrectToolForDrops().lightLevel(s -> 3));

    public static final DeferredBlock<Block> MANA_STONE = BLOCKS.registerSimpleBlock("mana_stone", p -> p
            .mapColor(MapColor.COLOR_BLUE).strength(2.0f, 6.0f).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel(s -> 4));

    // Smelted Mana Stone
    public static final DeferredBlock<ConnectedTextureBlock> SMOOTH_MANA_STONE = BLOCKS.registerBlock("smooth_mana_stone",
            ConnectedTextureBlock::new, p -> p.mapColor(MapColor.COLOR_BLUE).strength(2.0f, 6.0f).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel(s -> 4));

    public static final DeferredBlock<Block> MANA_STONE_BRICKS = BLOCKS.registerSimpleBlock("mana_stone_bricks", p -> p
            .mapColor(MapColor.COLOR_BLUE).strength(2.0f, 6.0f).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel(s -> 4));

    public static final DeferredBlock<ManaStonePillarBlock> MANA_STONE_PILLAR = BLOCKS.registerBlock("mana_stone_pillar",
            ManaStonePillarBlock::new, p -> p.mapColor(MapColor.COLOR_BLUE).strength(2.0f, 6.0f).sound(SoundType.STONE)
                    .requiresCorrectToolForDrops().lightLevel(s -> 4));

    public static final DeferredBlock<DenseReflectingLensBlock> DENSE_REFLECTING_LENS = BLOCKS.registerBlock("dense_reflecting_lens",
            DenseReflectingLensBlock::new, p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(1.5f).sound(SoundType.AMETHYST)
                    .noOcclusion().lightLevel(s -> 6));

    public static final DeferredBlock<StarlightAltarBlock> STARLIGHT_ALTAR = BLOCKS.registerBlock("starlight_altar",
            StarlightAltarBlock::new, p -> p.mapColor(MapColor.QUARTZ).strength(2.5f).sound(SoundType.STONE).noOcclusion()
                    .requiresCorrectToolForDrops().lightLevel(s -> 7));

    public static final DeferredBlock<SundialBlock> SUNDIAL = BLOCKS.registerBlock("sundial", SundialBlock::new,
            p -> p.mapColor(MapColor.STONE).strength(2.0f).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops());

    public static final DeferredBlock<StarCatcherBlock> STAR_CATCHER = BLOCKS.registerBlock("star_catcher", StarCatcherBlock::new,
            p -> p.mapColor(MapColor.COLOR_BLUE).strength(2.0f, 6.0f).sound(SoundType.STONE).noOcclusion()
                    .requiresCorrectToolForDrops().lightLevel(s -> 4));

    public static final DeferredBlock<ManaDirtBlock> MANA_DIRT = BLOCKS.registerBlock("mana_dirt", ManaDirtBlock::new,
            p -> p.mapColor(MapColor.COLOR_PURPLE).strength(0.5f).sound(SoundType.GRAVEL).lightLevel(s -> 2));

    public static final DeferredBlock<ManaFarmlandBlock> MANA_FARMLAND = BLOCKS.registerBlock("mana_farmland", ManaFarmlandBlock::new,
            p -> p.mapColor(MapColor.COLOR_PURPLE).strength(0.6f).sound(SoundType.GRAVEL).randomTicks().lightLevel(s -> 2));

    public static final DeferredBlock<MoonlitFurnaceBlock> MOONLIT_FURNACE = BLOCKS.registerBlock("moonlit_furnace", MoonlitFurnaceBlock::new,
            p -> p.mapColor(MapColor.COLOR_BLUE).strength(3.5f).sound(SoundType.STONE).requiresCorrectToolForDrops()
                    .lightLevel(s -> s.getValue(MoonlitFurnaceBlock.LIT) ? 13 : 0));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StarlightAltarBlockEntity>> STARLIGHT_ALTAR_BE =
            BLOCK_ENTITIES.register("starlight_altar", () -> new BlockEntityType<>(StarlightAltarBlockEntity::new, STARLIGHT_ALTAR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SundialBlockEntity>> SUNDIAL_BE =
            BLOCK_ENTITIES.register("sundial", () -> new BlockEntityType<>(SundialBlockEntity::new, SUNDIAL.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShootingStarBlockEntity>> SHOOTING_STAR_BE =
            BLOCK_ENTITIES.register("shooting_star", () -> new BlockEntityType<>(ShootingStarBlockEntity::new, SHOOTING_STAR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StarCatcherBlockEntity>> STAR_CATCHER_BE =
            BLOCK_ENTITIES.register("star_catcher", () -> new BlockEntityType<>(StarCatcherBlockEntity::new, STAR_CATCHER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MoonlitFurnaceBlockEntity>> MOONLIT_FURNACE_BE =
            BLOCK_ENTITIES.register("moonlit_furnace", () -> new BlockEntityType<>(MoonlitFurnaceBlockEntity::new, MOONLIT_FURNACE.get()));

    // Blocks a meteorite won't land on (it moves instead, entity/MeteorCrater.safe): signs of a build or a village
    public static final TagKey<Block> METEOR_AVOID = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(MODID, "meteor_avoid"));
}
