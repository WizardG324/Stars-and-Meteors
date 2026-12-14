package com.wizardg.sam.compat.guideme;

import com.wizardg.sam.SAM;
import com.wizardg.sam.block.ModBlocks;
import com.wizardg.sam.block.StarlightAltarBlock;
import com.wizardg.sam.recipe.AltarRecipe;
import com.wizardg.sam.recipe.ShapedAltarRecipe;
import com.wizardg.sam.recipe.ShapelessAltarRecipe;
import guideme.compiler.tags.RecipeTypeMappingSupplier;
import guideme.document.DefaultStyles;
import guideme.document.block.LytBlock;
import guideme.document.block.LytParagraph;
import guideme.document.block.LytSlotGrid;
import guideme.document.block.recipes.LytStandardRecipeBox;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

// Lets GuideME draw altar infusions (<RecipeFor>, <Recipe>). Found through META-INF/services, so it only loads with GuideME
public class AltarRecipeMappings implements RecipeTypeMappingSupplier {
    @Override
    public void collect(RecipeTypeMappings mappings) {
        mappings.add(SAM.ALTAR_RECIPE_TYPE.get(), AltarRecipeMappings::box);
    }

    private static LytBlock box(RecipeHolder<AltarRecipe> holder) {
        AltarRecipe recipe = holder.value();
        LytSlotGrid grid = new LytSlotGrid(3, 3);

        if (recipe instanceof ShapedAltarRecipe shaped) {
            // The altar matches a smaller pattern anywhere, so it's shown centered (as in JEI)
            int w = shaped.pattern().width(), h = shaped.pattern().height();
            int x0 = (3 - w) / 2, y0 = (3 - h) / 2;

            List<Optional<Ingredient>> ingredients = shaped.pattern().ingredients();

            for (int i = 0; i < ingredients.size(); i++) grid.setIngredient(x0 + i % w, y0 + i / w, ingredients.get(i));
        } else if (recipe instanceof ShapelessAltarRecipe shapeless) {
            List<Ingredient> ingredients = shapeless.ingredients();
            for (int i = 0; i < ingredients.size(); i++) grid.setIngredient(i % 3, i / 3, ingredients.get(i));
        }

        int charge = Math.min(recipe.charge(), StarlightAltarBlock.MAX_CHARGE);
        int overcharge = recipe.charge() - charge;

        String seconds = recipe.ticks() % 20 == 0 ? String.valueOf(recipe.ticks() / 20) : String.valueOf(recipe.ticks() / 20f);
        String line = Component.translatable("sam.guide.altar.charge", charge).getString()
                + (overcharge > 0 ? " + " + Component.translatable("sam.guide.altar.overcharge", overcharge).getString() : "")
                + " \u00B7 " + Component.translatable("sam.guide.altar.time", seconds).getString();

        // The default body style is light text, unreadable on the recipe box's light panel
        LytParagraph info = LytParagraph.of(line);
        info.setStyle(DefaultStyles.CRAFTING_RECIPE_TYPE);

        return LytStandardRecipeBox.builder()
                .icon(ModBlocks.STARLIGHT_ALTAR.get())
                .title(ModBlocks.STARLIGHT_ALTAR.get().getName().getString())
                .input(grid)
                .output(recipe.result())
                .addBottom(info)
                .build(holder);
    }
}
