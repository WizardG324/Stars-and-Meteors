package com.wizardg.sam.client.renderer;

import com.wizardg.sam.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wizardg.sam.block.entity.ShootingStarBlockEntity;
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

public class ShootingStarRenderer implements BlockEntityRenderer<ShootingStarBlockEntity, ShootingStarRenderer.State> {
    private static final int FULL_BRIGHT = 0xF000F0;
    private final ItemModelResolver itemModelResolver;

    public ShootingStarRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        float time;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ShootingStarBlockEntity be, State state, float partialTicks, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, camera, breakProgress);
        state.lightCoords = FULL_BRIGHT;

        // Offset by position so neighboring stars don't spin in sync
        state.time = be.getLevel().getGameTime() + partialTicks + (be.getBlockPos().asLong() & 0xFF) * 7;
        itemModelResolver.updateForTopItem(state.item, new ItemStack(ModItems.SHOOTING_STAR_ITEM.get()),
                ItemDisplayContext.FIXED, be.getLevel(), null, 0);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5f, 0.5f + Mth.sin(state.time * 0.05f) * 0.06f, 0.5f);
        pose.mulPose(Axis.YP.rotationDegrees(state.time * 1.5f));
        pose.scale(0.75f, 0.75f, 0.75f);
        state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
