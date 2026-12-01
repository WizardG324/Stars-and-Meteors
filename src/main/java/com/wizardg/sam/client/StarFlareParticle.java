package com.wizardg.sam.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

// A small sparkle left hanging in the air, randomly bright yellow or white: full bright, plays the end rod's glitter frames as it shrinks and fades
public class StarFlareParticle extends SimpleAnimatedParticle {
    StarFlareParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z, sprites, 0);

        xd = yd = zd = 0;
        quadSize *= 0.9f;
        lifetime = 14 + random.nextInt(6);

        boolean white = random.nextBoolean();
        setColor(white ? 0xFFFFFF : 0xFFE040);
        setFadeColor(white ? 0xFFF4C0 : 0xFFB020);
        setSpriteFromAge(sprites);
    }

    @Override
    public float getQuadSize(float partialTicks) {
        return quadSize * (1 - (age + partialTicks) / lifetime * 0.6f);
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double xa, double ya, double za, RandomSource random) {
            return new StarFlareParticle(level, x, y, z, sprites);
        }
    }
}
