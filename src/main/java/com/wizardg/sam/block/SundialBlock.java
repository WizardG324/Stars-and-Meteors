package com.wizardg.sam.block;

import com.wizardg.sam.config.ServerConfig;
import com.wizardg.sam.SAM;
import com.wizardg.sam.block.entity.SundialBlockEntity;
import com.wizardg.sam.client.SAMClient;
import com.wizardg.sam.network.SundialTurnPayload;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jspecify.annotations.Nullable;

// Opens a dial screen where the player sets a time up to a day ahead
// Turning fast-forwards to it, that player then waits a configurable cooldown
public class SundialBlock extends Block implements EntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final int DAY = 24000;

    // Pedestal, dial plate and the stepped gold fin, built facing north and turned for each FACING
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Shapes.or(
            Block.box(2, 0, 2, 14, 2, 14),
            Block.box(5, 2, 5, 11, 9, 11),
            Block.box(1, 9, 1, 15, 11, 15),
            Block.box(7.5, 11, 4, 8.5, 12, 12),
            Block.box(7.5, 12, 4, 8.5, 13, 10),
            Block.box(7.5, 13, 4, 8.5, 14, 8),
            Block.box(7.5, 14, 4, 8.5, 15, 6)));

    public SundialBlock(Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    // The gnomon's tall end points away from whoever placed it
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    // Ticks until this player may turn a sundial again (0 = ready). Runs on game time, which the skip doesn't move
    public static long cooldownLeft(Player player, Level level) {
        return player.hasInfiniteMaterials() ? 0 : Math.max(0, player.getData(SAM.SUNDIAL_READY_AT) - level.getGameTime());
    }

    public static boolean ready(Player player, Level level) {
        return cooldownLeft(player, level) == 0;
    }

    // Day clock tick -> "3:40 PM"
    public static String clock(int t) {
        int hour = (t / 1000 + 6) % 24;
        int minute = Math.round(t % 1000 * 60 / 1000f) % 60;
        return String.format("%d:%02d %s", hour % 12 == 0 ? 12 : hour % 12, minute, hour < 12 ? "AM" : "PM");
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SundialBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;

        return (l, pos, s, be) -> {
            if (be instanceof SundialBlockEntity sundial) sundial.serverTick((ServerLevel) l);
        };
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    // Opens the dial screen. The turn itself arrives from its button as a SundialTurnPayload
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) SAMClient.openSundial(pos);
        return InteractionResult.SUCCESS;
    }

    // Server side of the screen's button: everything is checked again here, the client is only asking
    public static void turn(SundialTurnPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;

        ServerLevel server = player.level();
        BlockPos pos = payload.pos();

        if (!(server.getBlockState(pos).getBlock() instanceof SundialBlock) || !player.isWithinBlockInteractionRange(pos, 1.0)) return;
        if (server.dimensionType().defaultClock().isEmpty() || !ready(player, server)) return;
        if (!(server.getBlockEntity(pos) instanceof SundialBlockEntity sundial)) return;

        // Forward to the target. The current time means a whole day. The cooldown is the time skipped times sundialCooldownMultiplier
        int target = Math.floorMod(payload.target(), DAY);
        int skip = Math.floorMod(target - (int) Math.floorMod(server.getDefaultClockTime(), DAY), DAY);
        if (skip == 0) skip = DAY;
        sundial.skip(skip);
        int base = ServerConfig.SUNDIAL_DYNAMIC_COOLDOWN.get() ? skip : DAY;
        player.setData(SAM.SUNDIAL_READY_AT, server.getGameTime() + Math.round(base * ServerConfig.SUNDIAL_COOLDOWN_MULTIPLIER.get()));
        Component message = skip == DAY
                ? Component.translatable("block.sam.sundial.used", player.getDisplayName())
                : Component.translatable("block.sam.sundial.turned", player.getDisplayName(), clock(target));
        server.getServer().getPlayerList().broadcastSystemMessage(message, false);
        server.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0f, 0.7f);
        server.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 30, 0.4, 0.3, 0.4, 0.05);
    }
}
