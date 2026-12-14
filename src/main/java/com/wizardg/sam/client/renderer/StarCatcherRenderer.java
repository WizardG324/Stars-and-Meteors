package com.wizardg.sam.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wizardg.sam.block.entity.StarCatcherBlockEntity;
import com.wizardg.sam.item.ModItems;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

// A caught star spins in the catcher's cradle while it holds any
public class StarCatcherRenderer implements BlockEntityRenderer<StarCatcherBlockEntity, StarCatcherRenderer.State> {
    private static final int FULL_BRIGHT = 0xF000F0;
    private final ItemModelResolver itemModelResolver;

    public StarCatcherRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        boolean holding;
        float time;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(StarCatcherBlockEntity be, State state, float partialTicks, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, camera, breakProgress);
        state.lightCoords = FULL_BRIGHT;
        state.holding = be.stars() > 0;
        state.time = be.getLevel().getGameTime() + partialTicks + (be.getBlockPos().asLong() & 0xFF) * 7;

        if (state.holding) {
            itemModelResolver.updateForTopItem(state.item, new ItemStack(ModItems.SHOOTING_STAR_ITEM.get()),
                    ItemDisplayContext.FIXED, be.getLevel(), null, 0);
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.holding) return;

        pose.pushPose();
        pose.translate(0.5f, 1.08f + Mth.sin(state.time * 0.05f) * 0.04f, 0.5f);
        pose.mulPose(Axis.YP.rotationDegrees(state.time * 1.5f));
        pose.scale(0.5f, 0.5f, 0.5f);
        state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
