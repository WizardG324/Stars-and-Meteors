package com.wizardg.sam.menu;

import com.wizardg.sam.block.ModBlocks;
import com.wizardg.sam.SAM;
import com.wizardg.sam.block.entity.StarlightAltarBlockEntity;
import com.wizardg.sam.recipe.AltarRecipe;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class StarlightAltarMenu extends AbstractContainerMenu {
    public static final int OUTPUT = 9, INV_START = 10, HOTBAR_START = 37, INV_END = 46;
    public static final int START_BUTTON = 0;

    private final ContainerLevelAccess access;
    private final @Nullable StarlightAltarBlockEntity altar;
    // Server-side state mirrored to the screen
    private final DataSlot skyOpen = DataSlot.standalone();
    private final DataSlot charge = DataSlot.standalone();
    private final DataSlot status = DataSlot.standalone();
    private final DataSlot cost = DataSlot.standalone();
    private final DataSlot progress = DataSlot.standalone();
    private final DataSlot total = DataSlot.standalone();
    private final DataSlot canStart = DataSlot.standalone();
    private final DataSlot overcharge = DataSlot.standalone();
    private final DataSlot overchargeCap = DataSlot.standalone();
    private final DataSlot lenses = DataSlot.standalone();

    public StarlightAltarMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL, null);
    }

    public StarlightAltarMenu(int id, Inventory inventory, ContainerLevelAccess access, @Nullable StarlightAltarBlockEntity altar) {
        super(SAM.STARLIGHT_ALTAR_MENU.get(), id);

        this.access = access;
        this.altar = altar;
        Container items = altar != null ? altar.items : new SimpleContainer(10);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) addSlot(new Slot(items, row * 3 + col, 30 + col * 18, 74 + row * 18));
        }

        addSlot(new Slot(items, StarlightAltarBlockEntity.OUTPUT, 126, 92) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        addStandardInventorySlots(inventory, 8, 144);
        for (DataSlot slot : new DataSlot[]{skyOpen, charge, status, cost, progress, total, canStart, overcharge, overchargeCap, lenses})
            addDataSlot(slot);
    }

    public boolean skyOpen() {
        return skyOpen.get() == 1;
    }

    public int charge() {
        return charge.get();
    }

    public int overcharge() {
        return overcharge.get();
    }

    public int overchargeCap() {
        return overchargeCap.get();
    }

    public int lenses() {
        return lenses.get();
    }

    public int status() {
        return status.get();
    }

    public boolean canStart() {
        return canStart.get() == 1;
    }

    public int cost() {
        return cost.get();
    }

    public float progress() {
        return total.get() == 0 ? 0 : progress.get() / (float) total.get();
    }

    @Override
    public void broadcastChanges() {
        if (altar != null) {
            access.execute((level, pos) -> skyOpen.set(level.canSeeSky(pos.above()) ? 1 : 0));
            charge.set(altar.charge());
            status.set(altar.status());
            AltarRecipe recipe = altar.recipe();
            cost.set(recipe != null ? recipe.charge() : 0);
            progress.set(altar.progress());
            total.set(altar.total());
            canStart.set(altar.canStart() ? 1 : 0);
            overcharge.set(altar.overcharge());
            overchargeCap.set(altar.overchargeCap());
            lenses.set(altar.lenses());
        }
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return id == START_BUTTON && altar != null && altar.startInfusion();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index < INV_START) {
            if (!moveItemStackTo(stack, INV_START, INV_END, index == OUTPUT)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, OUTPUT, false)) {
            if (index < HOTBAR_START) {
                if (!moveItemStackTo(stack, HOTBAR_START, INV_END, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, INV_START, HOTBAR_START, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty())
            slot.setByPlayer(ItemStack.EMPTY);
        else
            slot.setChanged();

        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;

        slot.onTake(player, stack);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.STARLIGHT_ALTAR.get());
    }
}
