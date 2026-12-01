package com.wizardg.sam.network;

import com.wizardg.sam.SAM;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

// Sent by the sundial screen's button. Turn the sundial at `pos`, until the day clock reads `target` (0-23999, 0 = 6 AM)
public record SundialTurnPayload(BlockPos pos, int target) implements CustomPacketPayload {
    public static final Type<SundialTurnPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SAM.MODID, "sundial_turn"));
    public static final StreamCodec<ByteBuf, SundialTurnPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SundialTurnPayload::pos,
            ByteBufCodecs.VAR_INT, SundialTurnPayload::target,
            SundialTurnPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
