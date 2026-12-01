package com.wizardg.sam.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemDisplayContext;

// Like ThrownItemRenderer (fullbright, facing the camera) but spinning in the screen plane
public class SpinningItemRenderer<T extends Entity & ItemSupplier> extends EntityRenderer<T, ThrownItemRenderState> {
    private final ItemModelResolver itemModelResolver;
    private final float scale;
    private final float degreesPerTick;

    public SpinningItemRenderer(EntityRendererProvider.Context context, float scale, float degreesPerTick) {
        super(context);

        this.itemModelResolver = context.getItemModelResolver();
        this.scale = scale;
        this.degreesPerTick = degreesPerTick;
    }

    @Override
    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return 15;
    }

    @Override
    public ThrownItemRenderState createRenderState() {
        return new ThrownItemRenderState();
    }

    @Override
    public void extractRenderState(T entity, ThrownItemRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        itemModelResolver.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.GROUND, entity);
    }

    @Override
    public void submit(ThrownItemRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.scale(scale, scale, scale);
        pose.mulPose(camera.orientation);
        // GROUND display lifts the item off its origin
        pose.translate(0.0f, 0.125f, 0.0f);
        pose.mulPose(Axis.ZP.rotationDegrees(state.ageInTicks * degreesPerTick));
        pose.translate(0.0f, -0.125f, 0.0f);
        state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();

        super.submit(state, pose, collector, camera);
    }
}
