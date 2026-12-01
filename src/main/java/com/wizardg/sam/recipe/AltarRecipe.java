package com.wizardg.sam.recipe;

import com.wizardg.sam.SAM;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeType;

// A Starlight Altar infusion: the result, the charge drained from the altar, and the ticks it takes
// Shaped and shapeless recipes share the altar's recipe type
public interface AltarRecipe extends Recipe<CraftingInput> {
    ItemStackTemplate result();

    int charge();

    int ticks();

    @Override
    default ItemStack assemble(CraftingInput input) {
        return result().create();
    }

    @Override
    default boolean showNotification() {
        return false;
    }

    @Override
    default String group() {
        return "";
    }

    @Override
    default RecipeType<AltarRecipe> getType() {
        return SAM.ALTAR_RECIPE_TYPE.get();
    }

    // Not a crafting table recipe, nothing for the recipe book to place or show
    @Override
    default PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    // Kept out of the recipe book entirely, otherwise the recipe manager warns on every load that each one "can't be placed"
    @Override
    default boolean isSpecial() {
        return true;
    }

    @Override
    default RecipeBookCategory recipeBookCategory() {
        return SAM.ALTAR_BOOK_CATEGORY.get();
    }
}
