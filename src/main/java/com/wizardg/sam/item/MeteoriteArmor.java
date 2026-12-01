package com.wizardg.sam.item;

import com.wizardg.sam.SAM;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

// Gives full Knockback Resistance, and sets attackers on fire, when a full set is worn
@EventBusSubscriber(modid = SAM.MODID)
public class MeteoriteArmor {
    private static final Identifier SET_BONUS = Identifier.fromNamespaceAndPath(SAM.MODID, "meteorite_set");
    private static final int FIRE_TICKS = 80;

    public static boolean fullSet(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.METEORITE_HELMET)
                && entity.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.METEORITE_CHESTPLATE)
                && entity.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.METEORITE_LEGGINGS)
                && entity.getItemBySlot(EquipmentSlot.FEET).is(ModItems.METEORITE_BOOTS);
    }

    // Also fires for everything worn on an entity's first tick, so the modifier comes back after loading
    @SubscribeEvent
    static void equipment(LivingEquipmentChangeEvent event) {
        if (!event.getSlot().isArmor()) return;

        AttributeInstance knockback = event.getEntity().getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (knockback == null) return;

        boolean full = fullSet(event.getEntity());
        if (full && !knockback.hasModifier(SET_BONUS)) {
            knockback.addTransientModifier(new AttributeModifier(SET_BONUS, 1.0, AttributeModifier.Operation.ADD_VALUE));
        } else if (!full) {
            knockback.removeModifier(SET_BONUS);
        }
    }

    @SubscribeEvent
    static void hurt(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();

        // Only apply if hit with a melee attack
        if (source.getEntity() instanceof LivingEntity attacker && source.getDirectEntity() == attacker
                && attacker != event.getEntity() && fullSet(event.getEntity())) {
            attacker.igniteForTicks(FIRE_TICKS);
        }
    }

    @SubscribeEvent
    static void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.is(ModItems.METEORITE_HELMET) || stack.is(ModItems.METEORITE_CHESTPLATE) ||
                stack.is(ModItems.METEORITE_LEGGINGS) || stack.is(ModItems.METEORITE_BOOTS))) return;

        List<Component> lines = event.getToolTip();
        lines.add(1, Component.translatable("item.sam.meteorite_armor.set").withStyle(ChatFormatting.GOLD));
        lines.add(2, Component.translatable("item.sam.meteorite_armor.set.knockback").withStyle(ChatFormatting.GRAY));
        lines.add(3, Component.translatable("item.sam.meteorite_armor.set.burn", FIRE_TICKS / 20).withStyle(ChatFormatting.GRAY));
    }
}
