package com.wizardg.sam.client.renderer;

import com.wizardg.sam.block.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wizardg.sam.SAM;
import com.wizardg.sam.block.DenseReflectingLensBlock;
import com.wizardg.sam.block.StarlightAltarBlock;
import com.wizardg.sam.block.entity.StarlightAltarBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

// A live sky dial on the altar's inlay, plus translucent streaks of light pulled down into it, faint by day and bright at night,
// and while charging a straight streak from each aimed lens down into the dial
public class StarlightAltarRenderer implements BlockEntityRenderer<StarlightAltarBlockEntity, StarlightAltarRenderer.State> {
    private static final Identifier DIAL = Identifier.fromNamespaceAndPath(SAM.MODID, "textures/entity/altar_dial.png");
    private static final int STREAKS = 7;
    private static final int FULL_BRIGHT = 0xF000F0;

    public StarlightAltarRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static class State extends BlockEntityRenderState {
        float time;
        float night;
        float dusk;

        // 0 at sunrise, PI/2 at noon, PI at sunset
        float sunAngle;
        int moonPhase;
        float facing;
        boolean sky;

        // Lens corners (StarlightAltarBlock.lensPos) currently focusing light into the altar
        final boolean[] lenses = new boolean[StarlightAltarBlock.LENS_COUNT];
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(StarlightAltarBlockEntity be, State state, float partialTicks, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, camera, breakProgress);

        Level level = be.getLevel();
        state.time = level.getGameTime() + partialTicks;
        state.sky = level.canSeeSky(be.getBlockPos().above());
        long t = Math.floorMod(level.getDefaultClockTime(), 24000L);

        state.sunAngle = t / 24000f * Mth.TWO_PI;
        state.facing = be.getBlockState().getValue(StarlightAltarBlock.FACING).toYRot();
        state.moonPhase = level.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, be.getBlockPos()).index();
        float sunHeight = Mth.sin(state.sunAngle);

        state.night = 1 - Mth.clamp(sunHeight * 2 + 0.5f, 0, 1);
        state.dusk = Mth.clamp(1 - Math.abs(sunHeight) * 4, 0, 1);
        boolean charging = state.sky && StarlightAltarBlock.isChargeTime(level);

        for (int i = 0; i < state.lenses.length; i++) {
            BlockPos lens = StarlightAltarBlock.lensPos(be.getBlockPos(), i);
            BlockState lensState = level.getBlockState(lens);
            state.lenses[i] = charging && lensState.is(ModBlocks.DENSE_REFLECTING_LENS.get())
                    && lensState.getValue(DenseReflectingLensBlock.AIM) != DenseReflectingLensBlock.Aim.NONE && level.canSeeSky(lens.above());
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        // The dial is laid out facing south. Turn it so its horizon faces the altar's FACING
        pose.pushPose();
        pose.rotateAround(Axis.YP.rotationDegrees(-state.facing), 0.5f, 0, 0.5f);
        collector.submitCustomGeometry(pose, RenderTypes.beaconBeam(DIAL, false), (p, buffer) -> sky(state, p, buffer));
        collector.submitCustomGeometry(pose, RenderTypes.beaconBeam(DIAL, true), (p, buffer) -> sprites(state, p, buffer));
        pose.popPose();

        if (!state.sky) return;

        // Night streaks shade from aurora mint at the top to pale blue at the altar
        int dayRgb = ARGB.srgbLerp(state.dusk * 0.7f, 0xFFFFE9A0, 0xFFFFA060);
        int topRgb = ARGB.srgbLerp(state.night, dayRgb, 0xFF9FFFD8);
        int bottomRgb = ARGB.srgbLerp(state.night, dayRgb, 0xFFC8D8FF);
        float baseAlpha = Mth.lerp(state.night, 0.05f, 0.7f);

        collector.submitCustomGeometry(pose, Streaks.TYPE, (p, buffer) -> {
            for (int i = 0; i < state.lenses.length; i++) {
                if (!state.lenses[i]) continue;

                BlockPos offset = StarlightAltarBlock.lensPos(BlockPos.ZERO, i);
                Vector3f lens = new Vector3f(offset.getX() + 0.5f, offset.getY() + 0.5f, offset.getZ() + 0.5f);
                incoming(p, buffer, lens, new Vector3f(offset.getX(), 0, offset.getZ()).normalize(), state.time, i);
                lensBeam(p, buffer, lens, state.time, i);
            }

            for (int i = 0; i < STREAKS; i++) {
                // Each thread comes now and then on its own cycle, so they don't come and go together
                float life = (state.time + i * 397) % (THREAD_PERIOD + i * 137);
                if (life < THREAD_LIFE) thread(p, buffer, i, state.time, life / THREAD_LIFE, baseAlpha, topRgb, bottomRgb);
            }
        });

        // A soft glow pulsing on each lens where the light passes through it
        for (int i = 0; i < state.lenses.length; i++) {
            if (!state.lenses[i]) continue;

            BlockPos offset = StarlightAltarBlock.lensPos(BlockPos.ZERO, i);
            float size = 1.3f + 0.15f * Mth.sin(state.time * 0.06f + i * 1.9f);
            pose.pushPose();
            pose.translate(offset.getX() + 0.5f, offset.getY() + 0.5f, offset.getZ() + 0.5f);
            pose.mulPose(camera.orientation);
            collector.submitCustomGeometry(pose, StarFisherHookRenderer.GLOW, (p, buffer) -> StarFisherHookRenderer.quad(buffer, p, size, LENS_GLOW));
            pose.popPose();
        }
    }

    private static final int LENS_GLOW = 0xFFC8DCFF;
    // Dial inside the inlay's gold border, in block units, laid out for FACING south. Read from that side it matches the altar screen's sky
    // window: horizon and ground along the south edge, sun rising on the left, peaking north, setting on the right.
    private static final float DIAL_MIN = 4.5f / 16, DIAL_MAX = 11.5f / 16, DIAL_MID = 0.5f, DIAL_Y = 16.01f / 16;
    private static final float HORIZON = DIAL_MAX - 1.2f / 16, ARC_X = 2.4f / 16, ARC_Z = 4.6f / 16;
    private static final float SUN = 1.05f / 16, MOON = 0.95f / 16, STAR = 0.6f / 16;
    // Star positions in pixels from the dial's center, all above the horizon
    private static final float[][] STARS = {{-2.4f, -1.6f}, {1.8f, -2.5f}, {2.6f, 0.4f}, {-1.4f, 1.3f}, {0.4f, -0.2f},
            {-2.8f, -0.4f}, {1.2f, 1.6f}, {-0.6f, -2.9f}};

    private static void sky(State s, PoseStack.Pose p, VertexConsumer b) {
        int top = ARGB.srgbLerp(s.night, 0xFF4A8FD9, 0xFF080B24);
        int bottom = ARGB.srgbLerp(s.dusk * 0.8f, ARGB.srgbLerp(s.night, 0xFFA8D4F5, 0xFF1C2350), 0xFFF0804A);
        quad(p, b, DIAL_MIN, DIAL_MIN, DIAL_MAX, HORIZON, DIAL_Y, 0.02f, 0.23f, top, bottom);
        // Ground sits above the sprites, so the sun and moon sink behind it
        int ground = ARGB.srgbLerp(s.night, 0xFF5E8C3A, 0xFF141A22);
        quad(p, b, DIAL_MIN, HORIZON, DIAL_MAX, DIAL_MAX, DIAL_Y + 0.002f, 0.02f, 0.23f, ground, ground);
    }

    private static void sprites(State s, PoseStack.Pose p, VertexConsumer b) {
        for (int i = 0; i < STARS.length; i++) {
            float twinkle = 0.6f + 0.4f * Mth.sin(s.time * 0.08f + i * 1.7f);
            float a = s.night * twinkle;
            if (a > 0.03f) sprite(p, b, DIAL_MID + STARS[i][0] / 16, DIAL_MID + STARS[i][1] / 16, STAR, DIAL_Y + 0.0005f, 3,
                    ARGB.color((int) (a * 255), 0xFFFFF0));
        }

        float sunX = DIAL_MID - Mth.cos(s.sunAngle) * ARC_X, sunZ = HORIZON - Mth.sin(s.sunAngle) * ARC_Z;
        float sunA = setting(sunZ, SUN);
        if (sunA > 0) sprite(p, b, sunX, sunZ, SUN * (1 + 0.05f * Mth.sin(s.time * 0.08f)), DIAL_Y + 0.001f, 1, ARGB.white(sunA));

        float moonX = DIAL_MID + Mth.cos(s.sunAngle) * ARC_X, moonZ = HORIZON + Mth.sin(s.sunAngle) * ARC_Z;
        float moonA = setting(moonZ, MOON);
        if (moonA <= 0) return;
        // Phase: the moon is drawn as a lit part and a dark-tinted part side by side (not overlaid, since translucent
        // quads get re-sorted by view angle). 0 = full, 4 = new; waning (1-3) darkens from the right, waxing (5-7) from the left
        float disc = MOON * 4.5f / 8;
        float shadow = 2 * disc * (s.moonPhase <= 4 ? s.moonPhase : 8 - s.moonPhase) / 4f;
        float y = DIAL_Y + 0.001f;
        int lit = ARGB.white(moonA), dark = ARGB.color((int) (moonA * 255), 0x2E3448);
        float left = moonX - MOON, right = moonX + MOON;
        if (s.moonPhase <= 4) {
            // Full and new moons are whole, so neither edge's glow gets the wrong tint
            float split = s.moonPhase == 0 ? right : s.moonPhase == 4 ? left : moonX + disc - shadow;
            if (split > left) crop(p, b, moonX, moonZ, MOON, y, 2, left, split, lit);
            if (split < right) crop(p, b, moonX, moonZ, MOON, y, 2, split, right, dark);
        } else {
            float split = moonX - disc + shadow;
            crop(p, b, moonX, moonZ, MOON, y, 2, left, split, dark);
            crop(p, b, moonX, moonZ, MOON, y, 2, split, right, lit);
        }
    }

    // Fades a body out over its last pixel of descent, before its glow would hang past the dial's edge
    private static float setting(float z, float half) {
        return Mth.clamp((DIAL_MAX - half - z) * 16, 0, 1);
    }

    // One 16px slot of the dial sheet (four slots across), centered at x/z
    private static void sprite(PoseStack.Pose p, VertexConsumer b, float x, float z, float half, float y, int slot, int color) {
        crop(p, b, x, z, half, y, slot, x - half, x + half, color);
    }

    // The part of a sprite between xa and xb, with its texture cropped to match
    private static void crop(PoseStack.Pose p, VertexConsumer b, float x, float z, float half, float y, int slot,
                             float xa, float xb, int color) {
        float u0 = slot * 0.25f + (xa - x + half) / (2 * half) * 0.25f, u1 = slot * 0.25f + (xb - x + half) / (2 * half) * 0.25f;
        quad(p, b, xa, z - half, xb, z + half, y, u0, u1, color, color);
    }

    // Up-facing quad; color runs from c0 on the z0 (north) edge to c1 on the z1 edge
    private static void quad(PoseStack.Pose p, VertexConsumer b, float x0, float z0, float x1, float z1, float y,
                             float u0, float u1, int c0, int c1) {
        dialVertex(p, b, x0, y, z0, u0, 0, c0);
        dialVertex(p, b, x0, y, z1, u0, 1, c1);
        dialVertex(p, b, x1, y, z1, u1, 1, c1);
        dialVertex(p, b, x1, y, z0, u1, 0, c0);
    }

    private static void dialVertex(PoseStack.Pose p, VertexConsumer b, float x, float y, float z, float u, float v, int color) {
        b.addVertex(p, x, y, z)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_BRIGHT)
                .setNormal(p, 0, 1, 0);
    }

    private static final int SEGMENTS = 32;
    // Ticks a thread takes to grow down into the altar and be drawn in after it, and the base cycle between threads
    private static final float THREAD_LIFE = 220, THREAD_PERIOD = 900;

    // A thin wavy thread of light spiralling down from high above and sinking into the altar through the dial: a bright
    // core inside a faint halo, with waves and pulses traveling down it. Over its life (0-1) the head grows down from
    // the sky into the altar, then the tail follows it in until the whole thread is gone. Two crossed strips per layer so it reads as 3D from any angle.
    private static void thread(PoseStack.Pose pose, VertexConsumer buffer, int i, float time, float life, float alpha, int topRgb, int bottomRgb) {
        float head = ease(Mth.clamp(life / 0.55f, 0, 1)), tail = ease(Mth.clamp((life - 0.45f) / 0.55f, 0, 1));
        float seed = i * 1.9f;
        float startAngle = i / (float) STREAKS * Mth.TWO_PI + time * 0.003f;
        float startRadius = 1.1f + 0.4f * Mth.sin(i * 2.3f);
        float startY = 3.0f + 0.6f * Mth.sin(i * 1.7f);
        float turns = 0.6f + 0.25f * Mth.sin(i * 3.1f);

        Vector3f[] center = new Vector3f[SEGMENTS + 1];
        int[] color = new int[SEGMENTS + 1];
        for (int k = 0; k <= SEGMENTS; k++) {
            float s = k / (float) SEGMENTS;
            // Waves travel down the thread (phase falls with time) and calm as it nears the altar
            float flow = s * 8 - time * 0.04f + seed;
            float calm = 1 - s * 0.7f;
            float radius = startRadius * (float) Math.pow(1 - s, 1.4) * (1 + 0.15f * calm * Mth.sin(flow));
            float angle = startAngle + s * turns * Mth.TWO_PI + 0.2f * calm * Mth.sin(flow * 0.7f + 1.3f);
            // Ends just below the dial so it looks like it sinks into the altar
            float y = Mth.lerp(s, startY, 0.9f) + 0.04f * calm * Mth.cos(flow);
            center[k] = new Vector3f(0.5f + Mth.cos(angle) * radius, y, 0.5f + Mth.sin(angle) * radius);
            // Bright pulses spaced a quarter of the thread apart, sliding down into the altar
            float d = ((s * 4 - time * 0.03f + i * 0.37f) % 1 + 1) % 1 - 0.5f;
            float glow = 0.4f + 0.6f * (float) Math.exp(-d * d / 0.02f);
            // Fade in from the top so the thread has no hard end
            // Soft head and tail; the head is let through once it has reached the altar
            float window = (head >= 1 ? 1 : Mth.clamp((head - s) * 10, 0, 1)) * Mth.clamp((s - tail) * 10, 0, 1);
            float a = alpha * glow * window * Mth.clamp(s * 6, 0, 1);
            color[k] = ARGB.color((int) (a * 255), ARGB.srgbLerp(s, topRgb, bottomRgb));
        }
        Streaks.strips(pose, buffer, center, color, 0.07f, 0.025f, 0.3f);
        Streaks.strips(pose, buffer, center, color, 0.022f, 0.01f, 1.0f);
    }

    // Refracted light from a lens into the dial, unlike the altar's single aurora threads: two thin strands, pale cyan and
    // lavender, twisting round each other in a double helix inside a faint wide glow, with bright motes sliding down to the
    // altar. The whole streak ripples with a wave traveling toward the altar; the wave and twist pinch to nothing at both ends
    private static void lensBeam(PoseStack.Pose pose, VertexConsumer buffer, Vector3f from, float time, int i) {
        Vector3f to = new Vector3f(0.5f, 0.95f, 0.5f);
        Vector3f dir = new Vector3f(to).sub(from).normalize();
        Vector3f side = new Vector3f(dir).cross(Streaks.UP).normalize();
        Vector3f lift = new Vector3f(side).cross(dir).normalize();
        Vector3f[] axis = new Vector3f[SEGMENTS + 1];
        Vector3f[][] strand = new Vector3f[2][SEGMENTS + 1];
        int[] glow = new int[SEGMENTS + 1];
        int[][] strandColor = new int[2][SEGMENTS + 1];
        for (int k = 0; k <= SEGMENTS; k++) {
            float s = k / (float) SEGMENTS;
            float pinch = Mth.sin(s * Mth.PI);
            float flow = s * 5 - time * 0.05f + i * 1.7f;
            axis[k] = new Vector3f(from).lerp(to, s)
                    .add(new Vector3f(side).mul(0.07f * pinch * Mth.sin(flow)))
                    .add(new Vector3f(lift).mul(0.04f * pinch * Mth.cos(flow * 0.8f + 0.9f)));
            float twist = s * 8 - time * 0.07f + i;
            float radius = 0.09f * pinch;
            for (int n = 0; n < 2; n++) {
                float angle = twist + n * Mth.PI;
                strand[n][k] = new Vector3f(axis[k])
                        .add(new Vector3f(side).mul(radius * Mth.cos(angle)))
                        .add(new Vector3f(lift).mul(radius * Mth.sin(angle)));
            }
            // Motes: short bright spots spaced a fifth of the streak apart, sliding toward the altar
            float d = ((s * 5 - time * 0.03f + i * 0.3f) % 1 + 1) % 1 - 0.5f;
            float mote = (float) Math.exp(-d * d / 0.004f);
            float fadeIn = Mth.clamp(s * 8, 0, 1);
            glow[k] = ARGB.color((int) (0.25f * fadeIn * 255), 0xBFD8FF);
            strandColor[0][k] = ARGB.color((int) ((0.3f + 0.4f * mote) * fadeIn * 255), ARGB.srgbLerp(mote, 0xFFB8F0FF, 0xFFFFFFFF));
            strandColor[1][k] = ARGB.color((int) ((0.3f + 0.4f * mote) * fadeIn * 255), ARGB.srgbLerp(mote, 0xFFD4BCFF, 0xFFFFFFFF));
        }
        Streaks.strips(pose, buffer, axis, glow, 0.26f, 0.14f, 0.3f);
        Streaks.strips(pose, buffer, strand[0], strandColor[0], 0.032f, 0.022f, 1.0f);
        Streaks.strips(pose, buffer, strand[1], strandColor[1], 0.032f, 0.022f, 1.0f);
    }

    // Light coming into a lens: just the faint wide glow of the lens beam, no strands or motes, falling from about 4.5
    // blocks up on the side away from the altar (out along `outward`), so the lens looks like it bends it toward the
    // altar. It ripples like the beam and fades in from nothing at the top
    private static void incoming(PoseStack.Pose pose, VertexConsumer buffer, Vector3f lens, Vector3f outward, float time, int i) {
        Vector3f from = new Vector3f(outward).mul(1.6f).add(lens).add(0, 4.5f, 0);
        Vector3f dir = new Vector3f(lens).sub(from).normalize();
        Vector3f side = new Vector3f(dir).cross(Streaks.UP).normalize();
        Vector3f lift = new Vector3f(side).cross(dir).normalize();
        Vector3f[] axis = new Vector3f[SEGMENTS + 1];
        int[] glow = new int[SEGMENTS + 1];
        for (int k = 0; k <= SEGMENTS; k++) {
            float s = k / (float) SEGMENTS;
            float pinch = Mth.sin(s * Mth.PI);
            float flow = s * 4 - time * 0.04f + i * 2.3f;
            axis[k] = new Vector3f(from).lerp(lens, s)
                    .add(new Vector3f(side).mul(0.1f * pinch * Mth.sin(flow)))
                    .add(new Vector3f(lift).mul(0.05f * pinch * Mth.cos(flow * 0.8f + 0.9f)));
            glow[k] = ARGB.color((int) (0.22f * Mth.clamp(s * 2.5f, 0, 1) * 255), 0xBFD8FF);
        }
        Streaks.strips(pose, buffer, axis, glow, 0.6f, 0.24f, 0.3f);
    }

    private static float ease(float x) {
        return x * x * (3 - 2 * x);
    }

    @Override
    public AABB getRenderBoundingBox(StarlightAltarBlockEntity be) {
        // Reaches the lens corners (3 out, 2 up) and the light coming down into them
        return new AABB(be.getBlockPos()).inflate(5, 0, 5).expandTowards(0, 8, 0);
    }
}
