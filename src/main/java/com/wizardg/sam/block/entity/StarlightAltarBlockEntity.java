package com.wizardg.sam.block.entity;

import com.wizardg.sam.block.ModBlocks;
import com.wizardg.sam.SAM;
import com.wizardg.sam.block.StarlightAltarBlock;
import com.wizardg.sam.recipe.AltarRecipe;
import com.wizardg.sam.recipe.ShapelessAltarRecipe;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class StarlightAltarBlockEntity extends BlockEntity {
    public static final int GRID = 9, OUTPUT = 9;
    public static final int STATUS_NONE = 0, STATUS_READY = 1, STATUS_NEEDS_CHARGE = 2, STATUS_INFUSING = 3, STATUS_OUTPUT_FULL = 4, STATUS_COMPLETE = 5,
            STATUS_FAILED = 6, STATUS_INTERRUPTED = 7;

    // How long "Complete!", "Infusion failed!", or "Interrupted!" shows after an infusion ends
    private static final int COMPLETE_TICKS = 40;

    public final SimpleContainer items = new SimpleContainer(10) {
        @Override
        public void setChanged() {
            super.setChanged();
            recipeCheckedAt = Long.MIN_VALUE;
            StarlightAltarBlockEntity.this.setChanged();
        }
    };

    private int charge;
    private int overcharge;

    // Refreshed every second by the block's ticker, for the menu
    private int lenses, overchargeCap;

    // The result being infused; the ingredients stay in the grid until it finishes
    private ItemStack infusing = ItemStack.EMPTY;
    private int progress;
    private int total;
    private int cost;
    private long completedAt = -1;

    // How the last infusion ended: STATUS_COMPLETE, STATUS_FAILED or STATUS_INTERRUPTED
    private int ended;
    private @Nullable AltarRecipe cachedRecipe;
    private long recipeCheckedAt = Long.MIN_VALUE;

    public StarlightAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.STARLIGHT_ALTAR_BE.get(), pos, state);
    }

    public int charge() {
        return charge;
    }

    public int overcharge() {
        return overcharge;
    }

    public int lenses() {
        return lenses;
    }

    public int overchargeCap() {
        return overchargeCap;
    }

    public void setLenses(int lenses) {
        this.lenses = lenses;
    }

    public void setOverchargeCap(int cap) {
        this.overchargeCap = cap;
    }

    public void addOvercharge(int amount) {
        int next = Math.clamp(overcharge + amount, 0, StarlightAltarBlock.MAX_OVERCHARGE);

        if (next != overcharge) {
            overcharge = next;
            setChanged();
        }
    }

    public int progress() {
        return progress;
    }

    public int total() {
        return total;
    }

    public void addCharge(int amount) {
        int next = Math.clamp(charge + amount, 0, StarlightAltarBlock.MAX_CHARGE);

        if (next != charge) {
            charge = next;
            setChanged();
        }
    }

    private List<ItemStack> grid() {
        return items.getItems().subList(0, GRID);
    }

    // Server only since recipes live in the server's recipe manager. Smaller patterns match anywhere, so trim the grid first
    // When several recipes match, shaped ones win over shapeless ones.
    // The ticker and an open menu each ask several times a tick, so the answer is kept until the grid changes or the tick ends
    public @Nullable AltarRecipe recipe() {
        if (!(level instanceof ServerLevel server)) return null;
        if (recipeCheckedAt == server.getGameTime()) return cachedRecipe;

        CraftingInput input = CraftingInput.ofPositioned(3, 3, grid()).input();
        cachedRecipe = server.recipeAccess().recipeMap().getRecipesFor(SAM.ALTAR_RECIPE_TYPE.get(), input, server)
                .map(RecipeHolder::value)
                .min(Comparator.comparing(recipe -> recipe instanceof ShapelessAltarRecipe))
                .orElse(null);
        recipeCheckedAt = server.getGameTime();

        return cachedRecipe;
    }

    // What the status line shows: how the last infusion ended briefly overrides everything except an active infusion
    public int status() {
        int craft = craftStatus();
        if (craft != STATUS_INFUSING && completedAt >= 0 && level != null && level.getGameTime() - completedAt < COMPLETE_TICKS) {
            return ended;
        }

        return craft;
    }

    public boolean canStart() {
        return craftStatus() == STATUS_READY;
    }

    private int craftStatus() {
        if (!infusing.isEmpty()) return STATUS_INFUSING;

        AltarRecipe recipe = recipe();
        if (recipe == null) return STATUS_NONE;

        // Overcharge counts toward the cost (and is spent first)
        if (charge + overcharge < recipe.charge()) return STATUS_NEEDS_CHARGE;
        if (!fitsOutput(recipe.result().create())) return STATUS_OUTPUT_FULL;

        return STATUS_READY;
    }

    private boolean fitsOutput(ItemStack result) {
        ItemStack out = items.getItem(OUTPUT);
        return out.isEmpty() || ItemStack.isSameItemSameComponents(out, result) && out.getCount() + result.getCount() <= out.getMaxStackSize();
    }

    // Nothing is taken yet: the grid must keep matching the recipe until the infusion finishes
    public boolean startInfusion() {
        if (!canStart()) return false;

        AltarRecipe recipe = recipe();
        infusing = recipe.result().create();
        progress = 0;
        total = Math.max(1, recipe.ticks());
        cost = recipe.charge();
        setChanged();
        if (level instanceof ServerLevel server) {
            server.playSound(null, worldPosition, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0f, 1.4f);
        }

        return true;
    }

    public void serverTick(ServerLevel level) {
        if (infusing.isEmpty()) return;

        // Ingredients taken out or changed, or something put in the output so the result won't fit
        AltarRecipe recipe = recipe();
        if (recipe == null || !ItemStack.isSameItemSameComponents(recipe.result().create(), infusing) || !fitsOutput(infusing)) {
            end(level, STATUS_INTERRUPTED);
            return;
        }

        int step = cost * (progress + 1) / total - cost * progress / total;
        if (charge + overcharge < step) {
            end(level, STATUS_FAILED);
            return;
        }

        int fromOver = Math.min(overcharge, step);
        addOvercharge(-fromOver);
        addCharge(fromOver - step);
        progress++;
        if (level.getGameTime() % 5 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5,
                    2, 0.15, 0.1, 0.15, 0.01);
        }

        if (progress < total) {
            setChanged();
            return;
        }

        for (int i = 0; i < GRID; i++) items.removeItem(i, 1);

        ItemStack out = items.getItem(OUTPUT);
        if (out.isEmpty())
            items.setItem(OUTPUT, infusing);
        else
            out.grow(infusing.getCount());

        end(level, STATUS_COMPLETE);
        level.sendParticles(ParticleTypes.END_ROD, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5,
                40, 0.3, 0.6, 0.3, 0.05);
        level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0f, 1.5f);
    }

    private void end(ServerLevel level, int how) {
        infusing = ItemStack.EMPTY;
        progress = 0;
        total = 0;
        cost = 0;
        completedAt = level.getGameTime();
        ended = how;
        setChanged();
        if (how == STATUS_COMPLETE) return;
        level.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5,
                20, 0.25, 0.2, 0.25, 0.02);
        level.playSound(null, worldPosition, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.0f, 0.8f);
        level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.2f);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) {
            Containers.dropContents(level, pos, items);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Charge", charge);
        output.putInt("Overcharge", overcharge);
        ContainerHelper.saveAllItems(output, items.getItems());
        if (!infusing.isEmpty()) output.store("Infusing", ItemStack.CODEC, infusing);
        output.putInt("Progress", progress);
        output.putInt("Total", total);
        output.putInt("Cost", cost);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        charge = input.getIntOr("Charge", 0);
        overcharge = input.getIntOr("Overcharge", 0);
        ContainerHelper.loadAllItems(input, items.getItems());
        infusing = input.read("Infusing", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        progress = input.getIntOr("Progress", 0);
        total = input.getIntOr("Total", 0);
        cost = input.getIntOr("Cost", 0);
    }
}
