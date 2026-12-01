package com.wizardg.sam.item;

import com.wizardg.sam.entity.ManaLaser;
import com.wizardg.sam.entity.StarBolt;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

// A staff that keeps firing while use is held: one bolt at once, then one every cooldownTicks until released or out of mana
public class ManaBlasterItem extends StaffItem {
    private static final int HOLD_TICKS = 72000;
    private final int pierce;

    // pierce: how many enemies each laser passes through before stopping on the next
    public ManaBlasterItem(Properties props, float damage, int fireTicks, int manaCost, int pierce) {
        super(props, damage, fireTicks, manaCost);
        this.pierce = pierce;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!cast(level, player, player.getItemInHand(hand), hand)) return InteractionResult.FAIL;

        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int ticksRemaining) {
        int held = HOLD_TICKS - ticksRemaining;

        if (held > 0 && held % cooldownTicks == 0 && entity instanceof Player player
                && !cast(level, player, stack, player.getUsedItemHand())) {
            player.stopUsingItem();
        }
    }

    // Wait out the rest of the current shot's interval, so clicking quickly can't fire faster than holding
    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int ticksRemaining) {
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(stack, cooldownTicks - (HOLD_TICKS - ticksRemaining) % cooldownTicks);
        }

        return true;
    }

    // Faster than the staff's bolt, so it reads as a laser
    @Override
    protected StarBolt shoot(ServerLevel server, Player player, ItemStack stack) {
        ManaLaser laser = Projectile.spawnProjectileFromRotation(ManaLaser::new, server, stack, player, 0.0f, 4.0f, 0.0f);
        laser.setPierce(pierce);

        return laser;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, builder, flag);
        if (pierce > 0) builder.accept(Component.translatable("item.sam.mana_blaster.pierce", pierce).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return HOLD_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.NONE;
    }
}
