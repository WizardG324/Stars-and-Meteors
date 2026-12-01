package com.wizardg.sam.item;

import com.wizardg.sam.entity.MeteorSchedule;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;

// Points to the nearest landed meteorite in its holder's dimension
// Works by keeping a lodestone tracker on the stack, which the item model's compass dial follows
public class MeteorCompassItem extends Item {
    public MeteorCompassItem(Properties props) {
        super(props);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (!(owner instanceof ServerPlayer player)) return;

        LodestoneTracker target = MeteorSchedule.get(level.getServer()).nearest(level, player.blockPosition())
                .map(pos -> new LodestoneTracker(Optional.of(pos), false)).orElse(null);

        if (Objects.equals(stack.get(DataComponents.LODESTONE_TRACKER), target)) return;

        if (target == null)
            stack.remove(DataComponents.LODESTONE_TRACKER);
        else
            stack.set(DataComponents.LODESTONE_TRACKER, target);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("item.sam.meteor_compass.desc").withStyle(ChatFormatting.GRAY));
    }
}
