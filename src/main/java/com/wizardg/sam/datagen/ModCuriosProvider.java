package com.wizardg.sam.datagen;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import top.theillusivec4.curios.api.CuriosDataProvider;

import static com.wizardg.sam.SAM.*;
import static com.wizardg.sam.item.ModItems.*;

// Gives players the bracelet, charm and necklace slots, and tags the items for them
public class ModCuriosProvider extends CuriosDataProvider {
    public ModCuriosProvider(PackOutput out, CompletableFuture<HolderLookup.Provider> lookup) {
        super(MODID, out, lookup);
    }

    @Override
    public void generate(HolderLookup.Provider registries) {
        createEntities(MODID).addPlayer().addSlots("bracelet", "charm", "necklace");

        tag("bracelet").add(MANA_BAND.get(), GREATER_MANA_BAND.get());
        tag("charm").add(MANA_SHIELD.get());
        tag("necklace").add(NIGHTWALKERS_CHARM.get());
    }
}
