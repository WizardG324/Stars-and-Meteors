package com.wizardg.sam.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wizardg.sam.SAM;
import com.wizardg.sam.SkyEvents;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

// TODO: Eventually re-add live meteors falling down, and making craters

// Meteorites called down with a Meteor Tablet, saved with the world, plus every one that has landed
// Each lands at a spot fixed when the tablet is used (MIN_DISTANCE-MAX_DISTANCE blocks away in a random direction) at a random time on the coming night
@EventBusSubscriber(modid = SAM.MODID)
public class MeteorSchedule extends SavedData {
    public static final int MIN_DISTANCE = 320, MAX_DISTANCE = 512;

    // The window meteors fall in: from 8:30 PM to 4:00 AM, inside the star-time night (8 PM - 5 AM)
    private static final int FIRST = 14500, LAST = 22000;
    private static final int RELOCATE_MIN = 48, RELOCATE_MAX = 128;

    // origin is unused now (meteors used to start over it)
    public record Pending(ResourceKey<Level> dimension, Optional<UUID> summoner, BlockPos origin, BlockPos target, long fireAt) {
        static final Codec<Pending> CODEC = RecordCodecBuilder.create(i -> i.group(
                Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Pending::dimension),
                UUIDUtil.CODEC.optionalFieldOf("summoner").forGetter(Pending::summoner),
                BlockPos.CODEC.fieldOf("origin").forGetter(Pending::origin),
                BlockPos.CODEC.fieldOf("target").forGetter(Pending::target),
                Codec.LONG.fieldOf("fire_at").forGetter(Pending::fireAt)
        ).apply(i, Pending::new));

        Pending at(long time) {
            return new Pending(dimension, summoner, origin, target, time);
        }
    }

    // The oldest saves are just the pending list. Older ones have no craters (their "landed" field is ignored)
    private static final Codec<MeteorSchedule> CODEC = Codec.withAlternative(
            RecordCodecBuilder.create(i -> i.group(
                    Pending.CODEC.listOf().fieldOf("pending").forGetter(s -> s.pending),
                    GlobalPos.CODEC.listOf().optionalFieldOf("craters", List.of()).forGetter(s -> s.craters),
                    GlobalPos.CODEC.listOf().optionalFieldOf("unbuilt", List.of()).forGetter(s -> s.unbuilt)
            ).apply(i, MeteorSchedule::new)),
            Pending.CODEC.listOf().xmap(p -> new MeteorSchedule(p, List.of(), List.of()), s -> s.pending));

    public static final SavedDataType<MeteorSchedule> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(SAM.MODID, "meteor_schedule"), MeteorSchedule::new, CODEC);

    private final List<Pending> pending;

    // Every landed meteorite, and those whose crater still waits for its chunks to be loaded
    private final List<GlobalPos> craters, unbuilt;

    public MeteorSchedule() {
        this(List.of(), List.of(), List.of());
    }

    private MeteorSchedule(List<Pending> pending, List<GlobalPos> craters, List<GlobalPos> unbuilt) {
        this.pending = new ArrayList<>(pending);
        this.craters = new ArrayList<>(craters);
        this.unbuilt = new ArrayList<>(unbuilt);
    }

    public static MeteorSchedule get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    // A spot MIN_DISTANCE-MAX_DISTANCE blocks from `from` in a random direction, at from's height (the real ground height is found when the meteor falls)
    public static BlockPos pickTarget(RandomSource random, BlockPos from) {
        double angle = random.nextDouble() * Math.PI * 2;
        int distance = MIN_DISTANCE + random.nextInt(MAX_DISTANCE - MIN_DISTANCE + 1);
        return from.offset((int) (Math.cos(angle) * distance), 0, (int) (Math.sin(angle) * distance));
    }

    // A spot RELOCATE_MIN-RELOCATE_MAX blocks from an unsafe one, in a random direction far enough to leave most bases and claims behind
    private static BlockPos relocate(RandomSource random, BlockPos from) {
        double angle = random.nextDouble() * Math.PI * 2;
        int distance = RELOCATE_MIN + random.nextInt(RELOCATE_MAX - RELOCATE_MIN + 1);
        return from.offset((int) (Math.cos(angle) * distance), 0, (int) (Math.sin(angle) * distance));
    }

    // Clock time of a random moment on the coming night. Tonight if it hasn't started yet, otherwise the next one
    private static long nextNight(Level level) {
        long clock = level.getDefaultClockTime();
        long time = Math.floorMod(clock, 24000L), day = clock - time;
        long base = time < SkyEvents.STARS_START ? day : day + 24000;
        return base + FIRST + level.getRandom().nextInt(LAST - FIRST);
    }

    public void schedule(ServerLevel level, ServerPlayer summoner, BlockPos target) {
        pending.add(new Pending(level.dimension(), Optional.of(summoner.getUUID()), summoner.blockPosition(), target, nextNight(level)));
        setDirty();
    }

    // Records a meteorite at `target`. Its crater is built once its chunks are loaded, so nothing is generated for it
    // The summoner, if online, is told it has landed
    public static void land(ServerLevel level, @Nullable ServerPlayer summoner, BlockPos target) {
        MeteorSchedule schedule = get(level.getServer());
        GlobalPos crater = GlobalPos.of(level.dimension(), target);

        schedule.craters.add(crater);
        schedule.unbuilt.add(crater);
        schedule.setDirty();

        if (summoner != null) {
            summoner.sendOverlayMessage(Component.translatable("item.sam.meteor_tablet.landed").withStyle(ChatFormatting.GOLD));
            summoner.level().playSound(null, summoner.getX(), summoner.getY(), summoner.getZ(),
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.AMBIENT, 0.6f, 0.5f);
        }
    }

    // The landed crater in `level` closest to `from`, if any
    public Optional<GlobalPos> nearest(ServerLevel level, BlockPos from) {
        return craters.stream().filter(c -> c.dimension() == level.dimension())
                .min(Comparator.comparingDouble(c -> c.pos().distSqr(from)));
    }

    @SubscribeEvent
    static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 0) return;

        MeteorSchedule schedule = get(server);

        // Checked here rather than on chunk load, since the crater spans the chunks around its own
        // A spot that isn't safe (a claim or a build) moves the meteorite to a fresh one nearby, which is built once that's loaded
        for (ListIterator<GlobalPos> it = schedule.unbuilt.listIterator(); it.hasNext(); ) {
            GlobalPos c = it.next();
            ServerLevel level = server.getLevel(c.dimension());

            if (level == null) {
                it.remove();
            } else if (!MeteorCrater.loaded(level, c.pos())) {
                continue;
            } else if (MeteorCrater.safe(level, c.pos())) {
                MeteorCrater.place(level, c.pos());
                it.remove();
            } else {
                GlobalPos moved = GlobalPos.of(c.dimension(), relocate(level.getRandom(), c.pos()));
                it.set(moved);

                // The compass follows it to the new spot
                int i = schedule.craters.indexOf(c);
                if (i >= 0) schedule.craters.set(i, moved);
            }

            schedule.setDirty();
        }

        for (ListIterator<Pending> it = schedule.pending.listIterator(); it.hasNext(); ) {
            Pending p = it.next();
            ServerLevel level = server.getLevel(p.dimension());

            if (level == null) {
                it.remove();
            } else if (level.getDefaultClockTime() < p.fireAt()) {
                continue;
            } else if (!SkyEvents.isStarTime(level)) {
                // Its moment went by unseen (the night was slept through, or the time was set). Wait for the next night
                it.set(p.at(nextNight(level)));
            } else {
                it.remove();
                land(level, p.summoner().map(server.getPlayerList()::getPlayer).orElse(null), p.target());
            }

            schedule.setDirty();
        }
    }
}
