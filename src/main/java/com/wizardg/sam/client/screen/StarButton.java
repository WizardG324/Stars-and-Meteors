package com.wizardg.sam.client.screen;

import static com.wizardg.sam.client.screen.SkyStyle.mix;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

// Themed button: dim and flat while inactive, a gold-framed pulse in day or night colors while active
public class StarButton extends AbstractButton {
    private final Runnable onPress;
    // Current night amount (0-1), read each frame from the screen that owns the button
    private final NightSource night;

    public interface NightSource {
        float get();
    }

    public StarButton(int x, int y, int w, int h, Component message, Runnable onPress, NightSource night) {
        super(x, y, w, h, message);

        this.onPress = onPress;
        this.night = night;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        onPress.run();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        Minecraft mc = Minecraft.getInstance();
        int x0 = getX(), y0 = getY(), x1 = x0 + width, y1 = y0 + height;
        float n = night.get();

        if (!active) {
            g.fill(x0, y0, x1, y1, 0xFF373737);
            g.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, mix(0xFF8B8B8B, 0xFF3A3F66, n));
            g.centeredText(mc.font, getMessage(), x0 + width / 2, y0 + (height - 8) / 2, mix(0xFF5A5A5A, 0xFF6A7096, n));
            return;
        }

        float pulse = 0.5f + 0.5f * Mth.sin((mc.level.getGameTime() + a) * 0.15f);
        boolean hover = isHoveredOrFocused();
        g.fill(x0, y0, x1, y1, mix(0xFFE8C060, 0xFFFFF4C0, hover ? 1 : pulse * 0.5f));

        int top = mix(0xFFF0B040, 0xFF4A5AB8, n), bottom = mix(0xFFB06A20, 0xFF1C2350, n);
        g.fillGradient(x0 + 1, y0 + 1, x1 - 1, y1 - 1, hover ? mix(top, 0xFFFFFFFF, 0.2f) : top, bottom);
        g.centeredText(mc.font, getMessage(), x0 + width / 2, y0 + (height - 8) / 2, 0xFFFFF8E0);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
