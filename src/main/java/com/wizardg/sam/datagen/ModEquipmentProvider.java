package com.wizardg.sam.datagen;

import java.util.function.BiConsumer;
import net.minecraft.client.data.models.EquipmentAssetProvider;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;

import static com.wizardg.sam.SAM.*;
import static com.wizardg.sam.item.ModItems.*;

// The armors texture when worn are at: textures/entity/equipment/
public class ModEquipmentProvider extends EquipmentAssetProvider {
    public ModEquipmentProvider(PackOutput out) {
        super(out);
    }

    @Override
    protected void registerModels(BiConsumer<ResourceKey<EquipmentAsset>, EquipmentClientInfo> output) {
        output.accept(METEORITE_EQUIPMENT, EquipmentClientInfo.builder().addHumanoidLayers(Identifier.fromNamespaceAndPath(MODID, "meteorite")).build());
    }
}
