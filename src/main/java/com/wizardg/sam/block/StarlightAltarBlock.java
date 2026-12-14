package com.wizardg.sam.block;

import com.wizardg.sam.block.entity.StarlightAltarBlockEntity;
import com.wizardg.sam.menu.StarlightAltarMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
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
import org.jspecify.annotations.Nullable;

public class StarlightAltarBlock extends Block implements EntityBlock {
    // The side the sky dial's horizon faces: toward whoever placed it
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final int MAX_CHARGE = 1000;

    // Charge gained per second, indexed by MoonPhase.index(): full moon first, new moon in the middle
    public static final int[] CHARGE_RATE = {10, 7, 5, 3, 1, 3, 5, 7};
    private static final int CHARGE_START = 12500, CHARGE_END = 23000;
    // Draining 12 per second empties a full altar in ~83 s, before 7 AM (1000)
    private static final int DRAIN_END = 1000;
    public static final int DRAIN_RATE = 12;

    // Overcharge: Dense Reflecting Lenses on Mana Stone Pillars at the four diagonals, each add 20% to the charge rate.
    // Once charge is full they fill overcharge up to the sum of what each lens adds: FIRST_LENS_CAP, then x LENS_MULTIPLIER per lens,
    // scaled by the moon (CAP_FIFTHS) and by weather
    private static final int[][] LENS_SPOTS = {{3, 3}, {3, -3}, {-3, 3}, {-3, -3}};
    private static final DenseReflectingLensBlock.Aim[] LENS_AIMS = {DenseReflectingLensBlock.Aim.SOUTH_EAST,
            DenseReflectingLensBlock.Aim.NORTH_EAST, DenseReflectingLensBlock.Aim.SOUTH_WEST, DenseReflectingLensBlock.Aim.NORTH_WEST};
    public static final int LENS_COUNT = LENS_SPOTS.length;
    private static final int FIRST_LENS_CAP = 125;
    // Moon scaling for the overcharge cap, in fifths: full 5/5 down to new 1/5 (gentler than the charge rate's tenths)
    private static final int[] CAP_FIFTHS = {5, 4, 3, 2, 1, 2, 3, 4};
    private static final double LENS_MULTIPLIER = 1.2;
    public static final int MAX_OVERCHARGE = lensCap(LENS_SPOTS.length);

    // Overcharge fades alongside charge at dawn, but faster: a full 644 is gone in about 16 s
    public static final int OVERCHARGE_DRAIN_RATE = 40;

    private static final Component TITLE = Component.translatable("container.sam.starlight_altar");
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 4, 16),
            Block.box(3, 4, 3, 13, 12, 13),
            Block.box(1, 12, 1, 15, 16, 15));

    public StarlightAltarBlock(Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.SOUTH));
    }

    public static boolean isDrainTime(Level level) {
        long t = Math.floorMod(level.getDefaultClockTime(), 24000L);
        return !level.dimensionType().hasFixedTime() && (t >= CHARGE_END || t < DRAIN_END);
    }

    public static boolean isChargeTime(Level level) {
        long t = Math.floorMod(level.getDefaultClockTime(), 24000L);
        return !level.dimensionType().hasFixedTime() && t >= CHARGE_START && t < CHARGE_END;
    }

    public static int chargeRate(Level level, BlockPos pos) {
        return CHARGE_RATE[level.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, pos).index()];
    }

    public static BlockPos lensPos(BlockPos altar, int i) {
        return altar.offset(LENS_SPOTS[i][0], 2, LENS_SPOTS[i][1]);
    }

    // Lens on its two-block Mana Stone Pillar at corner i
    private static boolean lensFormed(Level level, BlockPos altar, int i) {
        BlockPos lens = lensPos(altar, i);
        return level.getBlockState(lens).is(ModBlocks.DENSE_REFLECTING_LENS.get())
                && level.getBlockState(lens.below()).is(ModBlocks.MANA_STONE_PILLAR.get())
                && level.getBlockState(lens.below(2)).is(ModBlocks.MANA_STONE_PILLAR.get());
    }

    public static boolean lensWorks(Level level, BlockPos altar, int i) {
        return lensFormed(level, altar, i) && level.canSeeSky(lensPos(altar, i).above());
    }

    // Turns formed lenses to face the altar and straightens any that no longer are
    private static void aimLenses(Level level, BlockPos altar, boolean altarPresent) {
        for (int i = 0; i < LENS_SPOTS.length; i++) {
            BlockPos lens = lensPos(altar, i);
            BlockState state = level.getBlockState(lens);
            if (!state.is(ModBlocks.DENSE_REFLECTING_LENS.get())) continue;

            DenseReflectingLensBlock.Aim aim = altarPresent && lensFormed(level, altar, i) ? LENS_AIMS[i] : DenseReflectingLensBlock.Aim.NONE;
            if (state.getValue(DenseReflectingLensBlock.AIM) != aim) level.setBlock(lens, state.setValue(DenseReflectingLensBlock.AIM, aim), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        aimLenses(level, pos, false);
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    public static int lenses(Level level, BlockPos altar) {
        int n = 0;
        for (int i = 0; i < LENS_SPOTS.length; i++) if (lensWorks(level, altar, i)) n++;
        return n;
    }

    // Lenses fill overcharge at a quarter of the boosted rate each, divided once so rounding doesn't make uneven steps
    public static int overchargeFill(int boostedRate, int lenses) {
        return Math.max(lenses, boostedRate * lenses / 4);
    }

    // +20% per working lens
    public static int boostedRate(int rate, int lenses) {
        return rate * (5 + lenses) / 5;
    }

    // Full moon, clear sky
    private static int lensCap(int lenses) {
        double cap = 0;
        for (int k = 0; k < lenses; k++) cap += FIRST_LENS_CAP * Math.pow(LENS_MULTIPLIER, k);
        // Never more overcharge than a full altar's charge
        return (int) Math.min(MAX_CHARGE, Math.round(cap));
    }

    public static int overchargeCap(Level level, BlockPos pos, int lenses) {
        if (level.isThundering() && level.isRainingAt(pos.above())) return 0;
        int phase = level.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, pos).index();
        int cap = lensCap(lenses) * CAP_FIFTHS[phase] / 5;
        return level.isRainingAt(pos.above()) ? cap / 2 : cap;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof StarlightAltarBlockEntity altar) {
            player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new StarlightAltarMenu(id, inv, ContainerLevelAccess.create(level, pos), altar), TITLE));
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StarlightAltarBlockEntity(pos, state);
    }

    // Every tick: advance any infusion. Once a second: charge under the night sky
    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;

        return (l, pos, s, be) -> {
            if (!(be instanceof StarlightAltarBlockEntity altar)) return;

            altar.serverTick((ServerLevel) l);
            if (l.getGameTime() % 20 != 0) return;

            aimLenses(l, pos, true);
            int lenses = lenses(l, pos);
            altar.setLenses(lenses);

            if (isChargeTime(l) && l.canSeeSky(pos.above())) {
                int rate = boostedRate(chargeRate(l, pos), lenses);
                int cap = overchargeCap(l, pos, lenses);
                altar.setOverchargeCap(cap);
                if (altar.overcharge() > cap) altar.addOvercharge(-Math.min(OVERCHARGE_DRAIN_RATE, altar.overcharge() - cap));
                else if (altar.charge() >= MAX_CHARGE) altar.addOvercharge(Math.min(overchargeFill(rate, lenses), cap - altar.overcharge()));
                else altar.addCharge(rate);
            } else if (isDrainTime(l)) {
                altar.setOverchargeCap(0);
                altar.addCharge(-DRAIN_RATE);
                altar.addOvercharge(-OVERCHARGE_DRAIN_RATE);
            } else if (!isChargeTime(l)) {
                // Past 7 AM nothing is left. Will also catch a sundial skipping over the fade, or an unloaded altar
                altar.setOverchargeCap(0);
                altar.addCharge(-MAX_CHARGE);
                altar.addOvercharge(-MAX_OVERCHARGE);
            }
        };
    }

}
