package com.wizardg.sam.datagen;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

import static com.wizardg.sam.SAM.*;
import static com.wizardg.sam.item.ModItems.*;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput out, CompletableFuture<HolderLookup.Provider> lookup) {
        super(out, lookup, MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(METEORITE_TOOL_MATERIALS).add(METEORITE_INGOT.get());

        // Vanilla tool tags, so the tools take their enchantments
        tag(ItemTags.SWORDS).add(METEORITE_SWORD.get(), LASERBLADE.get());
        tag(ItemTags.PICKAXES).add(METEORITE_PICKAXE.get());
        tag(ItemTags.AXES).add(METEORITE_AXE.get());
        tag(ItemTags.SHOVELS).add(METEORITE_SHOVEL.get());
        tag(ItemTags.HOES).add(METEORITE_HOE.get());
        tag(ItemTags.HEAD_ARMOR).add(METEORITE_HELMET.get());
        tag(ItemTags.CHEST_ARMOR).add(METEORITE_CHESTPLATE.get());
        tag(ItemTags.LEG_ARMOR).add(METEORITE_LEGGINGS.get());
        tag(ItemTags.FOOT_ARMOR).add(METEORITE_BOOTS.get());
        tag(ItemTags.ARROWS).add(STAR_ARROW.get());
        tag(ItemTags.DURABILITY_ENCHANTABLE).add(STAR_FISHER.get());
        tag(ItemTags.FISHING_ENCHANTABLE).add(STAR_FISHER.get());
    }
}
