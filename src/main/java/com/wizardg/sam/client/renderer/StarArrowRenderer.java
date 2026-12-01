package com.wizardg.sam.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wizardg.sam.SAM;
import com.wizardg.sam.entity.StarArrow;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.projectile.ArrowModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import java.util.ArrayList;
import java.util.List;
import org.joml.Vector3f;

// A glowing white arrow: the arrow model at full brightness with a soft warm glow behind its middle, trailing a yellow and white laser beam
public class StarArrowRenderer extends EntityRenderer<StarArrow, StarArrowRenderer.State> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(SAM.MODID, "textures/entity/projectiles/star_arrow.png");

    // The arrow model runs from x -12 to 4 (pixels, scaled 0.9), so its middle sits behind the entity's origin
    private static final float MIDDLE = -4 * 0.9f / 16;
    private static final int GLOW_COLOR = 0xFFFFF2C8;
    private final ArrowModel model;

    public StarArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ArrowModel(context.bakeLayer(ModelLayers.ARROW));
    }

    public static class State extends ArrowRenderState {
        // Trail points relative to the arrow's rendered position, the arrow itself first
        Vector3f[] trail = new Vector3f[0];
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(StarArrow arrow, State state, float partialTicks) {
        super.extractRenderState(arrow, state, partialTicks);

        state.xRot = arrow.getXRot(partialTicks);
        state.yRot = arrow.getYRot(partialTicks);
        state.shake = arrow.shakeTime - partialTicks;

        // The newest recorded position for this tick, ahead of where the arrow is drawn mid-tick, so it's skipped
        List<Vector3f> points = new ArrayList<>();

        points.add(new Vector3f());
        arrow.trail.stream().skip(1).forEach(p -> points.add(new Vector3f((float) (p.x - state.x), (float) (p.y - state.y), (float) (p.z - state.z))));
        state.trail = points.toArray(Vector3f[]::new);
    }

    @Override
    protected int getBlockLightLevel(StarArrow arrow, BlockPos pos) {
        return 15;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.trail.length > 1) {
            int[] core = new int[state.trail.length], glow = new int[state.trail.length];
            for (int k = 0; k < core.length; k++) {
                float fade = Mth.clamp((1 - k / (float) (core.length - 1)) * 3, 0, 1);
                core[k] = ARGB.color((int) (fade * 255), 0xFFFFFF);
                glow[k] = ARGB.color((int) (fade * 255), 0xFFD830);
            }

            collector.submitCustomGeometry(pose, Streaks.TYPE, (p, buffer) -> {
                Streaks.strips(p, buffer, state.trail, glow, 0.32f, 0.32f, 0.2f);
                Streaks.strips(p, buffer, state.trail, glow, 0.15f, 0.15f, 0.7f);
                Streaks.strips(p, buffer, state.trail, core, 0.065f, 0.065f, 1.0f);
            });
        }

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(state.yRot - 90));
        pose.mulPose(Axis.ZP.rotationDegrees(state.xRot));
        collector.submitModel(model, state, pose, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        pose.popPose();

        pose.pushPose();
        Vector3f middle = Axis.YP.rotationDegrees(state.yRot - 90).mul(Axis.ZP.rotationDegrees(state.xRot)).transform(new Vector3f(MIDDLE, 0, 0));
        pose.translate(middle.x, middle.y, middle.z);
        pose.mulPose(camera.orientation);
        collector.submitCustomGeometry(pose, StarFisherHookRenderer.GLOW, (p, buffer) -> StarFisherHookRenderer.quad(buffer, p, 1.1f, GLOW_COLOR));
        pose.popPose();

        super.submit(state, pose, collector, camera);
    }
}
