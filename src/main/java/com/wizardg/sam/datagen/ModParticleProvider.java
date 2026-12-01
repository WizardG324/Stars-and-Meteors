package com.wizardg.sam.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.data.ParticleDescriptionProvider;

import static com.wizardg.sam.SAM.*;

public class ModParticleProvider extends ParticleDescriptionProvider {
    public ModParticleProvider(PackOutput out) {
        super(out);
    }

    @Override
    protected void addDescriptions() {
        // Vanilla's firework sparkle, played from its largest frame down
        spriteSet(STAR_FLARE.get(), Identifier.withDefaultNamespace("glitter"), 8, true);
    }
}
