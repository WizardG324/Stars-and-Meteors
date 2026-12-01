package com.wizardg.sam.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wizardg.sam.SAM;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

// Translucent full-bright ribbons of light along a path, shared by the altar's threads, the lens beams and the Star Arrow's trail
public final class Streaks {
    public static final RenderType TYPE = RenderTypes.beaconBeam(Identifier.fromNamespaceAndPath(SAM.MODID, "textures/entity/altar_streak.png"), true);
    public static final Vector3f UP = new Vector3f(0, 1, 0);
    private static final Vector3f EAST = new Vector3f(1, 0, 0);
    private static final int FULL_BRIGHT = 0xF000F0;

    private Streaks() {}

    // Two crossed double-sided strips along the points, so the ribbon reads as 3D from any angle.
    // Width and color run from the first point to the last
    public static void strips(PoseStack.Pose pose, VertexConsumer buffer, Vector3f[] center, int[] color,
                              float startWidth, float endWidth, float alphaScale) {
        int last = center.length - 1;
        Vector3f[][] sides = new Vector3f[2][last + 1];

        for (int k = 0; k <= last; k++) {
            Vector3f tangent = new Vector3f(center[Math.min(k + 1, last)]).sub(center[Math.max(k - 1, 0)]).normalize();
            float width = Mth.lerp(k / (float) last, startWidth, endWidth);
            Vector3f side1 = new Vector3f(tangent).cross(UP);

            // Straight up or down there's no sideways from UP, so take east instead
            if (side1.lengthSquared() < 1.0E-6f) side1 = new Vector3f(tangent).cross(EAST);

            side1.normalize();
            sides[0][k] = side1.mul(width, new Vector3f());
            sides[1][k] = new Vector3f(tangent).cross(side1).normalize().mul(width);
        }

        for (Vector3f[] side : sides) {
            for (int k = 0; k < last; k++) {
                int c0 = scaleAlpha(color[k], alphaScale), c1 = scaleAlpha(color[k + 1], alphaScale);

                Vector3f a1 = new Vector3f(center[k]).add(side[k]), a2 = new Vector3f(center[k]).sub(side[k]);
                Vector3f b1 = new Vector3f(center[k + 1]).add(side[k + 1]), b2 = new Vector3f(center[k + 1]).sub(side[k + 1]);
                vertex(pose, buffer, a1, 0, 0.5f, c0);
                vertex(pose, buffer, b1, 0, 0.5f, c1);
                vertex(pose, buffer, b2, 1, 0.5f, c1);
                vertex(pose, buffer, a2, 1, 0.5f, c0);
                vertex(pose, buffer, a2, 1, 0.5f, c0);
                vertex(pose, buffer, b2, 1, 0.5f, c1);
                vertex(pose, buffer, b1, 0, 0.5f, c1);
                vertex(pose, buffer, a1, 0, 0.5f, c0);
            }
        }
    }

    private static int scaleAlpha(int color, float scale) {
        return ARGB.color((int) (ARGB.alpha(color) * scale), color);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, Vector3f pos, float u, float v, int color) {
        buffer.addVertex(pose, pos.x, pos.y, pos.z)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_BRIGHT)
                .setNormal(pose, 0, 1, 0);
    }
}
