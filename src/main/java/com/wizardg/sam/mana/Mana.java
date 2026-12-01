package com.wizardg.sam.mana;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wizardg.sam.SAM;
import com.wizardg.sam.item.ManaAppleItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

// A player's mana. lastUsed is the game time mana was last spent. Regen waits REGEN_DELAY ticks after it
public record Mana(int value, long lastUsed) {
    public static final int BASE_MAX = 100;
    // Mana after respawning, once unlocked
    public static final int RESPAWN = 30;
    // Extra max mana per level of Mana Boost
    public static final int BOOST_PER_LEVEL = 40;

    public static final int REGEN_INTERVAL = 5;
    public static final int REGEN_DELAY = 20;

    public static final Mana FULL = new Mana(BASE_MAX, Long.MIN_VALUE / 2);

    public static final MapCodec<Mana> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.fieldOf("value").forGetter(Mana::value),
            Codec.LONG.fieldOf("last_used").forGetter(Mana::lastUsed)
    ).apply(i, Mana::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Mana> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Mana::value,
            ByteBufCodecs.VAR_LONG, Mana::lastUsed,
            Mana::new);

    public static Mana get(Player player) {
        return player.getData(SAM.MANA);
    }

    public static int max(Player player) {
        MobEffectInstance boost = player.getEffect(SAM.MANA_BOOST);
        return BASE_MAX + permanentBonus(player) + (boost == null ? 0 : BOOST_PER_LEVEL * (boost.getAmplifier() + 1));
    }

    // The sum of each eaten mana apple kind's permanent bonus
    public static int permanentBonus(Player player) {
        int bonus = 0;
        for (Identifier id : player.getData(SAM.MANA_APPLES_EATEN)) {
            if (BuiltInRegistries.ITEM.getValue(id) instanceof ManaAppleItem apple) bonus += apple.permanentBonus();
        }
        return bonus;
    }

    // Server only. Records the apple's kind, so its permanent bonus counts once however many are eaten
    public static void eatApple(ServerPlayer player, ManaAppleItem apple) {
        Identifier id = BuiltInRegistries.ITEM.getKey(apple);
        List<Identifier> eaten = player.getData(SAM.MANA_APPLES_EATEN);
        if (eaten.contains(id)) return;
        List<Identifier> updated = new ArrayList<>(eaten);
        updated.add(id);
        player.setData(SAM.MANA_APPLES_EATEN, List.copyOf(updated));
        player.sendOverlayMessage(Component.translatable("sam.mana.permanent", apple.permanentBonus()).withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    public static boolean unlocked(Player player) {
        return player.getData(SAM.MANA_UNLOCKED);
    }

    // Server only. First mana apple: awaken the player's mana, starting empty
    public static void unlock(ServerPlayer player) {
        if (unlocked(player)) return;

        player.setData(SAM.MANA_UNLOCKED, true);
        player.setData(SAM.MANA, new Mana(0, player.level().getGameTime()));
        player.sendOverlayMessage(Component.translatable("sam.mana.unlocked").withStyle(ChatFormatting.AQUA));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS, 1.0f, 2.0f);
    }

    // Server only. Adds mana up to the max without touching the regen delay
    public static void add(ServerPlayer player, int amount) {
        Mana mana = get(player);
        player.setData(SAM.MANA, new Mana(Math.min(max(player), mana.value + amount), mana.lastUsed));
    }

    public static void lock(ServerPlayer player) {
        player.setData(SAM.MANA_UNLOCKED, false);
    }

    // Server only. Spends the mana and restarts the regen delay, false if there isn't enough
    public static boolean tryUse(Player player, int amount) {
        if (player.hasInfiniteMaterials()) return true;
        if (!unlocked(player)) return false;

        Mana mana = get(player);
        if (mana.value < amount) return false;

        player.setData(SAM.MANA, new Mana(mana.value - amount, player.level().getGameTime()));
        return true;
    }

    @EventBusSubscriber(modid = SAM.MODID)
    static class Regen {
        // Mana isn't copied on death. An awakened player comes back with a little mana instead of none
        @SubscribeEvent
        static void respawn(PlayerEvent.Clone event) {
            if (event.isWasDeath() && unlocked(event.getOriginal())) {
                event.getEntity().setData(SAM.MANA, new Mana(RESPAWN, FULL.lastUsed));
            }
        }

        @SubscribeEvent
        static void tick(PlayerTickEvent.Post event) {
            if (!(event.getEntity() instanceof ServerPlayer player) || !unlocked(player)) return;

            Mana mana = get(player);
            long time = player.level().getGameTime();
            int max = max(player);

            // A Mana Boost wearing off drops anything above the normal max
            if (mana.value > max) {
                player.setData(SAM.MANA, new Mana(max, mana.lastUsed));
            } else if (mana.value < max && time - mana.lastUsed >= REGEN_DELAY && time % REGEN_INTERVAL == 0) {
                player.setData(SAM.MANA, new Mana(mana.value + 1, mana.lastUsed));
            }
        }
    }
}
