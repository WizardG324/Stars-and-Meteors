package com.wizardg.sam.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wizardg.sam.SAM;
import com.wizardg.sam.block.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;

// "sam:altar_infusion_shapeless": a list of 1-9 `ingredients`, placed anywhere in the grid, one item per ingredient
public record ShapelessAltarRecipe(List<Ingredient> ingredients, ItemStackTemplate result, int charge, int ticks) implements AltarRecipe {
    public static final MapCodec<ShapelessAltarRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(ShapelessAltarRecipe::ingredients),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(ShapelessAltarRecipe::result),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("charge").forGetter(ShapelessAltarRecipe::charge),
            ExtraCodecs.POSITIVE_INT.fieldOf("ticks").forGetter(ShapelessAltarRecipe::ticks)
    ).apply(i, ShapelessAltarRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ShapelessAltarRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), ShapelessAltarRecipe::ingredients,
            ItemStackTemplate.STREAM_CODEC, ShapelessAltarRecipe::result,
            ByteBufCodecs.VAR_INT, ShapelessAltarRecipe::charge,
            ByteBufCodecs.VAR_INT, ShapelessAltarRecipe::ticks,
            ShapelessAltarRecipe::new);

    public static final RecipeSerializer<ShapelessAltarRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    // Every item in the grid must be used by exactly one ingredient, in any arrangement
    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (input.ingredientCount() != ingredients.size()) return false;
        List<ItemStack> items = new ArrayList<>(input.ingredientCount());
        for (ItemStack stack : input.items()) {
            if (!stack.isEmpty()) items.add(stack);
        }
        return RecipeMatcher.findMatches(items, ingredients) != null;
    }

    @Override
    public List<RecipeDisplay> display() {
        return List.of(new ShapelessCraftingRecipeDisplay(ingredients.stream().map(Ingredient::display).toList(),
                new SlotDisplay.ItemStackSlotDisplay(result), new SlotDisplay.ItemSlotDisplay(ModBlocks.STARLIGHT_ALTAR.get().asItem())));
    }

    @Override
    public RecipeSerializer<ShapelessAltarRecipe> getSerializer() {
        return SAM.ALTAR_SHAPELESS_SERIALIZER.get();
    }
}
