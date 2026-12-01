package com.wizardg.sam.entity;

import com.wizardg.sam.block.ModBlocks;
import com.wizardg.sam.compat.Claims;
import com.wizardg.sam.config.ServerConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

// A meteorite placed straight into the world like a structure: a crater lined with scorched stone and a little Meteorite Ore
public final class MeteorCrater {
    // A bowl RADIUS wide, and DEPTH deep below the ground, lined with blackstone
    private static final int RADIUS = 7, DEPTH = 5;
    private static final float MAGMA_CHANCE = 0.1f;

    // Blocks cleared inside this (of the bowl's 1) skip neighbor updates. That's about 70% of what's cleared
    // The outer layer, and the blackstone shell keep full updates, so sand, gravel, and water at the edge still react
    private static final double QUIET = 0.8;

    // Meteorite Ore is meant to be the mod's end game. Each meteorite holds MIN_ORE to MAX_ORE blocks (evenly spread, 7.5 on average)
    private static final int MIN_ORE = 3, MAX_ORE = 12;

    private MeteorCrater() {}

    // Whether every chunk the crater can reach (it spills a few blocks past its own chunk) is loaded
    public static boolean loaded(ServerLevel level, BlockPos target) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!level.hasChunk((target.getX() >> 4) + dx, (target.getZ() >> 4) + dz)) return false;
            }
        }

        return true;
    }

    // The real ground at `target`'s x and z (its y is ignored): down through air, water, trees, and plants
    private static BlockPos impact(ServerLevel level, BlockPos target) {
        BlockPos.MutableBlockPos top = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, target).below().mutable();
        while (top.getY() > level.getMinY() && !isGround(level.getBlockState(top))) top.move(0, -1, 0);

        return top.above().immutable();
    }

    // Whether the meteorite may land here: no claimed chunk under it, (FTB Chunks) and nothing player-made (or from a village) anywhere it could change
    // Otherwise MeteorSchedule moves it. Chunks must be loaded
    public static boolean safe(ServerLevel level, BlockPos target) {
        BlockPos impact = impact(level, target);
        int reach = RADIUS + 2, high = DEPTH + 3;

        for (int cx = (impact.getX() - reach) >> 4; cx <= (impact.getX() + reach) >> 4; cx++) {
            for (int cz = (impact.getZ() - reach) >> 4; cz <= (impact.getZ() + reach) >> 4; cz++) {
                if (Claims.claimed(level, new ChunkPos(cx, cz))) return false;
            }
        }

        // The crater's whole box: from below its core to the top of the cleared bowl (also covers the ore-only mode)
        for (BlockPos p : BlockPos.betweenClosed(impact.offset(-reach, -high - 2, -reach), impact.offset(reach, 3 + high, reach))) {
            if (built(level, p)) return false;
        }

        return true;
    }

    // A block from a build: anything in sam:meteor_avoid, or anything with a block entity except bee nests, which grow in trees the crater clears anyway
    private static boolean built(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(ModBlocks.METEOR_AVOID) || state.hasBlockEntity() && !state.is(BlockTags.BEEHIVES);
    }

    // Builds the crater on the ground at `target`'s x and z (its y is ignored). Chunks must be loaded
    public static void place(ServerLevel level, BlockPos target) {
        BlockPos impact = impact(level, target);
        if (ServerConfig.METEOR_CRATERS.get()) {
            clearPlants(level, impact);
            crater(level, impact);
        }
        else placeOre(level, impact);
    }

    // Things that grow on the ground, which the crater shouldn't be built in or turn to blackstone (bee nests and cocoa
    // hang in trees)
    private static boolean isPlant(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES) || state.is(BlockTags.BEEHIVES)
                || state.is(BlockTags.REPLACEABLE_BY_TREES) || state.getBlock() instanceof HugeMushroomBlock
                || state.getBlock() instanceof CocoaBlock;
    }

    private static boolean isGround(BlockState state) {
        return state.blocksMotion() && !isPlant(state);
    }

    // Blasts away every tree and plant over the crater's footprint, up to the sky, so none are left floating or
    // half buried in the rim. Leaves of trees cut at the edge decay on their own
    private static void clearPlants(ServerLevel level, BlockPos impact) {
        int r = RADIUS + 2;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (dx * dx + dz * dz > r * r) continue;
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, impact.getX() + dx, impact.getZ() + dz);
                for (int y = impact.getY() - 2; y < top; y++) {
                    BlockPos p = new BlockPos(impact.getX() + dx, y, impact.getZ() + dz);
                    if (isPlant(level.getBlockState(p))) level.removeBlock(p, false);
                }
            }
        }
    }

    // A bowl centered a little above the ground: everything inside it is cleared (which also opens the sky over it);
    // below the center, a shell around it becomes blackstone and some magma. A 3x3x2 blackstone core at the bottom
    // holds the ore, scattered through it. Unbreakable blocks are left alone
    private static void crater(ServerLevel level, BlockPos impact) {
        RandomSource rand = level.getRandom();
        int high = DEPTH + 3;
        BlockPos center = impact.above(3);
        BlockState air = Blocks.AIR.defaultBlockState(), ore = ModBlocks.BLACKSTONE_METEORITE_ORE.get().defaultBlockState();
        BlockState blackstone = Blocks.BLACKSTONE.defaultBlockState();
        for (int dx = -RADIUS - 2; dx <= RADIUS + 2; dx++) {
            for (int dz = -RADIUS - 2; dz <= RADIUS + 2; dz++) {
                for (int dy = -high - 2; dy <= high; dy++) {
                    double e = (dx * dx + dz * dz) / (double) (RADIUS * RADIUS) + (dy * dy) / (double) (high * high);
                    if (e > 1.45) continue;
                    BlockPos p = center.offset(dx, dy, dz);
                    BlockState s = level.getBlockState(p);
                    if (s.isAir() || s.getDestroySpeed(level, p) < 0) continue;
                    if (e <= QUIET) {
                        // Deep inside the bowl nothing around it survives to react, so only the client hears of it
                        level.setBlock(p, air, Block.UPDATE_CLIENTS);
                    } else if (e <= 1) {
                        level.setBlock(p, air, Block.UPDATE_ALL);
                    } else if (dy <= 0 && !s.canBeReplaced()) {
                        level.setBlock(p, rand.nextFloat() < MAGMA_CHANCE ? Blocks.MAGMA_BLOCK.defaultBlockState() : blackstone, Block.UPDATE_ALL);
                    }
                }
            }
        }
        BlockPos bottom = center.below(high);
        List<BlockPos> core = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = -1; dy <= 0; dy++) {
                    BlockPos p = bottom.offset(dx, dy, dz);
                    if (level.getBlockState(p).getDestroySpeed(level, p) >= 0) core.add(p);
                }
            }
        }
        Util.shuffle(core, rand);
        int ores = oreCount(rand);
        for (int i = 0; i < core.size(); i++) level.setBlock(core.get(i), i < ores ? ore : blackstone, Block.UPDATE_ALL);
    }

    private static int oreCount(RandomSource rand) {
        return Mth.randomBetweenInclusive(rand, MIN_ORE, MAX_ORE);
    }

    // With craters turned off: no terrain is broken; the same number of ore replace the top solid block of random
    // columns near the spot (the center always first)
    private static void placeOre(ServerLevel level, BlockPos center) {
        RandomSource rand = level.getRandom();
        BlockState ore = ModBlocks.METEORITE_ORE.get().defaultBlockState();
        List<BlockPos> tops = new ArrayList<>();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > 3) continue;
                for (int dy = 2; dy >= -6; dy--) {
                    BlockPos p = center.offset(dx, dy, dz);
                    BlockState s = level.getBlockState(p);
                    if (s.isAir() || s.canBeReplaced() || isPlant(s)) continue;
                    if (s.getDestroySpeed(level, p) >= 0) tops.add(p);
                    break;
                }
            }
        }
        Util.shuffle(tops, rand);
        tops.sort((a, b) -> Boolean.compare(!a.atY(0).equals(center.atY(0)), !b.atY(0).equals(center.atY(0))));
        int ores = Math.min(oreCount(rand), tops.size());
        for (int i = 0; i < ores; i++) level.setBlockAndUpdate(tops.get(i), ore);
    }
}
