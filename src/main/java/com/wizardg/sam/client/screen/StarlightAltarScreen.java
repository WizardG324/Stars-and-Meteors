package com.wizardg.sam.client.screen;

import static com.wizardg.sam.client.screen.SkyStyle.mix;

import com.wizardg.sam.block.StarlightAltarBlock;
import com.wizardg.sam.config.ClientConfig;
import com.wizardg.sam.block.entity.StarlightAltarBlockEntity;
import com.wizardg.sam.client.FluidBar;
import com.wizardg.sam.menu.StarlightAltarMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.MoonPhase;

public class StarlightAltarScreen extends AbstractContainerScreen<StarlightAltarMenu> {
    private static final int SKY_X0 = 8, SKY_X1 = 168, SKY_Y0 = 16, SKY_Y1 = 66, HORIZON = SKY_Y1 - 6;
    private static final int[][] STARS = {
            {14, 22}, {27, 37}, {38, 19}, {52, 31}, {61, 45}, {70, 23}, {84, 38}, {95, 20}, {103, 49}, {112, 28},
            {124, 42}, {131, 20}, {140, 34}, {150, 46}, {157, 24}, {20, 49}, {44, 50}, {77, 52}, {118, 53}, {146, 17}};

    // Charge bar sits in its own small panel left of the main one, with the tops aligned
    private static final int TAB_W = 18, TAB_H = 130, TAB_GAP = 3, BAR_W = 8, BAR_PAD = 6;

    // Real sky (the sky window) and the panel tint (uiNight/uiDusk, which the client config can pin)
    private float night;
    private float dusk;
    private float uiNight;
    private int body;
    private StarButton startButton;
    private boolean hoveringBar;
    private float shownCharge = -1, shownOvercharge = -1;

    public StarlightAltarScreen(StarlightAltarMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 226);
    }

    @Override
    protected void init() {
        super.init();

        startButton = addRenderableWidget(new StarButton(leftPos + 92, topPos + 116, 76, 16,
                Component.translatable("container.sam.starlight_altar.start"),
                () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, StarlightAltarMenu.START_BUTTON),
                () -> uiNight));
    }

    // Always visible, only clickable once the server says the infusion can start
    @Override
    protected void containerTick() {
        super.containerTick();

        startButton.active = menu.canStart();
    }

    private Level level() {
        return minecraft.level;
    }

    private long dayTime() {
        return Math.floorMod(level().getDefaultClockTime(), 24000L);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        super.extractBackground(g, mouseX, mouseY, a);

        long t = dayTime();
        night = SkyStyle.night(t);
        dusk = SkyStyle.dusk(t);
        uiNight = SkyStyle.uiNight(t);

        int x = leftPos, y = topPos;
        body = SkyStyle.body(uiNight, SkyStyle.uiDusk(t));
        SkyStyle.drawPanel(g, body, x, y, x + imageWidth, y + imageHeight);

        drawSky(g, x, y, t, a);
        for (Slot slot : menu.slots) SkyStyle.slot(g, x + slot.x - 1, y + slot.y - 1, uiNight);
        drawArrow(g, x, y, a);
        drawChargeBar(g, x, y, a, mouseX, mouseY);
        drawStatus(g, x, y, a);
    }

    // Above the panel. At night, each letter bobs on its own wave
    private void drawStatus(GuiGraphicsExtractor g, int x, int y, float a) {
        Component status = status();
        if (status == null) return;

        String text = status.getString();
        float time = level().getGameTime() + a;
        int cx = x + imageWidth / 2 - font.width(text) / 2;

        for (int i = 0; i < text.length(); i++) {
            String ch = String.valueOf(text.charAt(i));
            int wave = Math.round(Mth.sin(time * 0.08f + i * 0.45f) * 1.0f * night);
            g.text(font, ch, cx, y - 12 + wave, 0xFFFFE6A0, true);
            cx += font.width(ch);
        }
    }

    private void drawSky(GuiGraphicsExtractor g, int x, int y, long t, float a) {
        int top = mix(0xFF4A8FD9, 0xFF080B24, night);
        int bottom = mix(mix(0xFFA8D4F5, 0xFF1C2350, night), 0xFFF0804A, dusk * 0.8f);

        g.fill(x + SKY_X0 - 1, y + SKY_Y0 - 1, x + SKY_X1 + 1, y + SKY_Y1 + 1, 0xFF1A1A2A);
        g.fillGradient(x + SKY_X0, y + SKY_Y0, x + SKY_X1, y + HORIZON, top, bottom);

        float time = level().getGameTime() + a;
        for (int i = 0; i < STARS.length; i++) {
            float twinkle = 0.6f + 0.4f * Mth.sin(time * 0.08f + i * 1.7f);
            int alpha = (int) (night * twinkle * 255);
            if (alpha > 8) g.fill(x + STARS[i][0], y + STARS[i][1], x + STARS[i][0] + 1, y + STARS[i][1] + 1, ARGB.color(alpha, 0xFFFFF0));
        }

        // Sun rises on the left at 6 AM, peaks at noon, sets on the right, while the moon is the opposite
        g.enableScissor(x + SKY_X0, y + SKY_Y0, x + SKY_X1, y + HORIZON);

        float angle = t / 24000f * Mth.TWO_PI;
        int cx = x + (SKY_X0 + SKY_X1) / 2;
        SkyStyle.sun(g, cx - (int) (Mth.cos(angle) * 70), y + HORIZON - (int) (Mth.sin(angle) * 40));
        SkyStyle.moon(g, cx + (int) (Mth.cos(angle) * 70), y + HORIZON + (int) (Mth.sin(angle) * 40), moonPhase().index());
        g.disableScissor();

        g.fill(x + SKY_X0, y + HORIZON, x + SKY_X1, y + SKY_Y1, mix(0xFF5E8C3A, 0xFF141A22, night));
        g.text(font, clock(t), x + SKY_X1 - 2 - font.width(clock(t)), y + SKY_Y0 + 2, 0xFFFFFFFF, true);
    }

    // Gray arrow that fills with light blue from the left as the infusion progresses. Pulses gold when ready to start
    private void drawArrow(GuiGraphicsExtractor g, int x, int y, float a) {
        float pulse = 0.5f + 0.5f * Mth.sin((level().getGameTime() + a) * 0.15f);
        int idle = mix(0xFF6B6B6B, 0xFF8890B8, uiNight);
        int base = menu.canStart() ? mix(idle, 0xFFFFC040, pulse) : idle;
        int ax = x + 90, ay = y + 100;
        SkyStyle.arrow(g, ax, ay, base);

        if (menu.status() == StarlightAltarBlockEntity.STATUS_INFUSING) {
            int fillEnd = ax + Math.round(SkyStyle.ARROW_LENGTH * menu.progress());
            g.enableScissor(ax, ay - 6, fillEnd, ay + 7);
            SkyStyle.arrow(g, ax, ay, mix(0xFF8FD4FF, 0xFFD8F2FF, pulse));
            g.disableScissor();
        }
    }

    private void drawChargeBar(GuiGraphicsExtractor g, int x, int y, float a, int mouseX, int mouseY) {
        int tx = x - TAB_GAP - TAB_W;
        SkyStyle.drawPanel(g, body, tx, y, tx + TAB_W, y + TAB_H);
        int bx = tx + (TAB_W - BAR_W) / 2, by = y + BAR_PAD, barH = TAB_H - BAR_PAD * 2;

        // Same bevel as the item slots
        g.fill(bx - 1, by - 1, bx + BAR_W + 1, by + barH + 1, 0xFF373737);
        g.fill(bx, by, bx + BAR_W + 1, by + barH + 1, 0xFFFFFFFF);
        g.fill(bx, by, bx + BAR_W, by + barH, mix(0xFF8B8B8B, 0xFF3A3F66, uiNight));

        float time = level().getGameTime() + a;
        shownCharge = FluidBar.ease(shownCharge, menu.charge() / (float) StarlightAltarBlock.MAX_CHARGE, minecraft.getDeltaTracker().getRealtimeDeltaTicks());

        // Brightens and dims while charging
        float glow = charging() ? 0.5f + 0.5f * Mth.sin(time * 0.1f) : 0;
        FluidBar.vertical(g, bx, by, BAR_W, barH, shownCharge, time, mix(0xFF9FFFD8, 0xFFFFFFFF, glow * 0.4f), 0xFF4A6BD9);

        // Overcharge rises as a gold liquid over the full bar, against the most it could ever hold (four lenses on a full moon)
        shownOvercharge = FluidBar.ease(shownOvercharge, menu.overcharge() / (float) StarlightAltarBlock.MAX_OVERCHARGE,
                minecraft.getDeltaTracker().getRealtimeDeltaTicks());
        FluidBar.vertical(g, bx, by, BAR_W, barH, shownOvercharge, time + 37, mix(0xFFFFE680, 0xFFFFFFFF, glow * 0.4f), 0xFFE08A20);
        hoveringBar = mouseX >= bx - 1 && mouseX < bx + BAR_W + 1 && mouseY >= by - 1 && mouseY < by + barH + 1;
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        super.extractTooltip(g, mouseX, mouseY);
        if (hoveringBar) drawChargeTooltip(g, mouseX, mouseY);
    }

    // Night-sky card with a gold frame: title, amount, a mini bar, and the current rate
    // Gold-framed night card with twinkling corners, like the item tooltips' starlight style
    private void drawStarlightCard(GuiGraphicsExtractor g, int tx, int ty, int w, int h) {
        g.fill(tx - 1, ty - 1, tx + w + 1, ty + h + 1, 0xFF0A0C1C);
        g.fill(tx, ty, tx + w, ty + h, 0xFFE8C060);
        g.fillGradient(tx + 1, ty + 1, tx + w - 1, ty + h - 1, mix(0xF0303A70, 0xF0141A3C, uiNight), mix(0xF0504070, 0xF0080B24, uiNight));

        float time = level().getGameTime();
        int[][] corners = {{tx + 2, ty + 2}, {tx + w - 3, ty + 2}, {tx + 2, ty + h - 3}, {tx + w - 3, ty + h - 3}};

        for (int i = 0; i < corners.length; i++) {
            int alpha = (int) (160 + 95 * Mth.sin(time * 0.15f + i * 1.6f));
            g.fill(corners[i][0], corners[i][1], corners[i][0] + 1, corners[i][1] + 1, ARGB.color(alpha, 0xFFF4C0));
        }
    }

    // Vanilla's tooltip look: near-black with rounded-off corners and a purple gradient border
    private static void drawVanillaCard(GuiGraphicsExtractor g, int tx, int ty, int w, int h) {
        int bg = 0xF0100010, top = 0x505000FF, bottom = 0x5028007F;

        g.fill(tx, ty - 1, tx + w, ty, bg);
        g.fill(tx, ty + h, tx + w, ty + h + 1, bg);
        g.fill(tx - 1, ty, tx, ty + h, bg);
        g.fill(tx + w, ty, tx + w + 1, ty + h, bg);
        g.fill(tx, ty, tx + w, ty + h, bg);
        g.fill(tx, ty, tx + w, ty + 1, top);
        g.fill(tx, ty + h - 1, tx + w, ty + h, bottom);
        g.fillGradient(tx, ty + 1, tx + 1, ty + h - 1, top, bottom);
        g.fillGradient(tx + w - 1, ty + 1, tx + w, ty + h - 1, top, bottom);
    }

    private void drawChargeTooltip(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        Component title = Component.translatable("container.sam.starlight_altar.charge_title");
        Component amount = Component.translatable("container.sam.starlight_altar.charge", menu.charge(), StarlightAltarBlock.MAX_CHARGE);
        Component rate = charging()
                ? Component.translatable("container.sam.starlight_altar.rate",
                        StarlightAltarBlock.boostedRate(StarlightAltarBlock.CHARGE_RATE[moonPhase().index()], menu.lenses()), moonName())
                : StarlightAltarBlock.isDrainTime(level())
                ? Component.translatable("container.sam.starlight_altar.drain_rate", StarlightAltarBlock.DRAIN_RATE)
                : Component.translatable("container.sam.starlight_altar.not_charging");

        // Overcharge lines only once a lens is set up or some overcharge is left
        boolean over = menu.lenses() > 0 || menu.overcharge() > 0;
        Component overAmount = Component.translatable("container.sam.starlight_altar.overcharge", menu.overcharge(), menu.overchargeCap());
        Component lensLine = Component.translatable("container.sam.starlight_altar.lenses", menu.lenses());
        int w = Math.max(font.width(title), Math.max(font.width(amount), font.width(rate))) + 12;
        if (over) w = Math.max(w, Math.max(font.width(overAmount), font.width(lensLine)) + 12);

        int h = over ? 70 : 46;
        int tx = Math.min(mouseX + 12, width - w - 4), ty = Math.max(4, Math.min(mouseY - 12, height - h - 4));

        g.nextStratum();

        if (ClientConfig.CUSTOM_TOOLTIP_BACKGROUND.get()) {
            drawStarlightCard(g, tx, ty, w, h);
        } else {
            drawVanillaCard(g, tx, ty, w, h);
        }

        g.text(font, title, tx + 6, ty + 5, 0xFFFFE6A0, true);
        g.text(font, amount, tx + 6, ty + 17, 0xFF9FFFD8, true);
        int barX0 = tx + 6, barX1 = tx + w - 6, barY = ty + 28;
        g.fill(barX0, barY, barX1, barY + 3, 0xFF1A1E3A);
        int fill = Math.round((barX1 - barX0) * menu.charge() / (float) StarlightAltarBlock.MAX_CHARGE);
        if (fill > 0) g.fillGradient(barX0, barY, barX0 + fill, barY + 3, 0xFF9FFFD8, 0xFF4A6BD9);

        g.text(font, rate, tx + 6, ty + 35, 0xFFC8D0F0, false);

        if (over) {
            g.text(font, overAmount, tx + 6, ty + 47, 0xFFFFD36A, true);
            g.text(font, lensLine, tx + 6, ty + 59, 0xFFC8D0F0, false);
        }
    }

    // Gold-framed button that glows when the infusion can start and brightens on hover, dim and inert otherwise
    // The charge bar's tab sits outside the panel, clicks on it shouldn't drop the held item
    @Override
    protected boolean hasClickedOutside(double mx, double my, int xo, int yo) {
        boolean onTab = mx >= xo - TAB_GAP - TAB_W && mx < xo - TAB_GAP && my >= yo && my < yo + TAB_H;
        return !onTab && super.hasClickedOutside(mx, my, xo, yo);
    }

    private boolean charging() {
        return menu.skyOpen() && StarlightAltarBlock.isChargeTime(level());
    }

    private MoonPhase moonPhase() {
        return level().environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, minecraft.player.position());
    }

    private Component moonName() {
        return Component.translatable("container.sam.starlight_altar.moon." + moonPhase().getSerializedName());
    }

    private Component status() {
        switch (menu.status()) {
            case StarlightAltarBlockEntity.STATUS_COMPLETE -> {
                return Component.translatable("container.sam.starlight_altar.complete");
            }
            case StarlightAltarBlockEntity.STATUS_FAILED -> {
                return Component.translatable("container.sam.starlight_altar.failed");
            }
            case StarlightAltarBlockEntity.STATUS_INTERRUPTED -> {
                return Component.translatable("container.sam.starlight_altar.interrupted");
            }
            case StarlightAltarBlockEntity.STATUS_INFUSING -> {
                return Component.translatable("container.sam.starlight_altar.infusing");
            }
            case StarlightAltarBlockEntity.STATUS_READY -> {
                return Component.translatable("container.sam.starlight_altar.ready");
            }
            case StarlightAltarBlockEntity.STATUS_NEEDS_CHARGE -> {
                return Component.translatable("container.sam.starlight_altar.needs_charge", menu.cost());
            }
            case StarlightAltarBlockEntity.STATUS_OUTPUT_FULL -> {
                return Component.translatable("container.sam.starlight_altar.output_full");
            }
            default -> {
            }
        }

        // Full: nothing left to do but wait for an infusion (until it starts fading at 5 AM)
        if (charging() && menu.charge() >= StarlightAltarBlock.MAX_CHARGE && menu.overcharge() < menu.overchargeCap()) {
            return Component.translatable("container.sam.starlight_altar.overcharging");
        }

        if (menu.charge() >= StarlightAltarBlock.MAX_CHARGE && !StarlightAltarBlock.isDrainTime(level())) {
            return Component.translatable("container.sam.starlight_altar.waiting");
        }

        if (!menu.skyOpen()) return Component.translatable("container.sam.starlight_altar.no_sky");
        if (charging()) return Component.translatable("container.sam.starlight_altar.charging");
        if (StarlightAltarBlock.isDrainTime(level()) && menu.charge() > 0) return Component.translatable("container.sam.starlight_altar.fading");

        return null;
    }

    private static String clock(long t) {
        int hour = (int) ((t / 1000 + 6) % 24);
        int minute = (int) (t % 1000 * 60 / 1000);
        return String.format("%d:%02d %s", hour % 12 == 0 ? 12 : hour % 12, minute, hour < 12 ? "AM" : "PM");
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int col = SkyStyle.labelColor(body);

        g.text(font, title, titleLabelX, titleLabelY - 1, col, false);
        g.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, col, false);
    }
}
