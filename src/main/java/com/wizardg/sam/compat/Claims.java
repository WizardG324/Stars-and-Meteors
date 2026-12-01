package com.wizardg.sam.compat;

import com.wizardg.sam.compat.ftbchunks.FtbChunksClaims;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.fml.ModList;

// Claims from a claim mod (FTB Chunks). With none installed nothing is claimed.
// Meteorites move off claims, and a Shooting Star in one, can only be collected by the owning team
public final class Claims {
    private static final boolean FTB_CHUNKS = ModList.get().isLoaded("ftbchunks");

    private Claims() {}

    public static boolean claimed(ServerLevel level, ChunkPos chunk) {
        return FTB_CHUNKS && FtbChunksClaims.claimed(level, chunk);
    }

    public static boolean claimed(ServerLevel level, BlockPos pos) {
        return claimed(level, ChunkPos.containing(pos));
    }

    // Whether the player may take what lies at pos: anywhere unclaimed, or in a claim of their own team's
    public static boolean mayTake(ServerLevel level, BlockPos pos, Player player) {
        return !FTB_CHUNKS || FtbChunksClaims.isMember(level, ChunkPos.containing(pos), player.getUUID());
    }
}
