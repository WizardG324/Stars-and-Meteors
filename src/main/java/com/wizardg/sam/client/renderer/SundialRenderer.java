package com.wizardg.sam.client.renderer;

import com.wizardg.sam.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wizardg.sam.SAM;
import com.wizardg.sam.block.SundialBlock;
import com.wizardg.sam.block.entity.SundialBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

// The dial's shadow hand tells the time, and a mana star floats over it: spinning and bright while the viewing player
// can turn the sundial, gray and still while their cooldown runs
public class SundialRenderer implements BlockEntityRenderer<SundialBlockEntity, SundialRenderer.State> {
    private static final Identifier DORMANT = Identifier.fromNamespaceAndPath(SAM.MODID, "textures/entity/sundial_star_dormant.png");

    // Reuses the white slot of the altar's dial sheet for the flat-colored hand
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath(SAM.MODID, "textures/entity/altar_dial.png");
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float DIAL_Y = 11.01f / 16, HAND_LENGTH = 5.6f / 16, HAND_HALF_WIDTH = 0.7f / 16;
    private final ItemModelResolver itemModelResolver;

    public SundialRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        float time;
        boolean ready;

        // Radians through the day, 0 at 6 AM
        float dayAngle;
        float facing;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SundialBlockEntity be, State state, float partialTicks, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, camera, breakProgress);

        Level level = be.getLevel();
        state.time = level.getGameTime() + partialTicks;
        state.dayAngle = Math.floorMod(level.getDefaultClockTime(), 24000L) / 24000f * Mth.TWO_PI;

        // The model is built facing north; the blockstate turns it by the same amount
        state.facing = 180 - be.getBlockState().getValue(SundialBlock.FACING).toYRot();
        Player player = Minecraft.getInstance().player;
        state.ready = player != null && SundialBlock.ready(player, level);

        if (state.ready) {
            itemModelResolver.updateForTopItem(state.item, new ItemStack(ModItems.MANA_STAR.get()), ItemDisplayContext.FIXED, level, null, 0);
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateAround(Axis.YP.rotationDegrees(state.facing), 0.5f, 0, 0.5f);

        // Shadow cast away from the sun: west at 6 AM, along the fin (north) at noon, east at 6 PM, south at midnight
        float dx = -Mth.cos(state.dayAngle), dz = -Mth.sin(state.dayAngle);
        int light = state.lightCoords;
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(WHITE), (p, b) -> hand(p, b, dx, dz, light));
        pose.popPose();

        pose.pushPose();
        if (state.ready) {
            pose.translate(0.5f, 1.3f + Mth.sin(state.time * 0.05f) * 0.05f, 0.5f);
            pose.mulPose(Axis.YP.rotationDegrees(state.time * 1.5f));
            pose.scale(0.45f, 0.45f, 0.45f);
            state.item.submit(pose, collector, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        } else {
            pose.translate(0.5f, 1.22f, 0.5f);
            pose.mulPose(Axis.YP.rotationDegrees(state.time * 0.2f));
            pose.scale(0.45f, 0.45f, 0.45f);
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(DORMANT), (p, b) -> {
                vertex(p, b, -0.5f, -0.5f, 0, 0, 1, light, 0, 0, 1);
                vertex(p, b, 0.5f, -0.5f, 0, 1, 1, light, 0, 0, 1);
                vertex(p, b, 0.5f, 0.5f, 0, 1, 0, light, 0, 0, 1);
                vertex(p, b, -0.5f, 0.5f, 0, 0, 0, light, 0, 0, 1);
            });
        }

        pose.popPose();
    }

    // A tapering shadow: widest a little out from the center, coming to a point at the hour ring
    private static void hand(PoseStack.Pose p, VertexConsumer b, float dx, float dz, int light) {
        float px = -dz * HAND_HALF_WIDTH, pz = dx * HAND_HALF_WIDTH;
        float midX = 0.5f + dx * HAND_LENGTH * 0.3f, midZ = 0.5f + dz * HAND_LENGTH * 0.3f;
        float tipX = 0.5f + dx * HAND_LENGTH, tipZ = 0.5f + dz * HAND_LENGTH;
        int color = 0xE0302A24;

        vertex(p, b, 0.5f, DIAL_Y, 0.5f, 0.1f, 0.5f, light, 0, 1, 0, color);
        vertex(p, b, midX + px, DIAL_Y, midZ + pz, 0.1f, 0.5f, light, 0, 1, 0, color);
        vertex(p, b, tipX, DIAL_Y, tipZ, 0.1f, 0.5f, light, 0, 1, 0, color);
        vertex(p, b, midX - px, DIAL_Y, midZ - pz, 0.1f, 0.5f, light, 0, 1, 0, color);
    }

    private static void vertex(PoseStack.Pose p, VertexConsumer b, float x, float y, float z, float u, float v, int light,
                               float nx, float ny, float nz) {
        vertex(p, b, x, y, z, u, v, light, nx, ny, nz, 0xFFFFFFFF);
    }

    private static void vertex(PoseStack.Pose p, VertexConsumer b, float x, float y, float z, float u, float v, int light,
                               float nx, float ny, float nz, int color) {
        b.addVertex(p, x, y, z)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(p, nx, ny, nz);
    }
}
