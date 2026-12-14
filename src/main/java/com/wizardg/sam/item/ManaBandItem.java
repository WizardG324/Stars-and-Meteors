package com.wizardg.sam.item;

import com.wizardg.sam.entity.Comet;
import com.wizardg.sam.mana.Mana;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

// Bracelet curio: restores `regen` mana every second on top of normal regen, ignoring its delay
// The Mana Band and the Greater Mana Band share the one bracelet slot
public class ManaBandItem extends Item implements ICurioItem {
    private final int regen;

    public ManaBandItem(Properties props, int regen) {
        super(props);
        this.regen = regen;
    }

    @Override
    public void curioTick(SlotContext slot, ItemStack stack) {
        // Riding a Comet holds back all mana gain, the band's included
        if (slot.entity() instanceof ServerPlayer player && Mana.unlocked(player) && !(player.getVehicle() instanceof Comet)
                && player.level().getGameTime() % 20 == 0) {
            Mana.add(player, regen);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("item.sam.mana_band.regen", regen).withStyle(ChatFormatting.AQUA));
    }
}
