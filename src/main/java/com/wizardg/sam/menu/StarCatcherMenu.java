package com.wizardg.sam.menu;

import com.wizardg.sam.SAM;
import com.wizardg.sam.block.ModBlocks;
import com.wizardg.sam.item.ModItems;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

public class StarCatcherMenu extends AbstractContainerMenu {
    private static final int INV_START = 1, HOTBAR_START = 28, INV_END = 37;

    private final ContainerLevelAccess access;

    public StarCatcherMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL, new ItemStacksResourceHandler(1));
    }

    public StarCatcherMenu(int id, Inventory inventory, ContainerLevelAccess access, ItemStacksResourceHandler stars) {
        super(SAM.STAR_CATCHER_MENU.get(), id);
        this.access = access;

        // The client copy is a plain handler, so the slot repeats the stars-only rule itself
        addSlot(new ResourceHandlerSlot(stars, stars::set, 0, 80, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.SHOOTING_STAR_ITEM.get());
            }
        });
        addStandardInventorySlots(inventory, 8, 84);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index < INV_START) {
            if (!moveItemStackTo(stack, INV_START, INV_END, true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, INV_START, false)) {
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
        return stillValid(access, player, ModBlocks.STAR_CATCHER.get());
    }
}
