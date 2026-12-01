package com.wizardg.sam.item;

import com.wizardg.sam.SAM;
import com.wizardg.sam.mana.Mana;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

// Charm curio: SHARE of the damage that would reach the wearer's health (after armor) is paid from mana instead then it rests for COOLDOWN ticks
// All or nothing: if the mana can't cover that share, or mana is locked, nothing happens and no cooldown starts
@EventBusSubscriber(modid = SAM.MODID)
public class ManaShieldItem extends Item implements ICurioItem {
    public static final float SHARE = 0.25f;
    public static final int MANA_PER_DAMAGE = 10;
    public static final int COOLDOWN = 60;

    public ManaShieldItem(Properties props) {
        super(props);
    }

    @SubscribeEvent
    static void absorb(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !Mana.unlocked(player)) return;

        ItemStack shield = CuriosApi.getCuriosInventory(player).flatMap(inv -> inv.findFirstCurio(ModItems.MANA_SHIELD.get()))
                .map(SlotResult::stack).orElse(ItemStack.EMPTY);

        if (shield.isEmpty() || player.getCooldowns().isOnCooldown(shield)) return;

        float damage = event.getNewDamage();
        float redirected = damage * SHARE;
        if (redirected <= 0) return;

        if (Mana.tryUse(player, Mth.ceil(redirected * MANA_PER_DAMAGE))) {
            event.setNewDamage(damage - redirected);
            player.getCooldowns().addCooldown(shield, COOLDOWN);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("item.sam.mana_shield.desc", Math.round(SHARE * 100)).withStyle(ChatFormatting.AQUA));
        builder.accept(Component.translatable("item.sam.mana_shield.cooldown", COOLDOWN / 20).withStyle(ChatFormatting.GRAY));
    }
}
