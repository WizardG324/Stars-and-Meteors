package com.wizardg.sam.item;

import com.wizardg.sam.SAM;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

// The meteorite pickaxe, axe, and shovel smelt what they break, but only blocks they are the right tool for
// Drops experience like a furnace, whenever the ability smelts something. Sneak-using one in the air toggles it (SAM.AUTO_SMELT, on by default)
@EventBusSubscriber(modid = SAM.MODID)
public class MeteoriteSmelting {
    private static boolean isTool(ItemStack stack) {
        return stack.is(ModItems.METEORITE_PICKAXE) || stack.is(ModItems.METEORITE_AXE) || stack.is(ModItems.METEORITE_SHOVEL);
    }

    private static boolean enabled(ItemStack stack) {
        return stack.getOrDefault(SAM.AUTO_SMELT, true);
    }

    @SubscribeEvent
    static void drops(BlockDropsEvent event) {
        ItemStack tool = event.getTool();
        if (!isTool(tool) || !enabled(tool) || !tool.isCorrectToolForDrops(event.getState())) return;

        ServerLevel level = event.getLevel();
        float xp = 0;

        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            SingleRecipeInput input = new SingleRecipeInput(stack);
            var recipe = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level);
            if (recipe.isEmpty()) continue;

            ItemStack result = recipe.get().value().assemble(input);
            result.setCount(Math.min(result.getCount() * stack.getCount(), result.getMaxStackSize()));
            xp += recipe.get().value().experience() * stack.getCount();
            drop.setItem(result);
        }

        // Fractions round up by chance, like a furnace
        int whole = (int) xp;
        if (level.getRandom().nextFloat() < xp - whole) whole++;
        event.setDroppedExperience(event.getDroppedExperience() + whole);
    }

    @SubscribeEvent
    static void toggle(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();

        // Only when aiming at nothing
        if (!isTool(stack) || !player.isSecondaryUseActive()
                || player.pick(player.blockInteractionRange(), 1.0f, false).getType() != HitResult.Type.MISS) return;

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (player.level().isClientSide()) return;

        boolean on = !enabled(stack);
        stack.set(SAM.AUTO_SMELT, on);
        player.sendOverlayMessage(status(on));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                on ? SoundEvents.FIRECHARGE_USE : SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5f, 1.2f);
    }

    @SubscribeEvent
    static void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!isTool(stack)) return;

        List<Component> lines = event.getToolTip();
        lines.add(1, status(enabled(stack)));
        lines.add(2, Component.translatable("item.sam.meteorite_tool.auto_smelt.desc").withStyle(ChatFormatting.DARK_GRAY));
    }

    private static Component status(boolean on) {
        return Component.translatable("item.sam.meteorite_tool.auto_smelt",
                Component.translatable("item.sam.meteorite_tool.auto_smelt." + (on ? "on" : "off"))
                        .withStyle(on ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY)).withStyle(ChatFormatting.GRAY);
    }
}
