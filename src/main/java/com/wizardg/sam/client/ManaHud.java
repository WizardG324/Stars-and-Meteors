package com.wizardg.sam.client;

import com.wizardg.sam.mana.Mana;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.gui.GuiLayer;

// Horizontal mana bar on the row above the hunger bar, the same width, filling from the right like hunger does
public class ManaHud implements GuiLayer {
    private static final int W = 81, H = 5;
    private float shown = -1;

    @Override
    public void render(GuiGraphicsExtractor g, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        // Hidden with the rest of the HUD (F1), and where there's no hunger bar to sit above
        if (mc.options.hideGui || player == null || player.isSpectator() || player.getAbilities().instabuild || !Mana.unlocked(player)) return;

        Gui gui = mc.gui;
        int x1 = g.guiWidth() / 2 + 91, x0 = x1 - W;
        int y = g.guiHeight() - gui.rightHeight + 2;

        g.fill(x0 - 1, y - 1, x1 + 1, y + H + 1, 0xFF0A0C1C);
        g.fill(x0, y, x1, y + H, 0xFF1A1E3A);
        shown = FluidBar.ease(shown, Mana.get(player).value() / (float) Mana.max(player), deltaTracker.getRealtimeDeltaTicks());

        float time = player.level().getGameTime() + deltaTracker.getGameTimeDeltaPartialTick(false);
        FluidBar.horizontal(g, x0, y, W, H, shown, time, 0xFF9FFFD8, 0xFF4A6BD9);

        // Rows above (air bubbles, mount health) move up past the bar
        gui.rightHeight += H + 3;
    }
}
