package com.wizardg.sam.compat.jei;

import com.wizardg.sam.block.ModBlocks;
import com.wizardg.sam.SAM;
import com.wizardg.sam.block.StarlightAltarBlock;
import com.wizardg.sam.client.FluidBar;
import com.wizardg.sam.client.screen.SkyStyle;
import com.wizardg.sam.recipe.AltarRecipe;
import com.wizardg.sam.recipe.ShapedAltarRecipe;
import com.wizardg.sam.recipe.ShapelessAltarRecipe;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

// A Starlight Altar infusion drawn like the altar's own screen at dawn
public class AltarCategory extends AbstractRecipeCategory<RecipeHolder<AltarRecipe>> {
    public static final IRecipeHolderType<AltarRecipe> TYPE = IRecipeHolderType.create(SAM.ALTAR_RECIPE_TYPE.getId());
    private static final int WIDTH = 142, HEIGHT = 86;
    private static final int GRID_X = 6, GRID_Y = 6;
    private static final int ARROW_X = 66, ARROW_Y = 33;
    private static final int OUTPUT_X = 101, OUTPUT_Y = 25;
    private static final int BAR_X = 129, BAR_Y = 7, BAR_W = 6, BAR_H = 52;
    private static final int TEXT_Y = 65;
    private static final int OVERCHARGE_TEXT = 0xFFE08A20;

    public AltarCategory(IGuiHelper gui) {
        super(TYPE, ModBlocks.STARLIGHT_ALTAR.get().getName(), gui.createDrawableItemLike(ModBlocks.STARLIGHT_ALTAR.get()), WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<AltarRecipe> holder, IFocusGroup focuses) {
        AltarRecipe recipe = holder.value();

        if (recipe instanceof ShapedAltarRecipe shaped) {
            // The altar matches a smaller pattern anywhere, so it's shown centered
            int w = shaped.pattern().width(), h = shaped.pattern().height();
            int x0 = (3 - w) / 2, y0 = (3 - h) / 2;
            List<Optional<Ingredient>> ingredients = shaped.pattern().ingredients();

            for (int i = 0; i < ingredients.size(); i++) {
                int col = x0 + i % w, row = y0 + i / w;
                ingredients.get(i).ifPresent(ing -> builder.addInputSlot(GRID_X + 1 + col * 18, GRID_Y + 1 + row * 18).add(ing));
            }
        } else if (recipe instanceof ShapelessAltarRecipe shapeless) {
            List<Ingredient> ingredients = shapeless.ingredients();
            for (int i = 0; i < ingredients.size(); i++) {
                builder.addInputSlot(GRID_X + 1 + i % 3 * 18, GRID_Y + 1 + i / 3 * 18).add(ingredients.get(i));
            }

            builder.setShapeless(OUTPUT_X + 18, GRID_Y);
        }

        builder.addOutputSlot(OUTPUT_X, OUTPUT_Y).add(recipe.result());
    }

    @Override
    public void draw(RecipeHolder<AltarRecipe> holder, IRecipeSlotsView slots, GuiGraphicsExtractor g, double mouseX, double mouseY) {
        AltarRecipe recipe = holder.value();
        ClientLevel level = Minecraft.getInstance().level;
        float time = level == null ? 0 : level.getGameTime();

        // Always the altar's look at dawn (6 AM: half night, full dusk glow), whatever the time or GUI color config
        float night = SkyStyle.night(0);
        int body = SkyStyle.body(night, SkyStyle.dusk(0));

        SkyStyle.drawPanel(g, body, 0, 0, WIDTH, HEIGHT);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) SkyStyle.slot(g, GRID_X + col * 18, GRID_Y + row * 18, night);
        }

        SkyStyle.slot(g, OUTPUT_X - 1, OUTPUT_Y - 1, night);

        SkyStyle.arrow(g, ARROW_X, ARROW_Y, SkyStyle.mix(0xFF6B6B6B, 0xFF8890B8, night));
        int fillEnd = ARROW_X + Math.round(SkyStyle.ARROW_LENGTH * (time % recipe.ticks()) / recipe.ticks());
        g.enableScissor(ARROW_X, ARROW_Y - 6, fillEnd, ARROW_Y + 7);
        SkyStyle.arrow(g, ARROW_X, ARROW_Y, 0xFF8FD4FF);
        g.disableScissor();

        // Charge against the altar's 1000, overcharge against the most four lenses on a full moon could hold, as on the screen
        g.fill(BAR_X - 1, BAR_Y - 1, BAR_X + BAR_W + 1, BAR_Y + BAR_H + 1, 0xFF373737);
        g.fill(BAR_X, BAR_Y, BAR_X + BAR_W + 1, BAR_Y + BAR_H + 1, 0xFFFFFFFF);
        g.fill(BAR_X, BAR_Y, BAR_X + BAR_W, BAR_Y + BAR_H, SkyStyle.mix(0xFF8B8B8B, 0xFF3A3F66, night));
        int charge = Math.min(recipe.charge(), StarlightAltarBlock.MAX_CHARGE);
        int overcharge = recipe.charge() - charge;
        FluidBar.vertical(g, BAR_X, BAR_Y, BAR_W, BAR_H, charge / (float) StarlightAltarBlock.MAX_CHARGE, time, 0xFF9FFFD8, 0xFF4A6BD9);

        if (overcharge > 0) {
            FluidBar.vertical(g, BAR_X, BAR_Y, BAR_W, BAR_H, overcharge / (float) StarlightAltarBlock.MAX_OVERCHARGE, time + 37, 0xFFFFE680, 0xFFE08A20);
        }

        Font font = Minecraft.getInstance().font;
        int text = SkyStyle.labelColor(body);

        // Overcharge as a short gold "+N" after the charge, so the line fits the panel. Hovering also explains it (getTooltip)
        MutableComponent chargeLine = Component.translatable("sam.jei.altar.charge", charge);
        if (overcharge > 0) chargeLine.append(Component.literal(" +" + overcharge).withColor(OVERCHARGE_TEXT));

        g.text(font, chargeLine, GRID_X, TEXT_Y, text, false);
        String seconds = recipe.ticks() % 20 == 0 ? String.valueOf(recipe.ticks() / 20) : String.valueOf(recipe.ticks() / 20f);
        g.text(font, Component.translatable("sam.jei.altar.time", seconds), GRID_X, TEXT_Y + 10, text, false);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, RecipeHolder<AltarRecipe> holder, IRecipeSlotsView slots, double mouseX, double mouseY) {
        AltarRecipe recipe = holder.value();
        boolean onBar = mouseX >= BAR_X - 1 && mouseX < BAR_X + BAR_W + 1 && mouseY >= BAR_Y - 1 && mouseY < BAR_Y + BAR_H + 1;
        boolean onCharge = mouseX >= GRID_X && mouseX < WIDTH - 6 && mouseY >= TEXT_Y - 1 && mouseY < TEXT_Y + 9;
        if (!onBar && !onCharge) return;

        int charge = Math.min(recipe.charge(), StarlightAltarBlock.MAX_CHARGE);
        tooltip.add(Component.translatable("sam.jei.altar.charge", charge));

        if (recipe.charge() > charge) {
            tooltip.add(Component.translatable("sam.jei.altar.overcharge", recipe.charge() - charge).withColor(OVERCHARGE_TEXT));
        }
    }

    // The panel is its own frame
    @Override
    public boolean needsRecipeBorder() {
        return false;
    }
}
