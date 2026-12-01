package com.wizardg.sam.config;

import net.neoforged.neoforge.common.ModConfigSpec;

// Gameplay options (per world, serverconfig/sam-server.toml), sent to clients when they join
public class ServerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue STAR_RARITY = BUILDER
            .comment("Each second of night, every player has a 1 in N chance to see a falling star land nearby. 0 disables.")
            .defineInRange("starRarity", 40, 0, 100000);

    public static final ModConfigSpec.DoubleValue FALLING_STAR_DAMAGE = BUILDER
            .comment("Damage a falling star deals to whatever it hits, in health points (2 = one heart). 0 disables.")
            .defineInRange("fallingStarDamage", 5.0, 0.0, 1000.0);

    public static final ModConfigSpec.DoubleValue FALLING_STAR_DAMAGE_VELOCITY = BUILDER
            .comment("Extra damage per block/tick of downward speed when a falling star hits (stars fall at about 0.8 to 2.1).",
                    "Added on top of fallingStarDamage; has no effect while fallingStarDamage is 0. 0 disables.")
            .defineInRange("fallingStarDamageVelocity", 2.0, 0.0, 1000.0);

    public static final ModConfigSpec.BooleanValue METEOR_CRATERS = BUILDER
            .comment("Whether summoned meteors carve a crater lined with Meteorite Ore. Off = no blocks broken, a patch of ore is placed instead.")
            .define("meteorCraters", true);

    public static final ModConfigSpec.BooleanValue SUNDIAL_DYNAMIC_COOLDOWN = BUILDER
            .comment("Whether a sundial's cooldown scales with the time skipped. Off = every turn costs a full day's cooldown.",
                    "Either way the cooldown is then multiplied by sundialCooldownMultiplier.")
            .define("sundialDynamicCooldown", true);

    public static final ModConfigSpec.DoubleValue SUNDIAL_COOLDOWN_MULTIPLIER = BUILDER
            .comment("Sundial cooldown per unit of time: 1.5 = skipping 6 hours means waiting 9. 0 disables the cooldown.")
            .defineInRange("sundialCooldownMultiplier", 1.5, 0.0, 100.0);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
