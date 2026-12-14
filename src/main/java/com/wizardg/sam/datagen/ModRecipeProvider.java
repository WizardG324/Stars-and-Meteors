package com.wizardg.sam.datagen;

import com.wizardg.sam.SAM;
import com.wizardg.sam.recipe.AltarRecipe;
import com.wizardg.sam.recipe.ShapedAltarRecipe;
import com.wizardg.sam.recipe.ShapelessAltarRecipe;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.ItemLike;

import static com.wizardg.sam.SAM.*;
import static com.wizardg.sam.item.ModItems.*;
import static com.wizardg.sam.block.ModBlocks.*;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    // Smithing table: meteorite template + diamond piece + meteorite ingot
    private void meteoriteSmithing(Item base, RecipeCategory category, Item result) {
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(METEORITE_UPGRADE_SMITHING_TEMPLATE.get()), Ingredient.of(base),
                        Ingredient.of(METEORITE_INGOT.get()), category, result)
                .unlocks("has_meteorite_ingot", has(METEORITE_INGOT.get()))
                .save(output, MODID + ":" + getItemName(result) + "_smithing");
    }

    private void template(String id, ItemLike top, ItemLike center, int count) {
        shaped(RecipeCategory.MISC, METEORITE_UPGRADE_SMITHING_TEMPLATE.get(), count)
                .pattern("TTT")
                .pattern("TCT")
                .pattern("MBM")
                .define('T', top)
                .define('C', center)
                .define('M', METEORITE_INGOT.get())
                .define('B', Items.BLACKSTONE)
                .unlockedBy("has_meteorite_ingot", has(METEORITE_INGOT.get()))
                .save(output, MODID + ":" + id);
    }

    @Override
    protected void buildRecipes() {
        shaped(RecipeCategory.DECORATIONS, STARLIGHT_ALTAR.get())
                .pattern(" S ")
                .pattern("IBI")
                .pattern("BBB")
                .define('S', SHOOTING_STAR_ITEM.get())
                .define('I', Items.IRON_INGOT)
                .define('B', Items.STONE_BRICKS)
                .unlockedBy("has_shooting_star", has(SHOOTING_STAR_ITEM.get()))
                .save(output);

        shaped(RecipeCategory.BUILDING_BLOCKS, MANA_STONE_BRICKS.get(), 4)
                .pattern("SS")
                .pattern("SS")
                .define('S', MANA_STONE.get())
                .unlockedBy("has_mana_stone", has(MANA_STONE.get()))
                .save(output);
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(MANA_STONE.get()), RecipeCategory.BUILDING_BLOCKS, MANA_STONE_BRICKS.get(), 1)
                .unlockedBy("has_mana_stone", has(MANA_STONE.get()))
                .save(output, MODID + ":mana_stone_bricks_from_mana_stone_stonecutting");

        shaped(RecipeCategory.BUILDING_BLOCKS, MANA_STONE_PILLAR.get(), 2)
                .pattern("B")
                .pattern("B")
                .define('B', MANA_STONE_BRICKS.get())
                .unlockedBy("has_mana_stone_bricks", has(MANA_STONE_BRICKS.get()))
                .save(output);
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(MANA_STONE.get(), MANA_STONE_BRICKS.get()), RecipeCategory.BUILDING_BLOCKS, MANA_STONE_PILLAR.get(), 1)
                .unlockedBy("has_mana_stone", has(MANA_STONE.get()))
                .save(output, MODID + ":mana_stone_pillar_stonecutting");

        // Like stone to smooth stone: furnace only
        oreSmelting(List.of(MANA_STONE.get()), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS,
                SMOOTH_MANA_STONE.get(), 0.1f, 200, "smooth_mana_stone");

        oreBlasting(List.of(UNFIRED_REFLECTION_LENS.get()), RecipeCategory.MISC, CookingBookCategory.MISC,
                DENSE_REFLECTING_LENS_ITEM.get(), 1.0f, 200, "dense_reflecting_lens");

        template("meteorite_upgrade_smithing_template_from_netherite", Items.NETHERITE_INGOT, Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, 1);
        template("meteorite_upgrade_smithing_template_duplication", METEORITE_INGOT.get(), METEORITE_UPGRADE_SMITHING_TEMPLATE.get(), 2);
        meteoriteSmithing(Items.DIAMOND_SWORD, RecipeCategory.COMBAT, METEORITE_SWORD.get());
        meteoriteSmithing(Items.DIAMOND_PICKAXE, RecipeCategory.TOOLS, METEORITE_PICKAXE.get());
        meteoriteSmithing(Items.DIAMOND_AXE, RecipeCategory.TOOLS, METEORITE_AXE.get());
        meteoriteSmithing(Items.DIAMOND_SHOVEL, RecipeCategory.TOOLS, METEORITE_SHOVEL.get());
        meteoriteSmithing(Items.DIAMOND_HOE, RecipeCategory.TOOLS, METEORITE_HOE.get());
        meteoriteSmithing(Items.DIAMOND_HELMET, RecipeCategory.COMBAT, METEORITE_HELMET.get());
        meteoriteSmithing(Items.DIAMOND_CHESTPLATE, RecipeCategory.COMBAT, METEORITE_CHESTPLATE.get());
        meteoriteSmithing(Items.DIAMOND_LEGGINGS, RecipeCategory.COMBAT, METEORITE_LEGGINGS.get());
        meteoriteSmithing(Items.DIAMOND_BOOTS, RecipeCategory.COMBAT, METEORITE_BOOTS.get());

        // Blast furnace only, 10s
        oreBlasting(List.of(RAW_METEORITE.get()), RecipeCategory.MISC, CookingBookCategory.MISC,
                METEORITE_INGOT.get(), 1.0f, 200, "meteorite_ingot");

        // Shaped: altar(key, result, charge, ticks, pattern...);
        // Shapeless: altarShapeless(List.of(items...), result, charge, ticks). Either takes an optional leading id
        altar(Map.of('S', SHOOTING_STAR_ITEM.get(), 'L', Items.LAPIS_LAZULI), MANA_STAR.get(), 150, 40, "LSL", "SSS", "LSL");
        altar(Map.of('M', MANA_STAR.get()), COMPRESSED_MANA_STAR.get(), 500, 200, "MMM", "MMM", "MMM");
        altar(Map.of('M', MANA_STAR.get(), 'C', COMPRESSED_MANA_STAR.get()), SUPERIOR_MANA_STAR.get(), 1000, 200, "CCC", "CMC", "CCC");
        altar(Map.of('G', Items.GOLD_INGOT, 'M', MANA_STAR.get(), 'S', Items.SMOOTH_STONE), SUNDIAL.get(), 800, 400, " G ", "SMS", "SSS");
        altar(Map.of('G', Items.GOLD_INGOT, 'S', SHOOTING_STAR_ITEM.get(), 'M', MANA_STAR.get(), 'B', MANA_STONE_BRICKS.get()), STAR_CATCHER.get(), 400, 160,
                "G G", "SMS", "BBB");
        altar(Map.of('M', MANA_STAR.get(), 'D', Items.DIRT), MANA_DIRT.get(), 100, 40, " M ", "MDM", " M ");
        altar(Map.of('B', MANA_STONE_BRICKS.get(), 'M', MANA_STAR.get(), 'F', Items.FURNACE), MOONLIT_FURNACE.get(), 300, 120, "BMB", "BFB", "BBB");
        altar(Map.of('M', MANA_STAR.get(), 'A', Items.APPLE, 'G', Items.GOLDEN_APPLE), MANA_APPLE.get(), 200, 80, "MAM", "AGA", "MAM");
        altar(Map.of('C', COMPRESSED_MANA_STAR.get(), 'A', MANA_APPLE.get()), GREATER_MANA_APPLE.get(), 500, 160, "CCC", "CAC", "CCC");
        altar(Map.of('C', COMPRESSED_MANA_STAR.get(), 'S', SUPERIOR_MANA_STAR.get(), 'A', GREATER_MANA_APPLE.get()), SUPERIOR_MANA_APPLE.get(), 1000, 240,
                "CSC", "SAS", "CSC");
        altar(Map.of('M', MANA_STAR.get(), 'G', Items.GLASS), MANA_VIAL.get(), 100, 60, "GMG", "MGM");
        altar(Map.of('M', MANA_STAR.get(), 'G', Items.GLASS, 'A', MANA_APPLE), MANA_POTION.get(), 250, 80, "GMG", "GAG", "MGM");
        altar(Map.of('C', COMPRESSED_MANA_STAR.get(), 'G', Items.GLASS), GREATER_MANA_POTION.get(), 400, 120, "G G", "GCG", "CGC");

        altar("mana_stone", Map.of('S', Items.STONE, 'M', MANA_STAR.get()), new ItemStackTemplate(MANA_STONE.get().asItem(), 8), 50, 10,
                "SSS", "SMS", "SSS");
        // 1400: a full altar's 1000 charge plus 400 overcharge
        altar(Map.of('B', Items.BLACKSTONE, 'C', COMPRESSED_MANA_STAR.get(), 'N', Items.NETHERITE_INGOT), METEOR_TABLET.get(), 1400, 400,
                "BCB", "CNC", "BCB");
        altar(Map.of('S', SHOOTING_STAR_ITEM.get(), 'C', Items.COMPASS), METEOR_COMPASS.get(), 300, 140, " S ", "SCS", " S ");
        altar(Map.of('D', Items.DIAMOND, 'C', COMPRESSED_MANA_STAR.get(), 'P', Items.GLASS_PANE), UNFIRED_REFLECTION_LENS.get(), 800, 400,
                "DCD", "CPC", "DCD");

        altarShapeless("mana_vial_shapeless", List.of(MANA_STAR.get(), Items.GLASS_BOTTLE), MANA_VIAL.get(), 60, 30);
        altarShapeless("mana_potion_shapeless", List.of(MANA_STAR.get(), Items.GLASS_BOTTLE, MANA_APPLE.get()), MANA_POTION.get(), 100, 55);
        altarShapeless("greater_mana_potion_shapeless", List.of(COMPRESSED_MANA_STAR.get(), Items.GLASS_BOTTLE), GREATER_MANA_POTION.get(), 250, 80);

        altar(Map.of('L', Items.LEATHER, 'X', Items.LAPIS_LAZULI, 'M', MANA_STAR.get()), MANA_BAND.get(), 400, 120,
                " LM", "LXL", " L ");
        altar(Map.of('G', Items.GOLD_INGOT, 'C', COMPRESSED_MANA_STAR.get(), 'B', MANA_BAND.get()), GREATER_MANA_BAND.get(), 600, 200,
                "GCG", "CBC", "GCG");
        altar(Map.of('I', Items.IRON_INGOT, 'C', COMPRESSED_MANA_STAR.get(), 'S', Items.SHIELD, 'M', MANA_STAR.get()), MANA_SHIELD.get(), 650, 200,
                "ICI", "ISI", "MIM");
        altar(Map.of('P', Items.PHANTOM_MEMBRANE, 'M', MANA_STAR.get(), 'F', Items.FEATHER), NIGHTWALKERS_CHARM.get(), 400, 120,
                "PMP", "MFM", "PMP");
        altar(Map.of('P', Items.PHANTOM_MEMBRANE, 'S', SUPERIOR_MANA_STAR.get(), 'N', Items.NETHER_STAR), COMET_RIDER.get(), 1600, 240,
                "PSP", "SNS", "PSP");
        altar("star_arrow", Map.of('A', Items.ARROW, 'S', SHOOTING_STAR_ITEM.get()), new ItemStackTemplate(STAR_ARROW.get(), 8), 100, 40,
                "AAA", "ASA", "AAA");
        altar(Map.of('I', Items.IRON_INGOT, 'L', Items.LAPIS_LAZULI, 'S', Items.STRING, 'X', MANA_STAR.get()), STAR_FISHER.get(), 600, 200,
                "  I", " IS", "L X");
        altar(Map.of('M', METEORITE_SWORD.get(), 'S', SUPERIOR_MANA_STAR.get()), LASERBLADE.get(), 1100, 300,
                "S", "S", "M");
        // Diagonal staff: mana star at the top-right, iron plating either side of the upper stick
        altar(Map.of('S', MANA_STAR.get(), 'P', Items.IRON_INGOT, '|', Items.STICK), MANA_STAFF.get(), 300, 100,
                " PS", " |P", "|  ");
        altar(Map.of('M', MANA_STAR.get(), 'I', Items.IRON_INGOT, 'S', Items.STICK), MANA_BLASTER_MK1.get(), 300, 100,
                "M  ", "III", "S  ");
        altar(Map.of('C', COMPRESSED_MANA_STAR.get(), 'B', MANA_BLASTER_MK1.get(), 'I', METEORITE_INGOT.get()), MANA_BLASTER_MK2.get(), 600, 200,
                "C  ", "BII", "I  ");
    }

    // Saved as altar/<id>.json. The id defaults to the result's name, so pass one to give the same result another recipe
    private void altar(Map<Character, ItemLike> key, ItemLike result, int charge, int ticks, String... pattern) {
        altar(getItemName(result), key, result, charge, ticks, pattern);
    }

    private void altar(String id, Map<Character, ItemLike> key, ItemLike result, int charge, int ticks, String... pattern) {
        altar(id, key, new ItemStackTemplate(result.asItem()), charge, ticks, pattern);
    }

    // For results of more than one item: new ItemStackTemplate(item, count)
    private void altar(String id, Map<Character, ItemLike> key, ItemStackTemplate result, int charge, int ticks, String... pattern) {
        Map<Character, Ingredient> ingredients = new HashMap<>();
        key.forEach((c, item) -> ingredients.put(c, Ingredient.of(item)));
        saveAltar(id, new ShapedAltarRecipe(ShapedRecipePattern.of(ingredients, pattern), result, charge, ticks));
    }

    private void altarShapeless(String id, List<ItemLike> ingredients, ItemLike result, int charge, int ticks) {
        saveAltar(id, new ShapelessAltarRecipe(ingredients.stream().map(Ingredient::of).toList(),
                new ItemStackTemplate(result.asItem()), charge, ticks));
    }

    private void saveAltar(String id, AltarRecipe recipe) {
        output.accept(ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(MODID, "altar/" + id)), recipe, null);
    }

    // Vanilla's version saves under the minecraft namespace
    @Override
    protected <T extends AbstractCookingRecipe> void oreCooking(AbstractCookingRecipe.Factory<T> factory, List<ItemLike> smeltables,
            RecipeCategory craftingCategory, CookingBookCategory cookingCategory, ItemLike result, float experience, int cookingTime, String group, String fromDesc) {
        for (var item : smeltables) {
            SimpleCookingRecipeBuilder.generic(Ingredient.of(item),
                            craftingCategory, cookingCategory, result, experience, cookingTime, factory)
                    .group(group)
                    .unlockedBy(getHasName(item), has(item))
                    .save(output, MODID + ":" + getItemName(result) + fromDesc + "_" + getItemName(item));
        }
    }

    static class Runner extends RecipeProvider.Runner {
        Runner(PackOutput out, CompletableFuture<HolderLookup.Provider> lookup) {
            super(out, lookup);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return MODID + " recipes";
        }
    }
}
