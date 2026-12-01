package com.wizardg.sam.datagen;

import com.wizardg.sam.SAM;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = SAM.MODID, value = Dist.CLIENT) // Model datagen needs client classes
public class ModDataGen {
    @SubscribeEvent
    static void gather(GatherDataEvent.Client event) {
        PackOutput out = event.getGenerator().getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        event.getGenerator().addProvider(true, new ModModelProvider(out));
        event.getGenerator().addProvider(true, new ModLanguageProvider(out));
        event.getGenerator().addProvider(true, new ModBlockTagsProvider(out, lookup));
        event.getGenerator().addProvider(true, new ModItemTagsProvider(out, lookup));
        event.getGenerator().addProvider(true, new ModCuriosProvider(out, lookup));
        event.getGenerator().addProvider(true, new ModParticleProvider(out));
        event.getGenerator().addProvider(true, new ModEquipmentProvider(out));
        event.getGenerator().addProvider(true, new LootTableProvider(out, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(ModBlockLootProvider::new, LootContextParamSets.BLOCK)), lookup));
        event.getGenerator().addProvider(true, new ModRecipeProvider.Runner(out, lookup));
    }
}
