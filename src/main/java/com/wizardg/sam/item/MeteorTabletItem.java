package com.wizardg.sam.item;

import com.wizardg.sam.SkyEvents;
import com.wizardg.sam.entity.MeteorSchedule;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

// Used up to call down a meteor on the coming night (see MeteorSchedule). Needs the dimension to be at night
public class MeteorTabletItem extends Item {
    public MeteorTabletItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.dimensionType().hasFixedTime()) {
            player.sendOverlayMessage(Component.translatable("item.sam.meteor_tablet.no_night").withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }

        if (level instanceof ServerLevel server && player instanceof ServerPlayer summoner) {
            MeteorSchedule.get(server.getServer()).schedule(server, summoner, MeteorSchedule.pickTarget(server.getRandom(), summoner.blockPosition()));
            String when = SkyEvents.isStarTime(server) ? "next_night" : "tonight";
            summoner.sendOverlayMessage(Component.translatable("item.sam.meteor_tablet." + when).withStyle(ChatFormatting.GOLD));
            server.playSound(null, summoner.getX(), summoner.getY(), summoner.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 0.6f);
        }

        player.getItemInHand(hand).consume(1, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("item.sam.meteor_tablet.desc").withStyle(ChatFormatting.GRAY));
    }
}
