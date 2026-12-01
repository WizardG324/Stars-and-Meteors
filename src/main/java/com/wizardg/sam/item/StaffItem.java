package com.wizardg.sam.item;

import com.wizardg.sam.entity.StarBolt;
import com.wizardg.sam.mana.Mana;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

// Casts a Star Bolt that deals the staff's magic damage. Only the bolt does damage, melee hits are plain fists
public class StaffItem extends Item {
    private final float damage;
    protected final int cooldownTicks;
    private final int manaCost;

    public StaffItem(Item.Properties props, float damage, int cooldownTicks, int manaCost) {
        super(props);
        this.damage = damage;
        this.cooldownTicks = cooldownTicks;
        this.manaCost = manaCost;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!cast(level, player, stack, hand)) return InteractionResult.FAIL;

        player.getCooldowns().addCooldown(stack, cooldownTicks);
        return InteractionResult.SUCCESS;
    }

    // Spends the mana and fires one bolt. False when the player can't pay the mana cost
    protected boolean cast(Level level, Player player, ItemStack stack, InteractionHand hand) {
        // Checked on both sides so the client doesn't predict a cast the server will refuse
        if (!player.hasInfiniteMaterials() && !Mana.unlocked(player)) {
            if (level.isClientSide()) player.sendOverlayMessage(Component.translatable("sam.mana.locked"));

            player.playSound(SoundEvents.AMETHYST_BLOCK_HIT, 0.6f, 0.6f);
            return false;
        }

        if (!player.hasInfiniteMaterials() && Mana.get(player).value() < manaCost) {
            player.playSound(SoundEvents.AMETHYST_BLOCK_HIT, 0.6f, 0.6f);
            return false;
        }

        if (level instanceof ServerLevel server) {
            Mana.tryUse(player, manaCost);
            shoot(server, player, stack).setDamage(damage);
            stack.hurtAndBreak(1, player, hand);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 1.6f);
        return true;
    }

    protected StarBolt shoot(ServerLevel server, Player player, ItemStack stack) {
        return Projectile.spawnProjectileFromRotation(StarBolt::new, server, stack, player, 0.0f, 2.5f, 0.0f);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("item.sam.staff.magic_damage", format(damage)).withStyle(ChatFormatting.LIGHT_PURPLE));
        builder.accept(Component.translatable("item.sam.staff.cooldown", format(cooldownTicks / 20f)).withStyle(ChatFormatting.AQUA));
    }

    // Converts a value to a string
    private static String format(float value) {
        return value == (int) value ? String.valueOf((int) value) : String.valueOf(value);
    }
}
