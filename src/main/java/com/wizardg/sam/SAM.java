package com.wizardg.sam;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.wizardg.sam.block.ModBlocks;
import com.wizardg.sam.block.SundialBlock;
import com.wizardg.sam.block.entity.StarCatcherBlockEntity;
import com.wizardg.sam.config.ServerConfig;
import com.wizardg.sam.entity.Comet;
import com.wizardg.sam.entity.FallingEffect;
import com.wizardg.sam.entity.FallingStar;
import com.wizardg.sam.entity.ManaLaser;
import com.wizardg.sam.entity.StarArrow;
import com.wizardg.sam.entity.StarBolt;
import com.wizardg.sam.item.ModItems;
import com.wizardg.sam.mana.Mana;
import com.wizardg.sam.mana.ManaBoostEffect;
import com.wizardg.sam.menu.StarCatcherMenu;
import com.wizardg.sam.menu.StarlightAltarMenu;
import com.wizardg.sam.network.SundialTurnPayload;
import com.wizardg.sam.recipe.AltarRecipe;
import com.wizardg.sam.recipe.ShapedAltarRecipe;
import com.wizardg.sam.recipe.ShapelessAltarRecipe;
import java.util.List;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;

@Mod(SAM.MODID)
public class SAM {
    public static final String MODID = "sam";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MODID);
    public static final DeferredRegister<RecipeBookCategory> RECIPE_BOOK_CATEGORIES = DeferredRegister.create(Registries.RECIPE_BOOK_CATEGORY, MODID);
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, MODID);
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // Starlight Altar infusions are data driven: data/<ns>/recipe/*.json with "type": "sam:altar_infusion" (shaped) or "sam:altar_infusion_shapeless"
    public static final DeferredHolder<RecipeType<?>, RecipeType<AltarRecipe>> ALTAR_RECIPE_TYPE = RECIPE_TYPES.register("altar_infusion",
            RecipeType::simple);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ShapedAltarRecipe>> ALTAR_RECIPE_SERIALIZER =
            RECIPE_SERIALIZERS.register("altar_infusion", () -> ShapedAltarRecipe.SERIALIZER);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ShapelessAltarRecipe>> ALTAR_SHAPELESS_SERIALIZER =
            RECIPE_SERIALIZERS.register("altar_infusion_shapeless", () -> ShapelessAltarRecipe.SERIALIZER);
    public static final DeferredHolder<RecipeBookCategory, RecipeBookCategory> ALTAR_BOOK_CATEGORY =
            RECIPE_BOOK_CATEGORIES.register("altar_infusion", RecipeBookCategory::new);

    public static final DeferredHolder<MobEffect, ManaBoostEffect> MANA_BOOST = MOB_EFFECTS.register("mana_boost", ManaBoostEffect::new);
    public static final DeferredHolder<MobEffect, FallingEffect> FALLING = MOB_EFFECTS.register("falling", FallingEffect::new);

    // Whether a meteorite pickaxe/axe/shovel smelts its drops
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> AUTO_SMELT = DATA_COMPONENTS.registerComponentType("auto_smelt",
            b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    public static final DeferredHolder<EntityType<?>, EntityType<FallingStar>> FALLING_STAR = entity("falling_star", FallingStar::new, 0.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<StarBolt>> STAR_BOLT = entity("star_bolt", StarBolt::new, 0.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<ManaLaser>> MANA_LASER = entity("mana_laser", ManaLaser::new, 0.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<Comet>> COMET = ENTITIES.register("comet",
            id -> EntityType.Builder.<Comet>of(Comet::new, MobCategory.MISC).noLootTable().sized(1.0f, 0.4f)
                    .clientTrackingRange(10).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    // Star Arrow trail (client/StarFlareParticle)
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> STAR_FLARE = PARTICLE_TYPES.register("star_flare",
            () -> new SimpleParticleType(false));

    public static final DeferredHolder<EntityType<?>, EntityType<StarArrow>> STAR_ARROW_ENTITY = ENTITIES.register("star_arrow",
            id -> EntityType.Builder.<StarArrow>of(StarArrow::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.5f)
                    .clientTrackingRange(4).updateInterval(20).build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    public static final DeferredHolder<MenuType<?>, MenuType<StarlightAltarMenu>> STARLIGHT_ALTAR_MENU =
            MENUS.register("starlight_altar", () -> new MenuType<>(StarlightAltarMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<StarCatcherMenu>> STAR_CATCHER_MENU =
            MENUS.register("star_catcher", () -> new MenuType<>(StarCatcherMenu::new, FeatureFlags.VANILLA_SET));

    // Synced only to the player it belongs to. Not copied on death, so respawning starts full
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Mana>> MANA = ATTACHMENT_TYPES.register("mana",
            () -> AttachmentType.builder(() -> Mana.FULL).serialize(Mana.CODEC).sync((holder, to) -> holder == to, Mana.STREAM_CODEC).build());

    // Whether the player has eaten a mana apple. Until then, they have no mana. Kept through death, synced to its player
    // Mana apples whose permanent max mana bonus the player has had. Kept through death, synced to its player
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<List<Identifier>>> MANA_APPLES_EATEN = ATTACHMENT_TYPES.register("mana_apples_eaten",
            () -> AttachmentType.<List<Identifier>>builder(() -> List.of()).serialize(Identifier.CODEC.listOf().fieldOf("apples")).copyOnDeath()
                    .sync((holder, to) -> holder == to, Identifier.STREAM_CODEC.apply(ByteBufCodecs.list())).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> MANA_UNLOCKED = ATTACHMENT_TYPES.register("mana_unlocked",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL.fieldOf("unlocked")).copyOnDeath()
                    .sync((holder, to) -> holder == to, ByteBufCodecs.BOOL).build());

    // Game time when the player may turn a sundial again (0 = now). Kept through death so dying doesn't reset the cooldown
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> SUNDIAL_READY_AT = ATTACHMENT_TYPES.register("sundial_ready_at",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG.fieldOf("tick")).copyOnDeath()
                    .sync((holder, to) -> holder == to, ByteBufCodecs.VAR_LONG).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + MODID))
            .icon(() -> ModItems.MANA_STAFF.get().getDefaultInstance())
            .displayItems((params, output) -> ModItems.ITEMS.getEntries().forEach(item -> output.accept(item.get())))
            .build());

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> entity(String name, EntityType.EntityFactory<T> factory, float size) {
        return ENTITIES.register(name, id -> EntityType.Builder.of(factory, MobCategory.MISC).noLootTable().sized(size, size)
                .clientTrackingRange(16).updateInterval(2).build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    }

    // Every mod item of ours defaults to the starlight tooltip card (gui/sprites/tooltip/starlight_*)
    // Clients with customTooltipBackground off swap it back to vanilla in SAMClient.tooltipBackground
    public static final Identifier TOOLTIP_STYLE = Identifier.fromNamespaceAndPath(MODID, "starlight");

    private static void tooltipStyle(ModifyDefaultComponentsEvent event) {
        ModItems.ITEMS.getEntries().forEach(item -> event.modify(item.get(), (b, _, _) -> b.set(DataComponents.TOOLTIP_STYLE, TOOLTIP_STYLE)));
    }

    public SAM(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlocks.BLOCK_ENTITIES.register(modEventBus);
        modEventBus.addListener(StarCatcherBlockEntity::registerCapabilities);
        ENTITIES.register(modEventBus);
        ATTACHMENT_TYPES.register(modEventBus);
        MOB_EFFECTS.register(modEventBus);
        PARTICLE_TYPES.register(modEventBus);
        RECIPE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        RECIPE_BOOK_CATEGORIES.register(modEventBus);
        MENUS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        modEventBus.addListener(SAM::tooltipStyle);
        modEventBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar("1")
                .playToServer(SundialTurnPayload.TYPE, SundialTurnPayload.STREAM_CODEC, SundialBlock::turn));
    }
}
