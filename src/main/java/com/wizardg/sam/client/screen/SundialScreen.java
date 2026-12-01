package com.wizardg.sam.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.wizardg.sam.SAM;
import com.wizardg.sam.block.SundialBlock;
import com.wizardg.sam.network.SundialTurnPayload;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.MoonPhase;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

// A large sundial face showing the live sky (drawSky). Dragging the sun or moon picks a time, which the sky then previews,
// while a notch on the rim marks the real time. The button turns the sundial forward to it (up to a full day)
public class SundialScreen extends Screen {
    private static final Identifier FACE = Identifier.fromNamespaceAndPath(SAM.MODID, "textures/gui/sundial_face.png");
    private static final int W = 176, H = 212, DIAL = 140, DIAL_TOP = 20;

    // Targets snap to 5 in-game minutes
    private static final float SNAP = 1000 / 12f;

    // The sky's radius inside the rim, and how far from the center the sun and moon travel
    private static final int SKY_R = 60, ORBIT = 42;

    // How far the sky is actually filled: past SKY_R, under the rim
    private static final int FILL_R = SKY_R + 2;

    // How close a click must be to the moon to pick it up
    private static final int GRAB = 8;

    // Radius of the real-time notch: on the rim's inner edge
    private static final int NOW_MARK = 58;

    // Stars above the horizon (x, height above it), fixed so they twinkle in place
    private static final int[][] DIAL_STARS = stars();

    private static int[][] stars() {
        Random random = new Random(24000);
        int[][] stars = new int[34][];

        for (int i = 0; i < stars.length; i++) {
            int x, y;
            do {
                x = random.nextInt(2 * SKY_R) - SKY_R;
                y = 2 + random.nextInt(SKY_R);
            } while (x * x + y * y > (SKY_R - 4) * (SKY_R - 4));

            stars[i] = new int[]{x, y};
        }

        return stars;
    }

    private final BlockPos pos;
    private int left, top;
    private float night;
    private int body;

    // Day clock tick the hand was dragged to, or -1 while it follows the time
    private int target = -1;
    private boolean dragging;

    // Dragging the moon: the time is where the sun would be, opposite it
    private boolean draggingMoon;
    private StarButton turnButton;

    public SundialScreen(BlockPos pos) {
        super(Component.translatable("block.sam.sundial"));
        this.pos = pos;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        turnButton = addRenderableWidget(new StarButton(left + (W - 100) / 2, top + H - 22, 100, 16,
                Component.translatable("screen.sam.sundial.turn"), this::turn, () -> night));
    }

    private Level level() {
        return minecraft.level;
    }

    private int now() {
        return (int) Math.floorMod(level().getDefaultClockTime(), 24000L);
    }

    private boolean hasSun() {
        return level().dimensionType().defaultClock().isPresent();
    }

    // Forward from now to the target. Landing on the current time means a whole day
    private int skip() {
        int skip = Math.floorMod(target - now(), 24000);
        return skip == 0 ? 24000 : skip;
    }

    private void turn() {
        if (target < 0) return;

        ClientPacketDistributor.sendToServer(new SundialTurnPayload(pos, target));
        // Let the hand follow the time again, so it can be seen racing round to the target
        target = -1;
    }

    @Override
    public void tick() {
        // Closes if the sundial is broken or the player walks away
        if (!(level().getBlockState(pos).getBlock() instanceof SundialBlock) || !minecraft.player.isWithinBlockInteractionRange(pos, 1.0)) {
            onClose();
            return;
        }

        turnButton.active = target >= 0 && hasSun() && SundialBlock.ready(minecraft.player, level());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int centerX() {
        return left + W / 2;
    }

    private int centerY() {
        return top + DIAL_TOP + DIAL / 2;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && onDial(event.x(), event.y()) && hasSun()) {
            // Grabbing the moon (only while it's up) drags it, anywhere else, the sun is dragged, which is the hand's direction
            float[] moon = body(skyTime(), true);
            draggingMoon = moon[1] < centerY() && Math.hypot(event.x() - moon[0], event.y() - moon[1]) <= GRAB;
            dragging = true;
            aimAt(event.x(), event.y());
            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging) {
            aimAt(event.x(), event.y());
            return true;
        }

        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    private boolean onDial(double mx, double my) {
        double r = Math.hypot(mx - centerX(), my - centerY());
        return r <= DIAL / 2.0;
    }

    // Inverse of the hand's direction, a = 0 at 6 AM
    private void aimAt(double mx, double my) {
        double a = Math.atan2(-(my - centerY()), -(mx - centerX()));
        int steps = (int) Math.round(a / Mth.TWO_PI * 24000 / SNAP);
        target = Math.floorMod(Math.round(steps * SNAP) + (draggingMoon ? 12000 : 0), 24000);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        super.extractBackground(g, mouseX, mouseY, a);

        int now = now();
        night = SkyStyle.uiNight(now);
        body = SkyStyle.body(night, SkyStyle.uiDusk(now));
        SkyStyle.drawPanel(g, body, left, top, left + W, top + H);

        int x0 = left + (W - DIAL) / 2, y0 = top + DIAL_TOP;
        drawSky(g, skyTime(), a);

        // The gold rim and hour marks, over the sky's edge
        g.blit(texture(FACE), smooth(), x0, y0, x0 + DIAL, y0 + DIAL, 0, 1, 0, 1);

        // The real time as a bright notch on the rim, since the sun and moon show the chosen time once one is set
        float angle = now / 24000f * Mth.TWO_PI;
        int nx = centerX() - Math.round(Mth.cos(angle) * NOW_MARK), ny = centerY() - Math.round(Mth.sin(angle) * NOW_MARK);
        g.fill(nx - 2, ny - 2, nx + 3, ny + 3, 0xFF3A2A10);
        g.fill(nx - 1, ny - 1, nx + 2, ny + 2, 0xFFFFF6D0);
    }

    // The sky shows the chosen time while one is set, so dragging the sun or moon previews it
    private int skyTime() {
        return target >= 0 ? target : now();
    }

    // Where the sun (or the moon, opposite it) is drawn at `time`, along the hand's direction (-cos, -sin)
    private float[] body(int time, boolean moon) {
        float angle = time / 24000f * Mth.TWO_PI, r = moon ? -ORBIT : ORBIT;
        return new float[]{centerX() - Mth.cos(angle) * r, centerY() - Mth.sin(angle) * r};
    }

    // The moon's phase at the shown time. Minecraft works it out from the clock, so a chosen time past the next 6 AM shows the next night's moon
    private int moonPhase() {
        int phase = level().environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, minecraft.player.position()).index();
        if (target < 0) return phase;

        long clock = level().getDefaultClockTime();
        long days = Math.floorDiv(clock + skip(), 24000L) - Math.floorDiv(clock, 24000L);
        return (int) Math.floorMod(phase + days, MoonPhase.COUNT);
    }

    // The face is the sky at `now`, cut by a horizon through the 6 AM and 6 PM marks above it
    private void drawSky(GuiGraphicsExtractor g, int now, float a) {
        int cx = centerX(), cy = centerY();
        float skyNight = SkyStyle.night(now), dusk = SkyStyle.dusk(now);
        float time = level().getGameTime() + a;
        int zenith = SkyStyle.mix(0xFF4A8FD9, 0xFF080B24, skyNight);
        int horizon = SkyStyle.mix(SkyStyle.mix(0xFFA8D4F5, 0xFF1C2350, skyNight), 0xFFF0804A, dusk * 0.8f);

        for (int dy = -FILL_R; dy < FILL_R; dy++) {
            int w = (int) Math.ceil(Math.sqrt(FILL_R * FILL_R - (dy + 0.5f) * (dy + 0.5f)));
            float depth = Math.min(1, Math.abs(dy) / (float) SKY_R);

            int col;
            if (dy < 0) {
                col = SkyStyle.mix(zenith, horizon, 1 - depth);
            } else {
                // The mirrored sky, deepening away from the shore, with faint ripples drifting down
                col = SkyStyle.mix(SkyStyle.mix(zenith, horizon, 1 - depth), 0xFF0A1830, 0.35f + 0.35f * depth);
                if (Math.floorMod(dy - (int) (time * 0.1f), 7) == 0) col = SkyStyle.mix(col, 0xFFFFFFFF, 0.08f);
            }

            g.fill(cx - w, cy + dy, cx + w, cy + dy + 1, col);
        }

        for (int i = 0; i < DIAL_STARS.length; i++) {
            float twinkle = 0.6f + 0.4f * Mth.sin(time * 0.08f + i * 1.7f);
            int alpha = (int) (skyNight * twinkle * 255);
            if (alpha < 8) continue;

            int sx = cx + DIAL_STARS[i][0], sy = cy - DIAL_STARS[i][1];
            g.fill(sx, sy, sx + 1, sy + 1, ARGB.color(alpha, 0xFFFFF0));
            g.fill(sx, 2 * cy - sy, sx + 1, 2 * cy - sy + 1, ARGB.color(alpha / 4, 0xFFFFF0));
        }

        float[] sun = body(now, false);
        int sunX = (int) sun[0], sunY = (int) sun[1];
        int moonX = 2 * cx - sunX, moonY = 2 * cy - sunY;

        // Above the horizon only, whichever is up glints on the water below it
        g.enableScissor(cx - SKY_R, cy - SKY_R, cx + SKY_R, cy);
        SkyStyle.sun(g, sunX, sunY);
        SkyStyle.moon(g, moonX, moonY, moonPhase());
        g.disableScissor();

        g.enableScissor(cx - SKY_R, cy + 1, cx + SKY_R, cy + SKY_R);
        glint(g, sunX, 2 * cy - sunY, 0x66FFE680, time);
        glint(g, moonX, 2 * cy - moonY, 0x40DCE3F0, time);
        g.disableScissor();

        g.fill(cx - SKY_R, cy, cx + SKY_R, cy + 1, SkyStyle.mix(horizon, 0xFFFFFFFF, 0.35f));
    }

    // A reflection broken into a few shimmering strokes
    private static void glint(GuiGraphicsExtractor g, int x, int y, int col, float time) {
        for (int k = -2; k <= 2; k++) {
            int half = 5 - Math.abs(k) + Math.round(Mth.sin(time * 0.15f + k) * 1.5f);
            g.fill(x - half, y + k * 2, x + half, y + k * 2 + 1, col);
        }
    }

    private GpuTextureView texture(Identifier id) {
        return minecraft.getTextureManager().getTexture(id).getTextureView();
    }

    // GUI textures are sampled per pixel by default. Linear filtering keeps the large face and rotated hand smooth
    private static GpuSampler smooth() {
        return RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        super.extractRenderState(g, mouseX, mouseY, a);

        int col = SkyStyle.labelColor(body);
        label(g, title, top + 7, col);
        label(g, status(), top + DIAL_TOP + DIAL + 9, col);
    }

    // Centered by default, and shadowed only when the text is light (night), since a shadow muddies dark text on the day panel
    private void label(GuiGraphicsExtractor g, Component text, int y, int col) {
        g.text(font, text, centerX() - font.width(text) / 2, y, col, col == SkyStyle.LIGHT_TEXT);
    }

    private Component status() {
        if (!hasSun()) return Component.translatable("block.sam.sundial.no_sun");

        if (!SundialBlock.ready(minecraft.player, level())) {
            long seconds = (SundialBlock.cooldownLeft(minecraft.player, level()) + 19) / 20;
            return Component.translatable("screen.sam.sundial.resting", String.format("%d:%02d", seconds / 60, seconds % 60));
        }

        if (target < 0) return Component.translatable("screen.sam.sundial.drag");

        int skip = skip();
        int minutes = Math.round(skip * 60 / 1000f);
        return Component.translatable("screen.sam.sundial.target", SundialBlock.clock(target), minutes / 60, minutes % 60);
    }
}
