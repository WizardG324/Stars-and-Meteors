package com.wizardg.sam.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wizardg.sam.SAM;
import com.wizardg.sam.block.ModBlocks;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

// "sam:altar_infusion": a shaped `key` + `pattern` like a crafting table recipe. Smaller patterns match anywhere
public record ShapedAltarRecipe(ShapedRecipePattern pattern, ItemStackTemplate result, int charge, int ticks) implements AltarRecipe {
    public static final MapCodec<ShapedAltarRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            ShapedRecipePattern.MAP_CODEC.forGetter(ShapedAltarRecipe::pattern),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(ShapedAltarRecipe::result),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("charge").forGetter(ShapedAltarRecipe::charge),
            ExtraCodecs.POSITIVE_INT.fieldOf("ticks").forGetter(ShapedAltarRecipe::ticks)
    ).apply(i, ShapedAltarRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ShapedAltarRecipe> STREAM_CODEC = StreamCodec.composite(
            ShapedRecipePattern.STREAM_CODEC, ShapedAltarRecipe::pattern,
            ItemStackTemplate.STREAM_CODEC, ShapedAltarRecipe::result,
            ByteBufCodecs.VAR_INT, ShapedAltarRecipe::charge,
            ByteBufCodecs.VAR_INT, ShapedAltarRecipe::ticks,
            ShapedAltarRecipe::new);

    public static final RecipeSerializer<ShapedAltarRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return pattern.matches(input);
    }

    // GuideME (and anything else reading recipe displays) finds a recipe's output through this
    @Override
    public List<RecipeDisplay> display() {
        return List.of(new ShapedCraftingRecipeDisplay(pattern.width(), pattern.height(),
                pattern.ingredients().stream().map(e -> e.map(Ingredient::display).orElse(SlotDisplay.Empty.INSTANCE)).toList(),
                new SlotDisplay.ItemStackSlotDisplay(result), new SlotDisplay.ItemSlotDisplay(ModBlocks.STARLIGHT_ALTAR.get().asItem())));
    }

    @Override
    public RecipeSerializer<ShapedAltarRecipe> getSerializer() {
        return SAM.ALTAR_RECIPE_SERIALIZER.get();
    }
}
