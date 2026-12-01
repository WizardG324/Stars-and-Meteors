package com.wizardg.sam.compat.ftbchunks;

import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

// Only touched when FTB Chunks is loaded (compat/Claims), so its classes are never needed otherwise
public final class FtbChunksClaims {
    private FtbChunksClaims() {}

    public static boolean claimed(ServerLevel level, ChunkPos chunk) {
        FTBChunksAPI.API api = FTBChunksAPI.api();
        return api.isManagerLoaded() && api.getOwningTeam(level, chunk).isPresent();
    }

    // True outside claims, or for a member of the team that owns the chunk (allies don't count)
    public static boolean isMember(ServerLevel level, ChunkPos chunk, UUID player) {
        FTBChunksAPI.API api = FTBChunksAPI.api();
        return !api.isManagerLoaded() || api.getOwningTeam(level, chunk).map(team -> team.getMembers().contains(player)).orElse(true);
    }
}
