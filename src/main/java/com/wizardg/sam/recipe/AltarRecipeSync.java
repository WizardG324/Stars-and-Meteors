package com.wizardg.sam.recipe;

import com.wizardg.sam.SAM;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

// Recipes of modded types only reach clients when asked for. JEI reads altar recipes from the copy the client keeps
@EventBusSubscriber(modid = SAM.MODID)
public class AltarRecipeSync {
    @SubscribeEvent
    static void sync(OnDatapackSyncEvent event) {
        event.sendRecipes(SAM.ALTAR_RECIPE_TYPE.get());
    }
}
