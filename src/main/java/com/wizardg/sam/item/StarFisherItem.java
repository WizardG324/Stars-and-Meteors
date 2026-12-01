package com.wizardg.sam.item;

import com.wizardg.sam.SAM;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;

// A fishing rod with built-in Luck of the Sea I and Lure I (stacking with its enchantments) that rolls the fishing loot table once more per catch
@EventBusSubscriber(modid = SAM.MODID)
public class StarFisherItem extends FishingRodItem {
    private static final int LUCK = 1;
    // Lure I takes 5 seconds off the wait
    private static final int LURE_TICKS = 5 * 20;

    public StarFisherItem(Properties props) {
        super(props);
    }

    private static int luck(ServerLevel level, ItemStack rod, Player player) {
        return EnchantmentHelper.getFishingLuckBonus(level, rod, player) + LUCK;
    }

    // Vanilla's cast, with the bonuses added to the hook
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player.fishing != null) return super.use(level, player, hand);

        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.NEUTRAL,
                0.5f, 0.4f / (level.getRandom().nextFloat() * 0.4f + 0.8f));

        if (level instanceof ServerLevel server) {
            int lure = (int) (EnchantmentHelper.getFishingTimeReduction(server, stack, player) * 20) + LURE_TICKS;
            Projectile.spawnProjectile(new FishingHook(player, level, luck(server, stack, player), lure), server, stack);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        stack.causeUseVibration(player, GameEvent.ITEM_INTERACT_START);
        return InteractionResult.SUCCESS;
    }

    // The event's drop list is a copy, so the extra roll is spawned here the way FishingHook.retrieve spawns its own
    @SubscribeEvent
    static void bonusRoll(ItemFishedEvent event) {
        Player player = event.getEntity();
        FishingHook hook = event.getHookEntity();
        ItemStack rod = player.getMainHandItem().getItem() instanceof FishingRodItem ? player.getMainHandItem() : player.getOffhandItem();
        if (!(rod.getItem() instanceof StarFisherItem) || !(hook.level() instanceof ServerLevel level)) return;

        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, hook.position())
                .withParameter(LootContextParams.TOOL, rod)
                .withParameter(LootContextParams.THIS_ENTITY, hook)
                .withParameter(LootContextParams.ATTACKING_ENTITY, player)
                .withLuck(luck(level, rod, player) + player.getLuck())
                .create(LootContextParamSets.FISHING);

        for (ItemStack stack : level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING).getRandomItems(params)) {
            ItemEntity item = new ItemEntity(level, hook.getX(), hook.getY(), hook.getZ(), stack);
            double dx = player.getX() - hook.getX(), dy = player.getY() - hook.getY(), dz = player.getZ() - hook.getZ();
            item.setDeltaMovement(dx * 0.1, dy * 0.1 + Math.sqrt(Math.sqrt(dx * dx + dy * dy + dz * dz)) * 0.08, dz * 0.1);
            level.addFreshEntity(item);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("item.sam.star_fisher.grants").withStyle(ChatFormatting.GRAY));

        for (String line : new String[]{"luck", "lure", "loot"}) {
            builder.accept(Component.translatable("item.sam.star_fisher." + line).withStyle(ChatFormatting.BLUE));
        }
    }
}
