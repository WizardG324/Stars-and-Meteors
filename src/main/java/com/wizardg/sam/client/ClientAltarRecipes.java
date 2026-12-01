package com.wizardg.sam.client;

import com.wizardg.sam.SAM;
import com.wizardg.sam.recipe.AltarRecipe;
import java.util.List;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

// The altar recipes the server sent (recipe/AltarRecipeSync), for JEI
@EventBusSubscriber(modid = SAM.MODID, value = Dist.CLIENT)
public class ClientAltarRecipes {
    private static List<RecipeHolder<AltarRecipe>> recipes = List.of();

    public static List<RecipeHolder<AltarRecipe>> get() {
        return recipes;
    }

    // Ahead of JEI's own listener, which may start JEI (and ask for these) on the same event
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void received(RecipesReceivedEvent event) {
        recipes = List.copyOf(event.getRecipeMap().byType(SAM.ALTAR_RECIPE_TYPE.get()));
    }
}
