package com.wizardg.sam.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wizardg.sam.SAM;
import com.wizardg.sam.item.StarFisherItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbilities;

// Replaces vanilla's bobber renderer: hooks cast from a Star Fisher get a full-bright mana star bobber with a soft blue glow
// and a glowing line shading from pale blue at the rod to deep blue at the bobber. Every other hook renders as vanilla
public class StarFisherHookRenderer extends FishingHookRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(SAM.MODID, "textures/entity/star_fisher_hook.png");

    // The text type has no directional shading, which turned the flat entity quad dark navy when seen from below
    private static final RenderType BOBBER = RenderTypes.text(TEXTURE);

    // A soft round glow behind the star; eyes blends normally in this version, so the glow's alpha does the fading
    static final RenderType GLOW = RenderTypes.eyes(Identifier.fromNamespaceAndPath(SAM.MODID, "textures/entity/soft_glow.png"));
    private static final int ROD_COLOR = 0xFFC8ECFF, HOOK_COLOR = 0xFF2A5AD8, GLOW_COLOR = 0xFF90C4FF;

    public StarFisherHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public static class State extends FishingHookRenderState {
        boolean star;
    }

    @Override
    public FishingHookRenderState createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FishingHook hook, FishingHookRenderState state, float partialTicks) {
        super.extractRenderState(hook, state, partialTicks);

        Player owner = hook.getPlayerOwner();
        ItemStack rod = owner == null ? ItemStack.EMPTY
                : owner.getMainHandItem().canPerformAction(ItemAbilities.FISHING_ROD_CAST) ? owner.getMainHandItem() : owner.getOffhandItem();
        ((State) state).star = rod.getItem() instanceof StarFisherItem;
    }

    @Override
    public void submit(FishingHookRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!((State) state).star) {
            super.submit(state, pose, collector, camera);
            return;
        }

        pose.pushPose();
        pose.pushPose();
        // Lifts the star clear of the water surface, which would otherwise tint its lower half
        pose.translate(0, 0.3f, 0);
        pose.scale(0.4f, 0.4f, 0.4f);
        pose.mulPose(camera.orientation);
        pose.pushPose();

        // Centered on the star (the upper part of the texture) and nudged behind it, away from the camera
        pose.translate(0.03f, 0.1f, -0.02f);
        collector.submitCustomGeometry(pose, GLOW, (p, buffer) -> quad(buffer, p, 1.4f, GLOW_COLOR));
        pose.popPose();

        collector.submitCustomGeometry(pose, BOBBER, (p, buffer) -> quad(buffer, p, 1, -1));
        pose.popPose();

        float xa = (float) state.lineOriginOffset.x, ya = (float) state.lineOriginOffset.y, za = (float) state.lineOriginOffset.z;
        float width = Minecraft.getInstance().gameRenderer.getGameRenderState().windowRenderState.appropriateLineWidth;
        collector.submitCustomGeometry(pose, RenderTypes.lines(), (p, buffer) -> {
            for (int i = 0; i < 16; i++) {
                float a0 = i / 16f, a1 = (i + 1) / 16f;
                lineVertex(xa, ya, za, buffer, p, a0, a1, width);
                lineVertex(xa, ya, za, buffer, p, a1, a0, width);
            }
        });

        pose.popPose();
    }

    static void quad(VertexConsumer buffer, PoseStack.Pose pose, float size, int color) {
        float h = size / 2;
        vertex(buffer, pose, -h, -h, 0, 1, color);
        vertex(buffer, pose, h, -h, 1, 1, color);
        vertex(buffer, pose, h, h, 1, 0, color);
        vertex(buffer, pose, -h, h, 0, 0, color);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, int u, int v, int color) {
        buffer.addVertex(pose, x, y, 0).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }

    // Vanilla's sagging line (a = 0 at the bobber, 1 at the rod), colored along its length
    private static void lineVertex(float xa, float ya, float za, VertexConsumer buffer, PoseStack.Pose pose, float a, float next, float width) {
        float x = xa * a, y = ya * (a * a + a) * 0.5f + 0.25f, z = za * a;
        float nx = xa * next - x, ny = ya * (next * next + next) * 0.5f + 0.25f - y, nz = za * next - z;
        float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);

        buffer.addVertex(pose, x, y, z).setColor(lerpColor(a)).setNormal(pose, nx / length, ny / length, nz / length).setLineWidth(width);
    }

    // Color larper spotted
    private static int lerpColor(float a) {
        int r = (int) Mth.lerp(a, HOOK_COLOR >> 16 & 0xFF, ROD_COLOR >> 16 & 0xFF);
        int g = (int) Mth.lerp(a, HOOK_COLOR >> 8 & 0xFF, ROD_COLOR >> 8 & 0xFF);
        int b = (int) Mth.lerp(a, HOOK_COLOR & 0xFF, ROD_COLOR & 0xFF);

        return 0xFF000000 | r << 16 | g << 8 | b;
    }
}
