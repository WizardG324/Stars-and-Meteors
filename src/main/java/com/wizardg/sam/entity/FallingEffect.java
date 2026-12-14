package com.wizardg.sam.entity;

import com.wizardg.sam.SAM;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;

// Given when a Comet runs out of mana under its rider. No fall damage until the rider lands, then it wears off
@EventBusSubscriber(modid = SAM.MODID)
public class FallingEffect extends MobEffect {
    public FallingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFD75A);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplification) {
        return !entity.onGround() && !entity.isInWater() && !entity.onClimbable() && !entity.isFallFlying();
    }

    @SubscribeEvent
    static void land(LivingFallEvent event) {
        if (event.getEntity().hasEffect(SAM.FALLING)) event.setCanceled(true);
    }
}
