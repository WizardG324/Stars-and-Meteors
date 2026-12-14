package com.wizardg.sam.item;

import com.wizardg.sam.SAM;
import com.wizardg.sam.entity.Comet;
import com.wizardg.sam.mana.Mana;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

// Use to summon a Comet and ride it, use again to get off
public class CometRiderItem extends Item {
    private static final int COOLDOWN = 10;
    private static final double LIFT = 0.6;

    public CometRiderItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getVehicle() instanceof Comet comet) {
            if (!level.isClientSide()) comet.release(player);
            player.getCooldowns().addCooldown(stack, COOLDOWN);
            return InteractionResult.SUCCESS;
        }

        // Checked on both sides so the client doesn't predict a ride the server will refuse
        if (!player.hasInfiniteMaterials() && !Mana.unlocked(player)) {
            if (level.isClientSide()) player.sendOverlayMessage(Component.translatable("sam.mana.locked"));
            player.playSound(SoundEvents.AMETHYST_BLOCK_HIT, 0.6f, 0.6f);
            return InteractionResult.FAIL;
        }

        if (!player.hasInfiniteMaterials() && Mana.get(player).value() <= 0) {
            player.playSound(SoundEvents.AMETHYST_BLOCK_HIT, 0.6f, 0.6f);
            return InteractionResult.FAIL;
        }

        if (player.isPassenger()) return InteractionResult.FAIL;

        if (level instanceof ServerLevel server) {
            Comet comet = SAM.COMET.get().create(server, EntitySpawnReason.TRIGGERED);
            if (comet == null) return InteractionResult.FAIL;
            // Lift off the ground so the star isn't sunk into it, if there's room above
            double lift = player.onGround() && level.noCollision(player, player.getBoundingBox().move(0, LIFT + comet.getBbHeight(), 0)) ? LIFT : 0;
            comet.snapTo(player.getX(), player.getY() + lift, player.getZ(), player.getYRot(), 0.0f);
            server.addFreshEntity(comet);
            player.startRiding(comet, true, true);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 1.2f);
        player.getCooldowns().addCooldown(stack, COOLDOWN);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("item.sam.comet_rider.desc").withStyle(ChatFormatting.AQUA));
        builder.accept(Component.translatable("item.sam.comet_rider.cost", Comet.MANA_PER_TICK * 20, Comet.SPRINT_MANA_PER_TICK * 20)
                .withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("item.sam.comet_rider.controls").withStyle(ChatFormatting.DARK_GRAY));
    }
}
