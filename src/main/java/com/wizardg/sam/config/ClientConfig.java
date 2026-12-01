package com.wizardg.sam.config;

import net.neoforged.neoforge.common.ModConfigSpec;

// Per-player visual options (sam-client.toml)
public class ClientConfig {
    public enum GuiColor {
        LIGHT, DARK
    }

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue DYNAMIC_GUI_COLORS = BUILDER
            .comment("Whether the mod's screens shift color with the time of day. Off = always use defaultGUIColor.")
            .define("dynamicGUIColors", true);

    public static final ModConfigSpec.EnumValue<GuiColor> DEFAULT_GUI_COLOR = BUILDER
            .comment("Screen colors used while dynamicGUIColors is off: LIGHT (daytime look) or DARK (night look).")
            .defineEnum("defaultGUIColor", GuiColor.LIGHT);

    public static final ModConfigSpec.BooleanValue CUSTOM_TOOLTIP_BACKGROUND = BUILDER
            .comment("Whether the mod's items use the starlight tooltip card instead of the vanilla tooltip.")
            .define("customTooltipBackground", true);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
