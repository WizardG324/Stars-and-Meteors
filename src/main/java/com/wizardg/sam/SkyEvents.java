package com.wizardg.sam;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.wizardg.sam.block.entity.StarCatcherBlockEntity;
import com.wizardg.sam.config.ServerConfig;
import com.wizardg.sam.entity.FallingStar;
import com.wizardg.sam.entity.MeteorSchedule;
import com.wizardg.sam.entity.SkyObject;
import com.wizardg.sam.mana.Mana;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = SAM.MODID)
public class SkyEvents {
    @SubscribeEvent
    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) return;

        ServerLevel level = player.level();
        if (player.tickCount % 20 != 0 || !isStarTime(level)) return;

        RandomSource rand = level.getRandom();
        int stars = ServerConfig.STAR_RARITY.get();
        if (stars > 0 && rand.nextInt(stars) == 0) star(player);
    }

    // Day clock starts at 6:00 AM: 14000 = 8:00 PM, 23000 = 5:00 AM sunrise
    public static final int STARS_START = 14000, STARS_END = 23000;

    public static boolean isStarTime(Level level) {
        if (level.dimensionType().hasFixedTime()) return false;

        long t = Math.floorMod(level.getDefaultClockTime(), 24000L);
        return t >= STARS_START && t < STARS_END;
    }

    // Speed in blocks per tick. Faster stars hit harder (fallingStarDamageVelocity)
    private static final double STAR_MIN_SPEED = 1.0, STAR_MAX_SPEED = 2.5;

    static boolean star(ServerPlayer player) {
        double speed = STAR_MIN_SPEED + player.level().getRandom().nextDouble() * (STAR_MAX_SPEED - STAR_MIN_SPEED);
        FallingStar star = new FallingStar(SAM.FALLING_STAR.get(), player.level());

        // A Star Catcher the player owns nearby takes it instead of the random spot
        StarCatcherBlockEntity catcher = StarCatcherBlockEntity.find(player);
        if (catcher != null) {
            star.setCatcher(catcher.getBlockPos());
            SkyObject.launch(star, player.level(), catcher.getBlockPos().above(), speed);
            return true;
        }

        return launch(star, player, 8, 40, speed);
    }

    // Meteorites only come from a Meteor Tablet, so this lands one right away, as far off as a tablet would, and says where
    static boolean meteor(ServerPlayer player) {
        BlockPos target = MeteorSchedule.pickTarget(player.getRandom(), player.blockPosition());
        MeteorSchedule.land(player.level(), player, target);
        player.sendSystemMessage(Component.literal("Meteorite at x " + target.getX() + ", z " + target.getZ()));
        return true;
    }

    // mmm lunch
    private static boolean launch(SkyObject obj, ServerPlayer player, int min, int max, double speed) {
        ServerLevel level = player.level();
        RandomSource rand = level.getRandom();

        double angle = rand.nextDouble() * Math.PI * 2;
        int dist = min + rand.nextInt(max - min + 1);
        int x = player.getBlockX() + (int) (Math.cos(angle) * dist);
        int z = player.getBlockZ() + (int) (Math.sin(angle) * dist);
        if (!level.isLoaded(new BlockPos(x, 0, z))) return false;

        BlockPos target = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
        SkyObject.launch(obj, level, target, speed);

        return true;
    }

    @SubscribeEvent
    static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(SAM.MODID)
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("star").executes(ctx -> run(ctx, SkyEvents::star)))
                .then(Commands.literal("meteor").executes(ctx -> run(ctx, SkyEvents::meteor)))
                .then(Commands.literal("mana")
                        .then(Commands.literal("unlock")
                                .executes(ctx -> setMana(ctx, List.of(ctx.getSource().getPlayerOrException()), true))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> setMana(ctx, EntityArgument.getPlayers(ctx, "targets"), true))))
                        .then(Commands.literal("lock")
                                .executes(ctx -> setMana(ctx, List.of(ctx.getSource().getPlayerOrException()), false))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> setMana(ctx, EntityArgument.getPlayers(ctx, "targets"), false)))))
                .then(Commands.literal("sundial").then(Commands.literal("reset")
                        .executes(ctx -> resetSundial(ctx, List.of(ctx.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> resetSundial(ctx, EntityArgument.getPlayers(ctx, "targets")))))));
    }

    private static int setMana(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> players, boolean unlock) {
        for (ServerPlayer player : players) {
            if (unlock) Mana.unlock(player);
            else Mana.lock(player);
        }

        String key = "commands.sam.mana." + (unlock ? "unlock" : "lock") + (players.size() == 1 ? ".single" : ".multiple");
        Object who = players.size() == 1 ? players.iterator().next().getDisplayName() : players.size();
        ctx.getSource().sendSuccess(() -> Component.translatable(key, who), true);
        return players.size();
    }

    private static int resetSundial(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) player.setData(SAM.SUNDIAL_READY_AT, 0L);

        Component message = players.size() == 1
                ? Component.translatable("commands.sam.sundial.reset.single", players.iterator().next().getDisplayName())
                : Component.translatable("commands.sam.sundial.reset.multiple", players.size());
        ctx.getSource().sendSuccess(() -> message, true);
        return players.size();
    }

    private static int run(CommandContext<CommandSourceStack> ctx, Predicate<ServerPlayer> spawn) throws CommandSyntaxException {
        return spawn.test(ctx.getSource().getPlayerOrException()) ? 1 : 0;
    }
}
