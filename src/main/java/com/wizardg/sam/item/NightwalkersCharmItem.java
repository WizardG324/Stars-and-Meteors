package com.wizardg.sam.item;

import com.wizardg.sam.SAM;
import com.wizardg.sam.SkyEvents;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

// Necklace curio: phantoms can't target or hurt the wearer, and it gives a speed boost that doubles during star time
@EventBusSubscriber(modid = SAM.MODID)
public class NightwalkersCharmItem extends Item implements ICurioItem {
    public static final double DAY_SPEED = 0.1;
    public static final double NIGHT_SPEED = 0.2;
    private static final Identifier SPEED_ID = Identifier.fromNamespaceAndPath(SAM.MODID, "nightwalkers_charm_speed");

    public NightwalkersCharmItem(Properties props) {
        super(props);
    }

    @Override
    public void curioTick(SlotContext slot, ItemStack stack) {
        LivingEntity entity = slot.entity();
        if (entity.level().isClientSide()) return;

        AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        double boost = SkyEvents.isStarTime(entity.level()) ? NIGHT_SPEED : DAY_SPEED;
        AttributeModifier current = speed == null ? null : speed.getModifier(SPEED_ID);

        if (speed != null && (current == null || current.amount() != boost)) {
            speed.removeModifier(SPEED_ID);
            speed.addTransientModifier(new AttributeModifier(SPEED_ID, boost, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }

        // Phantoms that locked on before the charm was put on let go
        if (entity.level().getGameTime() % 20 == 0) {
            for (Phantom phantom : entity.level().getEntitiesOfClass(Phantom.class, entity.getBoundingBox().inflate(64))) {
                if (phantom.getTarget() == entity) phantom.setTarget(null);
            }
        }
    }

    @Override
    public void onUnequip(SlotContext slot, ItemStack newStack, ItemStack stack) {
        AttributeInstance speed = slot.entity().getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(SPEED_ID);
    }

    @SubscribeEvent
    static void ignoreWearer(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Phantom && wearing(event.getNewAboutToBeSetTarget())) event.setCanceled(true);
    }

    @SubscribeEvent
    static void blockPhantomDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Phantom && wearing(event.getEntity())) event.setCanceled(true);
    }

    private static boolean wearing(LivingEntity entity) {
        return entity instanceof Player player && CuriosApi.getCuriosInventory(player)
                .flatMap(inv -> inv.findFirstCurio(ModItems.NIGHTWALKERS_CHARM.get())).isPresent();
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("item.sam.nightwalkers_charm.phantoms").withStyle(ChatFormatting.AQUA));
        builder.accept(Component.translatable("item.sam.nightwalkers_charm.speed", Math.round(DAY_SPEED * 100), Math.round(NIGHT_SPEED * 100))
                .withStyle(ChatFormatting.AQUA));
    }
}
