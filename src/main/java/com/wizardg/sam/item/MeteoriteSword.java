package com.wizardg.sam.item;

import com.wizardg.sam.SAM;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

// The meteorite sword ignores ARMOR_PIERCE of the target's armor
@EventBusSubscriber(modid = SAM.MODID)
public class MeteoriteSword {
    public static final float ARMOR_PIERCE = 0.1f;

    @SubscribeEvent
    static void hurt(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        ItemStack weapon = source.getWeaponItem();
        if (weapon == null || !weapon.is(ModItems.METEORITE_SWORD)) return;

        LivingEntity target = event.getEntity();
        event.addReductionModifier(DamageContainer.Reduction.ARMOR, (container, reduction) -> {
            // Armor's reduction worked out again with less armor through CombatRules, so a mod that replaces the armor formula is followed
            float damage = container.getNewDamage(), armor = target.getArmorValue();
            float toughness = (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
            float full = damage - CombatRules.getDamageAfterAbsorb(target, damage, source, armor, toughness);
            if (full <= 0) return reduction;

            float pierced = damage - CombatRules.getDamageAfterAbsorb(target, damage, source, armor * (1 - ARMOR_PIERCE), toughness);
            return reduction * pierced / full;
        });
    }

    @SubscribeEvent
    static void tooltip(ItemTooltipEvent event) {
        if (!event.getItemStack().is(ModItems.METEORITE_SWORD)) return;

        event.getToolTip().add(1, Component.translatable("item.sam.meteorite_sword.desc", Math.round(ARMOR_PIERCE * 100))
                .withStyle(ChatFormatting.GRAY));
    }
}
