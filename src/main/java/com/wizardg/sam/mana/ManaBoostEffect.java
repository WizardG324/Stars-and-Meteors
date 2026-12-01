package com.wizardg.sam.mana;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

// Raises max mana by Mana.BOOST_PER_LEVEL per level while active (see Mana.max)
public class ManaBoostEffect extends MobEffect {
    public ManaBoostEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x5A9CFF);
    }
}
