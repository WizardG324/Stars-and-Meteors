package com.wizardg.sam.client.screen;

import com.wizardg.sam.menu.StarCatcherMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

// Same day/night-tinted panel as the altar
public class StarCatcherScreen extends AbstractContainerScreen<StarCatcherMenu> {
    private int body;

    public StarCatcherScreen(StarCatcherMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        super.extractBackground(g, mouseX, mouseY, a);

        long t = Math.floorMod(minecraft.level.getDefaultClockTime(), 24000L);
        float uiNight = SkyStyle.uiNight(t);
        body = SkyStyle.body(uiNight, SkyStyle.uiDusk(t));
        SkyStyle.drawPanel(g, body, leftPos, topPos, leftPos + imageWidth, topPos + imageHeight);
        for (Slot slot : menu.slots) SkyStyle.slot(g, leftPos + slot.x - 1, topPos + slot.y - 1, uiNight);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int col = SkyStyle.labelColor(body);

        g.text(font, title, titleLabelX, titleLabelY, col, false);
        g.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, col, false);
    }
}
