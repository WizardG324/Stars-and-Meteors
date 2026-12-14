package com.wizardg.sam.client;

import com.wizardg.sam.block.ModBlocks;
import com.wizardg.sam.SAM;
import com.wizardg.sam.client.renderer.CometRenderer;
import com.wizardg.sam.client.renderer.ManaLaserRenderer;
import com.wizardg.sam.client.renderer.ShootingStarRenderer;
import com.wizardg.sam.client.renderer.SpinningItemRenderer;
import com.wizardg.sam.client.renderer.StarArrowRenderer;
import com.wizardg.sam.client.renderer.StarCatcherRenderer;
import com.wizardg.sam.client.renderer.StarFisherHookRenderer;
import com.wizardg.sam.client.renderer.StarlightAltarRenderer;
import com.wizardg.sam.client.renderer.SundialRenderer;
import com.wizardg.sam.client.screen.StarCatcherScreen;
import com.wizardg.sam.client.screen.StarlightAltarScreen;
import com.wizardg.sam.client.screen.SundialScreen;
import com.wizardg.sam.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@Mod(value = SAM.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = SAM.MODID, value = Dist.CLIENT)
public class SAMClient {
    public SAMClient(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    // Items carry the starlight style as a default component with customTooltipBackground off, draw those tooltips with vanilla's background instead
    @SubscribeEvent
    static void tooltipBackground(RenderTooltipEvent.Texture event) {
        if (!ClientConfig.CUSTOM_TOOLTIP_BACKGROUND.get() && SAM.TOOLTIP_STYLE.equals(event.getTexture())) {
            event.setTexture(null);
        }
    }

    // With Fusion installed, resourcepacks/fusion swaps Smooth Mana Stone to Fusion's connected textures, which also join diagonally
    @SubscribeEvent
    static void packs(AddPackFindersEvent event) {
        if (ModList.get().isLoaded("fusion")) {
            event.addPackFinders(Identifier.fromNamespaceAndPath(SAM.MODID, "resourcepacks/fusion"), PackType.CLIENT_RESOURCES,
                    Component.literal("Stars and Meteors: Fusion"), PackSource.BUILT_IN, true, Pack.Position.TOP);
        }
    }

    @SubscribeEvent
    static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(SAM.STAR_FLARE.get(), StarFlareParticle.Provider::new);
    }

    @SubscribeEvent
    static void hud(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, Identifier.fromNamespaceAndPath(SAM.MODID, "mana"), new ManaHud());
    }

    @SubscribeEvent
    static void screens(RegisterMenuScreensEvent event) {
        event.register(SAM.STARLIGHT_ALTAR_MENU.get(), StarlightAltarScreen::new);
        event.register(SAM.STAR_CATCHER_MENU.get(), StarCatcherScreen::new);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityType.FISHING_BOBBER, StarFisherHookRenderer::new);
        event.registerEntityRenderer(SAM.FALLING_STAR.get(), ctx -> new SpinningItemRenderer<>(ctx, 1.5f, 15.0f));
        event.registerEntityRenderer(SAM.STAR_ARROW_ENTITY.get(), StarArrowRenderer::new);
        event.registerEntityRenderer(SAM.STAR_BOLT.get(), ctx -> new SpinningItemRenderer<>(ctx, 0.75f, 30.0f));
        event.registerEntityRenderer(SAM.MANA_LASER.get(), ManaLaserRenderer::new);
        event.registerEntityRenderer(SAM.COMET.get(), CometRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.SHOOTING_STAR_BE.get(), ShootingStarRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.STARLIGHT_ALTAR_BE.get(), StarlightAltarRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.SUNDIAL_BE.get(), SundialRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.STAR_CATCHER_BE.get(), StarCatcherRenderer::new);
    }

    // Called from SundialBlock on the client only, so the server never loads screen classes
    public static void openSundial(BlockPos pos) {
        Minecraft.getInstance().setScreen(new SundialScreen(pos));
    }
}
