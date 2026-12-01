package com.wizardg.sam.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

// Bars drawn as a liquid: a rippling surface, light bands drifting through it and (vertical) a few rising bubbles
// `level` is 0-1, `time` is in ticks, and `light` is the color at the surface side, `deep` at the far side
public final class FluidBar {
    private FluidBar() {
    }

    // Eases a shown level toward the real one so the liquid flows to a new level instead of jumping
    public static float ease(float shown, float target, float deltaTicks) {
        if (shown < 0 || Math.abs(target - shown) < 0.002f) return target;
        return Mth.lerp(1 - (float) Math.pow(0.8, deltaTicks), shown, target);
    }

    // Fills from the bottom up
    public static void vertical(GuiGraphicsExtractor g, int x0, int y0, int w, int h, float level, float time, int light, int deep) {
        if (level <= 0) return;

        float surface = h * Mth.clamp(level, 0, 1);
        int bottom = y0 + h;
        int highest = bottom;

        for (int col = 0; col < w; col++) {
            // Two crossing waves; a full bar has a flat, still top
            float wave = level >= 1 ? 0 : Mth.sin(time * 0.12f + col * 0.9f) * 0.9f + Mth.sin(time * 0.07f - col * 0.6f) * 0.5f;
            int top = Mth.clamp(Math.round(bottom - surface - wave), y0, bottom);
            if (top >= bottom) continue;

            g.fillGradient(x0 + col, top, x0 + col + 1, bottom, light, deep);
            g.fill(x0 + col, top, x0 + col + 1, top + 1, ARGB.srgbLerp(0.6f, light, 0xFFFFFFFF));
            highest = Math.min(highest, top);
        }

        // Faint bands drifting upward, only below the lowest point of the surface
        int still = Math.round(bottom - surface + 2);
        for (int k = 0; k < 3; k++) {
            int y = bottom - 1 - (int) ((time * 0.25f + k * h / 3f) % h);
            if (y > still && y < bottom) g.fill(x0, y, x0 + w, y + 1, 0x22FFFFFF);
        }

        // A few bubbles rising from the bottom, each restarting once it reaches the surface
        for (int i = 0; i < 3; i++) {
            float rise = (time * (0.35f + i * 0.12f) + i * 41) % Math.max(1, surface - 2);
            int by = Math.round(bottom - 1 - rise);
            int bx = x0 + 1 + Math.floorMod(i * 3 + Math.round(Mth.sin(time * 0.1f + i) * 1.2f), Math.max(1, w - 2));
            if (by > still) g.fill(bx, by, bx + 1, by + 1, 0x66FFFFFF);
        }
    }

    // Fills from the right toward the left (like the hunger bar)
    public static void horizontal(GuiGraphicsExtractor g, int x0, int y0, int w, int h, float level, float time, int light, int deep) {
        if (level <= 0) return;

        float length = w * Mth.clamp(level, 0, 1);
        int right = x0 + w;

        for (int row = 0; row < h; row++) {
            float wave = level >= 1 ? 0 : Mth.sin(time * 0.15f + row * 1.1f);
            int left = Mth.clamp(Math.round(right - length - wave), x0, right);
            if (left >= right) continue;

            int col = ARGB.srgbLerp(h > 1 ? row / (float) (h - 1) : 0, light, deep);
            g.fill(left, y0 + row, right, y0 + row + 1, col);
            g.fill(left, y0 + row, left + 1, y0 + row + 1, ARGB.srgbLerp(0.6f, col, 0xFFFFFFFF));
        }

        // Faint vertical bands drifting along toward the leading edge
        int still = Math.round(right - length + 2);
        for (int k = 0; k < 3; k++) {
            int x = right - 1 - (int) ((time * 0.4f + k * w / 3f) % w);
            if (x > still && x < right) g.fill(x, y0, x + 1, y0 + h, 0x26FFFFFF);
        }
    }
}
