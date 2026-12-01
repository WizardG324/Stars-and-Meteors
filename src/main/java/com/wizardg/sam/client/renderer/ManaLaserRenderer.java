package com.wizardg.sam.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wizardg.sam.entity.ManaLaser;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// A short blue laser bolt: a white core in a blue glow and a faint wide haze, trailing back along its flight
public class ManaLaserRenderer extends EntityRenderer<ManaLaser, ManaLaserRenderer.State> {
    private static final float LENGTH = 1.6f;
    private static final int[] CORE = {0xFFFFFFFF, 0xFFE0F4FF};
    private static final int[] GLOW = {0xFF60C8FF, 0xFF2A70FF};

    public ManaLaserRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public static class State extends EntityRenderState {
        Vector3f tail = new Vector3f();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ManaLaser laser, State state, float partialTicks) {
        super.extractRenderState(laser, state, partialTicks);
        Vec3 v = laser.getDeltaMovement();

        // Never longer than the distance flown, so a fresh shot doesn't reach back through the shooter's view
        float length = Math.min(LENGTH, (float) v.length() * (laser.tickCount + partialTicks));
        state.tail = v.lengthSqr() < 1.0E-6 ? new Vector3f() : new Vector3f((float) -v.x, (float) -v.y, (float) -v.z).normalize(length);
    }

    @Override
    protected int getBlockLightLevel(ManaLaser laser, BlockPos pos) {
        return 15;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.tail.lengthSquared() > 1.0E-4f) {
            Vector3f[] points = {new Vector3f(), state.tail};
            collector.submitCustomGeometry(pose, Streaks.TYPE, (p, buffer) -> {
                Streaks.strips(p, buffer, points, GLOW, 0.2f, 0.12f, 0.25f);
                Streaks.strips(p, buffer, points, GLOW, 0.09f, 0.06f, 0.85f);
                Streaks.strips(p, buffer, points, CORE, 0.035f, 0.025f, 1.0f);
            });
        }

        super.submit(state, pose, collector, camera);
    }
}
