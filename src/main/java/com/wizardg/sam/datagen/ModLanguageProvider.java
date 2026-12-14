package com.wizardg.sam.datagen;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

import static com.wizardg.sam.SAM.*;
import static com.wizardg.sam.item.ModItems.*;
import static com.wizardg.sam.block.ModBlocks.*;

public class ModLanguageProvider extends LanguageProvider {
    public ModLanguageProvider(PackOutput out) {
        super(out, MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        // General
        add("itemGroup." + MODID, "Stars and Meteors");
        add("effect.sam.mana_boost", "Mana Boost");
        add("effect.sam.falling", "Falling");

        // Config screen
        add("sam.configuration.title", "Stars and Meteors Configs");
        add("sam.configuration.section.sam.server.toml", "Gameplay");
        add("sam.configuration.section.sam.server.toml.title", "Stars and Meteors Gameplay");
        add("sam.configuration.section.sam.client.toml", "Visuals");
        add("sam.configuration.section.sam.client.toml.title", "Stars and Meteors Visuals");
        add("sam.configuration.dynamicGUIColors", "Dynamic GUI Colors");
        add("sam.configuration.defaultGUIColor", "Default GUI Color");
        add("sam.configuration.customTooltipBackground", "Custom Tooltip Background");
        add("sam.configuration.starRarity", "Falling Star Rarity");
        add("sam.configuration.fallingStarDamage", "Falling Star Damage");
        add("sam.configuration.fallingStarDamageVelocity", "Falling Star Damage per Speed");
        add("sam.configuration.meteorCraters", "Meteor Craters");
        add("sam.configuration.sundialDynamicCooldown", "Sundial Cooldown Scales with Skip");
        add("sam.configuration.sundialCooldownMultiplier", "Sundial Cooldown Multiplier");

        // Starlight Altar screen
        add("container.sam.starlight_altar", "Starlight Altar");
        add("container.sam.starlight_altar.no_sky", "Needs an open sky to charge");
        add("container.sam.starlight_altar.needs_charge", "Needs %s charge");
        add("container.sam.starlight_altar.charging", "Charging...");
        add("container.sam.starlight_altar.waiting", "Waiting...");
        add("container.sam.starlight_altar.charge_title", "Starlight Charge");
        add("container.sam.starlight_altar.charge", "%s / %s");
        add("container.sam.starlight_altar.rate", "+%s per second (%s)");
        add("container.sam.starlight_altar.not_charging", "Charges from 6:30 PM to 5 AM under open sky");
        add("container.sam.starlight_altar.drain_rate", "-%s per second (fades by 7 AM)");
        add("container.sam.starlight_altar.fading", "Charge fading...");
        add("container.sam.starlight_altar.overcharge", "Overcharge: %s / %s");
        add("container.sam.starlight_altar.lenses", "Lenses focused: %s / 4");
        add("container.sam.starlight_altar.overcharging", "Overcharging...");
        add("container.sam.starlight_altar.moon.full_moon", "Full Moon");
        add("container.sam.starlight_altar.moon.waning_gibbous", "Waning Gibbous");
        add("container.sam.starlight_altar.moon.third_quarter", "Third Quarter");
        add("container.sam.starlight_altar.moon.waning_crescent", "Waning Crescent");
        add("container.sam.starlight_altar.moon.new_moon", "New Moon");
        add("container.sam.starlight_altar.moon.waxing_crescent", "Waxing Crescent");
        add("container.sam.starlight_altar.moon.first_quarter", "First Quarter");
        add("container.sam.starlight_altar.moon.waxing_gibbous", "Waxing Gibbous");
        add("container.sam.starlight_altar.start", "Start Infusion");
        add("container.sam.starlight_altar.ready", "Ready to infuse");
        add("container.sam.starlight_altar.infusing", "Infusing...");
        add("container.sam.starlight_altar.complete", "Complete!");
        add("container.sam.starlight_altar.failed", "Infusion failed!");
        add("container.sam.starlight_altar.interrupted", "Interrupted!");
        add("container.sam.starlight_altar.output_full", "Output is full");

        // Sundial screen
        add("screen.sam.sundial.turn", "Turn the Dial");
        add("screen.sam.sundial.drag", "Drag the sun or moon");
        add("screen.sam.sundial.target", "To %s (+%sh %sm)");
        add("screen.sam.sundial.resting", "The sundial rests for %s");
        add("block.sam.sundial.no_sun", "There is no sun here to follow");

        // JEI
        add("sam.jei.altar.charge", "Charge: %s");
        add("sam.jei.altar.overcharge", "+%s overcharge (past a full altar)");
        add("sam.jei.altar.time", "Time: %s s");
        add("sam.guide.altar.charge", "%s charge");
        add("sam.guide.altar.overcharge", "%s overcharge");
        add("sam.guide.altar.time", "%s s");
        add("sam.guide.name", "Stars and Meteors Guide");
        add("sam.guide.tooltip", "Notes on starlight, altars, and meteors");

        // Blocks
        addBlock(METEORITE_ORE, "Meteorite Ore");
        addBlock(BLACKSTONE_METEORITE_ORE, "Blackstone Meteorite Ore");
        addBlock(MANA_STONE, "Mana Stone");
        addBlock(SMOOTH_MANA_STONE, "Smooth Mana Stone");
        addBlock(MANA_STONE_BRICKS, "Mana Stone Bricks");
        addBlock(MANA_STONE_PILLAR, "Mana Stone Pillar");
        addBlock(DENSE_REFLECTING_LENS, "Dense Reflecting Lens");
        addBlock(STARLIGHT_ALTAR, "Starlight Altar");
        addBlock(SUNDIAL, "Sundial");
        addBlock(STAR_CATCHER, "Star Catcher");
        addBlock(MOONLIT_FURNACE, "Moonlit Furnace");
        addBlock(MANA_DIRT, "Mana Dirt");
        addBlock(MANA_FARMLAND, "Mana Infused Farmland");
        addBlock(SHOOTING_STAR, "Shooting Star");

        // Items
        addItem(SHOOTING_STAR_ITEM, "Shooting Star");
        addItem(MANA_STAR, "Mana Star");
        addItem(COMPRESSED_MANA_STAR, "Compressed Mana Star");
        addItem(SUPERIOR_MANA_STAR, "Superior Mana Star");
        addItem(UNFIRED_REFLECTION_LENS, "Unfired Reflection Lens");
        addItem(METEOR_TABLET, "Meteor Tablet");
        addItem(METEOR_COMPASS, "Meteor Compass");
        addItem(RAW_METEORITE, "Raw Meteorite");
        addItem(METEORITE_INGOT, "Meteorite Ingot");
        addItem(METEORITE_UPGRADE_SMITHING_TEMPLATE, "Smithing Template");
        addItem(METEORITE_SWORD, "Meteorite Sword");
        addItem(METEORITE_PICKAXE, "Meteorite Pickaxe");
        addItem(METEORITE_AXE, "Meteorite Axe");
        addItem(METEORITE_SHOVEL, "Meteorite Shovel");
        addItem(METEORITE_HOE, "Meteorite Hoe");
        addItem(METEORITE_HELMET, "Meteorite Helmet");
        addItem(METEORITE_CHESTPLATE, "Meteorite Chestplate");
        addItem(METEORITE_LEGGINGS, "Meteorite Leggings");
        addItem(METEORITE_BOOTS, "Meteorite Boots");
        addItem(LASERBLADE, "Laserblade");
        addItem(MANA_STAFF, "Mana Staff");
        addItem(MANA_BLASTER_MK1, "Mana Blaster MK I");
        addItem(MANA_BLASTER_MK2, "Mana Blaster MK II");
        addItem(STAR_ARROW, "Star Arrow");
        addItem(STAR_FISHER, "Star Fisher");
        addItem(MANA_APPLE, "Mana Apple");
        addItem(GREATER_MANA_APPLE, "Greater Mana Apple");
        addItem(SUPERIOR_MANA_APPLE, "Superior Mana Apple");
        addItem(MANA_VIAL, "Mana Vial");
        addItem(MANA_POTION, "Mana Potion");
        addItem(GREATER_MANA_POTION, "Greater Mana Potion");
        addItem(MANA_BAND, "Mana Band");
        addItem(GREATER_MANA_BAND, "Greater Mana Band");
        addItem(MANA_SHIELD, "Mana Shield");
        addItem(NIGHTWALKERS_CHARM, "Nightwalker's Charm");
        addItem(COMET_RIDER, "Comet Rider");

        // Tooltips
        add("item.sam.meteor_tablet.desc", "Use to call down a meteorite far away on the coming night");
        add("item.sam.meteor_compass.desc", "Points to the nearest meteorite");
        add("item.sam.smithing_template.meteorite_upgrade.applies_to", "Diamond Equipment");
        add("item.sam.smithing_template.meteorite_upgrade.ingredients", "Meteorite Ingot");
        add("item.sam.smithing_template.meteorite_upgrade.base_slot_description", "Add diamond armor, weapon, or tool");
        add("item.sam.smithing_template.meteorite_upgrade.additions_slot_description", "Add Meteorite Ingot");
        add("item.sam.meteorite_sword.desc", "Ignores %s%% of armor");
        add("item.sam.meteorite_tool.auto_smelt", "Auto-smelt: %s");
        add("item.sam.meteorite_tool.auto_smelt.on", "On");
        add("item.sam.meteorite_tool.auto_smelt.off", "Off");
        add("item.sam.meteorite_tool.auto_smelt.desc", "Smelts blocks it is the right tool for. Sneak and use in the air to toggle");
        add("item.sam.meteorite_armor.set", "Full set:");
        add("item.sam.meteorite_armor.set.knockback", " Immune to knockback");
        add("item.sam.meteorite_armor.set.burn", " Melee attackers burn for %s s");
        add("item.sam.laserblade.pierce", "Ignores all types of Protection");
        add("item.sam.laserblade.ignite", "Ignites enemies for %s s");
        add("item.sam.staff.magic_damage", "%s Magic Damage");
        add("item.sam.staff.cooldown", "%ss Cooldown");
        add("item.sam.mana_blaster.pierce", "Lasers pierce %s enemy");
        add("item.sam.star_arrow.desc", "Flies in a straight line, piercing targets");
        add("item.sam.star_fisher.grants", "Grants:");
        add("item.sam.star_fisher.luck", " Luck of the Sea I");
        add("item.sam.star_fisher.lure", " Lure I");
        add("item.sam.star_fisher.loot", " Bonus Loot Roll");
        add("item.sam.mana_apple.desc", "Awakens your mana when eaten");
        add("item.sam.mana_apple.boost", "Gives Mana Boost %s");
        add("item.sam.mana_apple.permanent", "+%s max mana for good (first one eaten)");
        add("item.sam.mana_potion.restores", "Restores %s mana");
        add("item.sam.mana_potion.cooldown", "Potion cooldown: %ss");
        add("item.sam.mana_band.regen", "+%s mana per second");
        add("item.sam.mana_shield.desc", "%s%% of damage taken is drawn from mana instead");
        add("item.sam.mana_shield.cooldown", "%s second cooldown after shielding");
        add("item.sam.nightwalkers_charm.phantoms", "Phantoms ignore you and can't hurt you");
        add("item.sam.nightwalkers_charm.speed", "+%s%% speed by day, +%s%% at night");
        add("item.sam.comet_rider.desc", "Summons a star to ride through the sky");
        add("item.sam.comet_rider.cost", "Costs %s mana/s moving, %s sprinting. Hovering stops mana regen");
        add("item.sam.comet_rider.controls", "Jump to rise, Sneak to descend, use again or land to get off");

        // Messages (chat and above the hotbar)
        add("sam.mana.unlocked", "Your mana awakens!");
        add("sam.mana.locked", "Your body has yet to grasp the nature of mana");
        add("sam.mana.full", "Your mana is already full");
        add("sam.mana.permanent", "Your mana increases permanently by %s");
        add("item.sam.meteor_tablet.tonight", "A meteor will fall tonight...");
        add("item.sam.meteor_tablet.next_night", "A meteor will fall next night...");
        add("item.sam.meteor_tablet.landed", "A meteorite has landed somewhere far off...");
        add("item.sam.meteor_tablet.no_night", "There is no night sky here");
        add("block.sam.shooting_star.claimed", "This star fell on another team's claim");
        add("block.sam.sundial.used", "%s turned the sundial. A day passes...");
        add("block.sam.sundial.turned", "%s turned the sundial to %s");

        // Commands
        add("commands.sam.mana.unlock.single", "Unlocked mana for %s");
        add("commands.sam.mana.unlock.multiple", "Unlocked mana for %s players");
        add("commands.sam.mana.lock.single", "Locked mana for %s");
        add("commands.sam.mana.lock.multiple", "Locked mana for %s players");
        add("commands.sam.sundial.reset.single", "Reset the sundial cooldown for %s");
        add("commands.sam.sundial.reset.multiple", "Reset the sundial cooldown for %s players");

        // Entities
        addEntityType(FALLING_STAR, "Falling Star");
        addEntityType(STAR_BOLT, "Star Bolt");
        addEntityType(MANA_LASER, "Mana Laser");
        addEntityType(COMET, "Comet");
        addEntityType(STAR_ARROW_ENTITY, "Star Arrow");
    }
}
