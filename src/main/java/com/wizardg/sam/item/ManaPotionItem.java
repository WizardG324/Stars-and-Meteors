package com.wizardg.sam.item;

import com.wizardg.sam.SAM;
import com.wizardg.sam.mana.Mana;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.Level;

// Drinkable mana: restores `mana` and puts every mana potion on a shared cooldown of `cooldownTicks`
public class ManaPotionItem extends Item {
    // All mana potions share this cooldown group, so drinking any one cools down the others
    public static final Identifier COOLDOWN_GROUP = Identifier.fromNamespaceAndPath(SAM.MODID, "mana_potion");

    private final int mana;
    private final int cooldownTicks;

    public ManaPotionItem(Properties props, int mana, int cooldownTicks) {
        super(props);
        this.mana = mana;
        this.cooldownTicks = cooldownTicks;
    }

    // Drinks like a potion and leaves a glass bottle. The use cooldown component only puts the item in the shared group
    public static Properties properties(Properties props) {
        return props.stacksTo(9)
                .component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK)
                .component(DataComponents.USE_COOLDOWN, new UseCooldown(0.05f, Optional.of(COOLDOWN_GROUP)))
                .usingConvertsTo(Items.GLASS_BOTTLE);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.hasInfiniteMaterials()) {
            Component refusal = !Mana.unlocked(player) ? Component.translatable("sam.mana.locked")
                    : Mana.get(player).value() >= Mana.max(player) ? Component.translatable("sam.mana.full") : null;

            if (refusal != null) {
                if (level.isClientSide()) player.sendOverlayMessage(refusal);
                return InteractionResult.FAIL;
            }
        }

        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            Mana.add(player, mana);
            player.getCooldowns().addCooldown(COOLDOWN_GROUP, cooldownTicks);
        }

        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("item.sam.mana_potion.restores", mana).withStyle(ChatFormatting.AQUA));
        builder.accept(Component.translatable("item.sam.mana_potion.cooldown", cooldownTicks / 20).withStyle(ChatFormatting.GRAY));
    }
}
