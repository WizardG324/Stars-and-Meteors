package com.wizardg.sam.item;

import com.wizardg.sam.SAM;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

// The laserblade ignores every damage reduction, and sets what it hits on fire
@EventBusSubscriber(modid = SAM.MODID)
public class Laserblade {
    private static final int FIRE_TICKS = 160; // Fire Aspect II's 8 s

    private static boolean hitBy(DamageSource source) {
        ItemStack weapon = source.getWeaponItem();
        return weapon != null && weapon.is(ModItems.LASERBLADE);
    }

    @SubscribeEvent
    static void hurt(LivingIncomingDamageEvent event) {
        if (!hitBy(event.getSource())) return;

        // Absorption hearts are left unspent. INVULNERABILITY (hurt frames) still applies, so hits can't stack inside them
        for (DamageContainer.Reduction type : EnumSet.complementOf(EnumSet.of(DamageContainer.Reduction.INVULNERABILITY))) {
            event.addReductionModifier(type, (container, reduction) -> 0);
        }
    }

    @SubscribeEvent
    static void ignite(LivingDamageEvent.Post event) {
        if (hitBy(event.getSource())) event.getEntity().igniteForTicks(FIRE_TICKS);
    }

    @SubscribeEvent
    static void tooltip(ItemTooltipEvent event) {
        if (!event.getItemStack().is(ModItems.LASERBLADE)) return;
        List<Component> lines = event.getToolTip();
        lines.add(1, Component.translatable("item.sam.laserblade.pierce").withStyle(ChatFormatting.GRAY));
        lines.add(2, Component.translatable("item.sam.laserblade.ignite", FIRE_TICKS / 20).withStyle(ChatFormatting.GRAY));
    }
}
