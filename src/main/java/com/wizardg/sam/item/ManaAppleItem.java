package com.wizardg.sam.item;

import com.wizardg.sam.SAM;
import com.wizardg.sam.mana.Mana;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

// Eating it awakens the player's mana (the first time) and gives Mana Boost at boostLevel for 2 minutes
// The first one of each kind eaten, also adds permanentBonus to max mana for good (Mana.permanentBonus)
public class ManaAppleItem extends Item {
    private static final int BOOST_TICKS = 2400;
    private final int boostLevel;
    private final int permanentBonus;

    public ManaAppleItem(Properties props, int boostLevel, int permanentBonus) {
        super(props);
        this.boostLevel = boostLevel;
        this.permanentBonus = permanentBonus;
    }

    public int permanentBonus() {
        return permanentBonus;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide())
            entity.addEffect(new MobEffectInstance(SAM.MANA_BOOST, BOOST_TICKS, boostLevel - 1, false, false, true));

        if (entity instanceof ServerPlayer player) {
            Mana.unlock(player);
            if (permanentBonus > 0) Mana.eatApple(player, this);
        }

        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("item.sam.mana_apple.desc").withStyle(ChatFormatting.AQUA));
        builder.accept(Component.translatable("item.sam.mana_apple.boost", Component.translatable("enchantment.level." + boostLevel))
                .withStyle(ChatFormatting.BLUE));

        if (permanentBonus > 0) {
            builder.accept(Component.translatable("item.sam.mana_apple.permanent", permanentBonus).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
