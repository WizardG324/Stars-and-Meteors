package com.wizardg.sam.item;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.wizardg.sam.SAM.MODID;
import static com.wizardg.sam.block.ModBlocks.*;

// Registration order is the creative tab's order
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    private ModItems() {}

    public static final DeferredItem<Item> SHOOTING_STAR_ITEM = ITEMS.registerSimpleItem("shooting_star", p -> p.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> MANA_STAR = ITEMS.registerSimpleItem("mana_star", p -> p.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> COMPRESSED_MANA_STAR = ITEMS.registerSimpleItem("compressed_mana_star", p -> p.rarity(Rarity.RARE));
    public static final DeferredItem<Item> SUPERIOR_MANA_STAR = ITEMS.registerSimpleItem("superior_mana_star", p -> p.rarity(Rarity.EPIC));
    public static final DeferredItem<BlockItem> DENSE_REFLECTING_LENS_ITEM = ITEMS.registerSimpleBlockItem(DENSE_REFLECTING_LENS,
            p -> p.rarity(Rarity.RARE));
    public static final DeferredItem<MeteorTabletItem> METEOR_TABLET = ITEMS.registerItem("meteor_tablet", MeteorTabletItem::new,
            p -> p.stacksTo(1).rarity(Rarity.EPIC));
    public static final DeferredItem<MeteorCompassItem> METEOR_COMPASS = ITEMS.registerItem("meteor_compass", MeteorCompassItem::new,
            p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> UNFIRED_REFLECTION_LENS = ITEMS.registerSimpleItem("unfired_reflection_lens", p -> p.rarity(Rarity.RARE));

    // Mana apples: Mana Boost level, permanent max mana bonus (once per kind)
    public static final DeferredItem<ManaAppleItem> MANA_APPLE = ITEMS.registerItem("mana_apple",
            p -> new ManaAppleItem(p.rarity(Rarity.RARE).food(Foods.GOLDEN_APPLE), 1, 0));
    public static final DeferredItem<ManaAppleItem> GREATER_MANA_APPLE = ITEMS.registerItem("greater_mana_apple",
            p -> new ManaAppleItem(p.rarity(Rarity.RARE).food(Foods.GOLDEN_APPLE), 2, 75));
    public static final DeferredItem<ManaAppleItem> SUPERIOR_MANA_APPLE = ITEMS.registerItem("superior_mana_apple",
            p -> new ManaAppleItem(p.rarity(Rarity.EPIC).food(Foods.GOLDEN_APPLE), 3, 125));

    // Mana potions: mana restored, shared cooldown in ticks
    public static final DeferredItem<ManaPotionItem> MANA_VIAL = ITEMS.registerItem("mana_vial",
            p -> new ManaPotionItem(ManaPotionItem.properties(p), 30, 60));
    public static final DeferredItem<ManaPotionItem> MANA_POTION = ITEMS.registerItem("mana_potion",
            p -> new ManaPotionItem(ManaPotionItem.properties(p).rarity(Rarity.UNCOMMON), 50, 120));
    public static final DeferredItem<ManaPotionItem> GREATER_MANA_POTION = ITEMS.registerItem("greater_mana_potion",
            p -> new ManaPotionItem(ManaPotionItem.properties(p).rarity(Rarity.RARE), 100, 180));

    // Mana bands: extra mana per second
    public static final DeferredItem<ManaBandItem> MANA_BAND = ITEMS.registerItem("mana_band",
            p -> new ManaBandItem(p.stacksTo(1).rarity(Rarity.UNCOMMON), 3));
    public static final DeferredItem<ManaBandItem> GREATER_MANA_BAND = ITEMS.registerItem("greater_mana_band",
            p -> new ManaBandItem(p.stacksTo(1).rarity(Rarity.RARE), 6));

    public static final DeferredItem<ManaShieldItem> MANA_SHIELD = ITEMS.registerItem("mana_shield", ManaShieldItem::new,
            p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<NightwalkersCharmItem> NIGHTWALKERS_CHARM = ITEMS.registerItem("nightwalkers_charm", NightwalkersCharmItem::new,
            p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<CometRiderItem> COMET_RIDER = ITEMS.registerItem("comet_rider", CometRiderItem::new,
            p -> p.stacksTo(1).rarity(Rarity.EPIC));
    public static final DeferredItem<StarArrowItem> STAR_ARROW = ITEMS.registerItem("star_arrow", StarArrowItem::new);
    public static final DeferredItem<StarFisherItem> STAR_FISHER = ITEMS.registerItem("star_fisher", StarFisherItem::new,
            p -> p.durability(256).enchantable(10).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> RAW_METEORITE = ITEMS.registerSimpleItem("raw_meteorite");
    public static final DeferredItem<Item> METEORITE_INGOT = ITEMS.registerSimpleItem("meteorite_ingot");

    public static final TagKey<Item> METEORITE_TOOL_MATERIALS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "meteorite_tool_materials"));
    public static final ToolMaterial METEORITE = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2531, 10.0f, 5.0f, 18, METEORITE_TOOL_MATERIALS);

    // Attack damage and speed bases are netherite's
    public static final DeferredItem<Item> METEORITE_SWORD = ITEMS.registerItem("meteorite_sword", Item::new,
            p -> p.sword(METEORITE, 3.0f, -2.4f).fireResistant());

    // Damage args are netherite's minus 1 where needed, offsetting METEORITE's +5 bonus so only the sword and axe out-hit netherite
    public static final DeferredItem<Item> METEORITE_PICKAXE = ITEMS.registerItem("meteorite_pickaxe", Item::new,
            p -> p.pickaxe(METEORITE, 0.0f, -2.8f).fireResistant());
    public static final DeferredItem<AxeItem> METEORITE_AXE = ITEMS.registerItem("meteorite_axe",
            p -> new AxeItem(METEORITE, 5.0f, -3.0f, p), Item.Properties::fireResistant);
    public static final DeferredItem<ShovelItem> METEORITE_SHOVEL = ITEMS.registerItem("meteorite_shovel",
            p -> new ShovelItem(METEORITE, 0.5f, -3.0f, p), Item.Properties::fireResistant);
    public static final DeferredItem<HoeItem> METEORITE_HOE = ITEMS.registerItem("meteorite_hoe",
            p -> new HoeItem(METEORITE, -5.0f, 0.0f, p), Item.Properties::fireResistant);

    // Meteorite armor: netherite's defense and knockback resistance, more durability (40 vs 37), toughness (3.5 vs 3) and enchantability (18 vs 15)
    public static final ResourceKey<EquipmentAsset> METEORITE_EQUIPMENT = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(MODID, "meteorite"));
    public static final ArmorMaterial METEORITE_ARMOR = new ArmorMaterial(40,
            Map.of(ArmorType.HELMET, 3, ArmorType.CHESTPLATE, 8, ArmorType.LEGGINGS, 6, ArmorType.BOOTS, 3, ArmorType.BODY, 19),
            18, SoundEvents.ARMOR_EQUIP_NETHERITE, 3.5f, 0.1f, METEORITE_TOOL_MATERIALS, METEORITE_EQUIPMENT);
    public static final DeferredItem<Item> METEORITE_HELMET = ITEMS.registerItem("meteorite_helmet", Item::new,
            p -> p.humanoidArmor(METEORITE_ARMOR, ArmorType.HELMET).fireResistant());
    public static final DeferredItem<Item> METEORITE_CHESTPLATE = ITEMS.registerItem("meteorite_chestplate", Item::new,
            p -> p.humanoidArmor(METEORITE_ARMOR, ArmorType.CHESTPLATE).fireResistant());
    public static final DeferredItem<Item> METEORITE_LEGGINGS = ITEMS.registerItem("meteorite_leggings", Item::new,
            p -> p.humanoidArmor(METEORITE_ARMOR, ArmorType.LEGGINGS).fireResistant());
    public static final DeferredItem<Item> METEORITE_BOOTS = ITEMS.registerItem("meteorite_boots", Item::new,
            p -> p.humanoidArmor(METEORITE_ARMOR, ArmorType.BOOTS).fireResistant());

    // 7 damage (1 + METEORITE's 5 + 1), 2.0 attack speed (4 - 2)
    public static final DeferredItem<Item> LASERBLADE = ITEMS.registerItem("laserblade", Item::new,
            p -> p.sword(METEORITE, 1.0f, -2.0f).fireResistant().rarity(Rarity.EPIC));

    // Upgrades diamond gear to meteorite at a smithing table, with a Meteorite Ingot
    public static final DeferredItem<SmithingTemplateItem> METEORITE_UPGRADE_SMITHING_TEMPLATE = ITEMS.registerItem("meteorite_upgrade_smithing_template",
            p -> new SmithingTemplateItem(templateText("applies_to").withStyle(ChatFormatting.BLUE), templateText("ingredients").withStyle(ChatFormatting.BLUE),
                    templateText("base_slot_description"), templateText("additions_slot_description"),
                    slotIcons("helmet", "sword", "chestplate", "pickaxe", "leggings", "axe", "boots", "hoe", "shovel"), slotIcons("ingot"), p),
            p -> p.rarity(Rarity.UNCOMMON));

    public static final DeferredItem<StaffItem> MANA_STAFF = ITEMS.registerItem("mana_staff",
            p -> new StaffItem(p.durability(250).repairable(Items.IRON_INGOT).rarity(Rarity.UNCOMMON), 5, 32, 15));

    // Fires while use is held: 4 magic damage per bolt, one every 10 ticks, 16 mana each. No durability, so mana is its limit
    public static final DeferredItem<ManaBlasterItem> MANA_BLASTER_MK1 = ITEMS.registerItem("mana_blaster_mk1",
            p -> new ManaBlasterItem(p.stacksTo(1).rarity(Rarity.RARE), 4, 10, 16, 0));

    // Twice the fire rate as the original, 6.5 damage, 20 mana, and each laser passes through the first enemy it hits
    public static final DeferredItem<ManaBlasterItem> MANA_BLASTER_MK2 = ITEMS.registerItem("mana_blaster_mk2",
            p -> new ManaBlasterItem(p.stacksTo(1).rarity(Rarity.EPIC), 6.5f, 5, 20, 1));

    static {
        ITEMS.registerSimpleBlockItem(METEORITE_ORE);
        ITEMS.registerSimpleBlockItem(BLACKSTONE_METEORITE_ORE);
        ITEMS.registerSimpleBlockItem(MANA_STONE);
        ITEMS.registerSimpleBlockItem(SMOOTH_MANA_STONE);
        ITEMS.registerSimpleBlockItem(MANA_STONE_BRICKS);
        ITEMS.registerSimpleBlockItem(MANA_STONE_PILLAR);
        ITEMS.registerSimpleBlockItem(STARLIGHT_ALTAR);
        ITEMS.registerSimpleBlockItem(SUNDIAL);
        ITEMS.registerSimpleBlockItem(STAR_CATCHER);
        ITEMS.registerSimpleBlockItem(MOONLIT_FURNACE);
        ITEMS.registerSimpleBlockItem(MANA_DIRT);
    }

    private static MutableComponent templateText(String key) {
        return Component.translatable("item.sam.smithing_template.meteorite_upgrade." + key);
    }

    // Vanilla's empty-slot sprites (container/slot/<name>)
    private static List<Identifier> slotIcons(String... names) {
        return Arrays.stream(names).map(n -> Identifier.withDefaultNamespace("container/slot/" + n)).toList();
    }
}
