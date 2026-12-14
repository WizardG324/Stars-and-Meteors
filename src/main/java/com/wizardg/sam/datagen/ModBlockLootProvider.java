package com.wizardg.sam.datagen;

import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import static com.wizardg.sam.item.ModItems.*;
import static com.wizardg.sam.block.ModBlocks.*;

public class ModBlockLootProvider extends BlockLootSubProvider {
    public ModBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropOther(SHOOTING_STAR.get(), SHOOTING_STAR_ITEM.get());
        add(METEORITE_ORE.get(), this::meteoriteOre);
        add(BLACKSTONE_METEORITE_ORE.get(), this::meteoriteOre);
        dropSelf(MANA_STONE.get());
        dropSelf(SMOOTH_MANA_STONE.get());
        dropSelf(MANA_STONE_BRICKS.get());
        dropSelf(MANA_STONE_PILLAR.get());
        dropSelf(DENSE_REFLECTING_LENS.get());
        dropSelf(STARLIGHT_ALTAR.get());
        dropSelf(SUNDIAL.get());
        dropSelf(STAR_CATCHER.get());
        dropSelf(MANA_DIRT.get());
        dropOther(MANA_FARMLAND.get(), MANA_DIRT.get());
        add(MOONLIT_FURNACE.get(), createNameableBlockEntityTable(MOONLIT_FURNACE.get()));
    }

    // Like a vanilla ore's drop (fortune, explosion decay) but always Raw Meteorite, even with silk touch
    private LootTable.Builder meteoriteOre(Block block) {
        HolderLookup.RegistryLookup<Enchantment> enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT);
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(applyExplosionDecay(block,
                LootItem.lootTableItem(RAW_METEORITE.get()).apply(ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE))))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return BLOCKS.getEntries().stream().<Block>map(Holder::value).toList();
    }
}
