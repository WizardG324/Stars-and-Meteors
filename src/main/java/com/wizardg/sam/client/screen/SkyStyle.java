package com.wizardg.sam.client.screen;

import com.wizardg.sam.config.ClientConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

// Shared look for the mod's screens: panels tinted by the time of day, from the day clock (0 = 6 AM)
public final class SkyStyle {
    public static final int DARK_TEXT = 0xFF303030, LIGHT_TEXT = 0xFFE8E8F4;

    private SkyStyle() {}

    // Same curve vanilla uses for sky brightness: 0 by day, 1 from ~7 PM to ~5 AM
    public static float night(long dayTime) {
        return 1 - Mth.clamp(sunHeight(dayTime) * 2 + 0.5f, 0, 1);
    }
    public static float dusk(long dayTime) {
        return Mth.clamp(1 - Math.abs(sunHeight(dayTime)) * 4, 0, 1);
    }

    private static float sunHeight(long dayTime) {
        return Mth.cos((dayTime / 24000f - 0.25f) * Mth.TWO_PI);
    }

    // Panel tint: the time of day, or a fixed light/dark look while dynamicGUIColors is off
    public static float uiNight(long dayTime) {
        if (ClientConfig.DYNAMIC_GUI_COLORS.get()) return night(dayTime);
        return ClientConfig.DEFAULT_GUI_COLOR.get() == ClientConfig.GuiColor.DARK ? 1 : 0;
    }

    public static float uiDusk(long dayTime) {
        return ClientConfig.DYNAMIC_GUI_COLORS.get() ? dusk(dayTime) : 0;
    }

    public static int body(float night, float dusk) {
        return mix(mix(0xFFC6C6C6, 0xFF2B2F52, night), 0xFFD9A07A, dusk * 0.35f);
    }

    // Dark or light text by the panel's brightness. Blending the text color too leaves both mid-gray at dusk
    public static int labelColor(int body) {
        float luminance = (0.299f * ARGB.red(body) + 0.587f * ARGB.green(body) + 0.114f * ARGB.blue(body)) / 255f;
        return luminance > 0.5f ? DARK_TEXT : LIGHT_TEXT;
    }

    public static void drawPanel(GuiGraphicsExtractor g, int body, int x0, int y0, int x1, int y1) {
        int light = mix(body, 0xFFFFFFFF, 0.5f);

        g.fill(x0, y0, x1, y1, mix(0xFF000000, body, 0.6f));
        g.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, body);
        g.fill(x0 + 1, y0 + 1, x1 - 2, y0 + 2, light);
        g.fill(x0 + 1, y0 + 1, x0 + 2, y1 - 2, light);
    }

    // An 18x18 beveled item slot, (sx, sy) its outer corner
    public static void slot(GuiGraphicsExtractor g, int sx, int sy, float night) {
        g.fill(sx, sy, sx + 18, sy + 18, 0xFF373737);
        g.fill(sx + 1, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
        g.fill(sx + 1, sy + 1, sx + 17, sy + 17, mix(0xFF8B8B8B, 0xFF3A3F66, night));
    }

    public static final int ARROW_SHAFT = 24, ARROW_LENGTH = ARROW_SHAFT + 6;

    // A right-pointing arrow, ARROW_LENGTH long, its shaft centered on `ay`
    public static void arrow(GuiGraphicsExtractor g, int ax, int ay, int col) {
        g.fill(ax, ay - 2, ax + ARROW_SHAFT, ay + 2, col);
        for (int i = 0; i < 6; i++) g.fill(ax + ARROW_SHAFT + i, ay - 6 + i, ax + ARROW_SHAFT + 1 + i, ay + 6 - i, col);
    }

    // A 14px sun: a faint halo round a bright core
    public static void sun(GuiGraphicsExtractor g, int cx, int cy) {
        g.fill(cx - 7, cy - 7, cx + 7, cy + 7, 0x55FFE070);
        g.fill(cx - 5, cy - 5, cx + 5, cy + 5, 0xFFFFE680);
        g.fill(cx - 3, cy - 3, cx + 3, cy + 3, 0xFFFFFBE0);
    }

    // A 10px moon with two craters, shadowed for its phase
    public static void moon(GuiGraphicsExtractor g, int cx, int cy, int phase) {
        g.fill(cx - 5, cy - 5, cx + 5, cy + 5, 0xFFDCE3F0);
        g.fill(cx - 2, cy - 3, cx, cy - 1, 0xFFB8C0D0);
        g.fill(cx + 1, cy + 1, cx + 3, cy + 3, 0xFFB8C0D0);

        int shadow = Math.round(10 * (phase <= 4 ? phase : 8 - phase) / 4f);

        if (phase < 4)
            g.fill(cx + 5 - shadow, cy - 5, cx + 5, cy + 5, 0xFF2E3448);
        else if (phase > 4)
            g.fill(cx - 5, cy - 5, cx - 5 + shadow, cy + 5, 0xFF2E3448);
        else
            g.fill(cx - 5, cy - 5, cx + 5, cy + 5, 0xFF2E3448);
    }

    public static int mix(int from, int to, float t) {
        return ARGB.srgbLerp(t, from, to);
    }
}
