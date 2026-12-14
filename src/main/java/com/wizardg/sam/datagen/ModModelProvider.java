package com.wizardg.sam.datagen;

import com.wizardg.sam.block.ConnectedTextureBlock;
import com.wizardg.sam.block.DenseReflectingLensBlock;
import com.wizardg.sam.block.ManaStonePillarBlock;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.ConditionBuilder;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.item.properties.numeric.CompassAngle;
import net.minecraft.client.renderer.item.properties.numeric.CompassAngleState;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import java.util.Map;
import java.util.Optional;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.wizardg.sam.SAM.*;
import static com.wizardg.sam.item.ModItems.*;
import static com.wizardg.sam.block.ModBlocks.*;
import static net.minecraft.client.data.models.BlockModelGenerators.*;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput out) {
        super(out, MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        // Blocks
        blocks.createParticleOnlyBlock(SHOOTING_STAR.get(), Blocks.GLOWSTONE); // Rendered by ShootingStarRenderer
        blocks.createTrivialCube(METEORITE_ORE.get());
        blocks.createTrivialCube(BLACKSTONE_METEORITE_ORE.get());
        blocks.createTrivialCube(MANA_STONE.get());
        connectedTexture(blocks, SMOOTH_MANA_STONE.get());
        blocks.createTrivialCube(MANA_STONE_BRICKS.get());
        blocks.blockStateOutput.accept(createSimpleBlock(STARLIGHT_ALTAR.get(), plainVariant(model("starlight_altar"))));
        blocks.blockStateOutput.accept(createSimpleBlock(STAR_CATCHER.get(), plainVariant(model("star_catcher"))));
        blocks.registerSimpleItemModel(STAR_CATCHER.get(), model("star_catcher"));
        blocks.registerSimpleItemModel(STARLIGHT_ALTAR.get(), model("starlight_altar"));
        blocks.blockStateOutput.accept(MultiVariantGenerator.dispatch(SUNDIAL.get(), plainVariant(model("sundial")))
                .with(ROTATION_HORIZONTAL_FACING));
        blocks.registerSimpleItemModel(SUNDIAL.get(), model("sundial"));
        blocks.createFurnace(MOONLIT_FURNACE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blocks.createTrivialCube(MANA_DIRT.get());
        blocks.blockStateOutput.accept(createSimpleBlock(MANA_FARMLAND.get(), plainVariant(ModelTemplates.FARMLAND.create(MANA_FARMLAND.get(),
                new TextureMapping().put(TextureSlot.DIRT, TextureMapping.getBlockTexture(MANA_DIRT.get()))
                        .put(TextureSlot.TOP, TextureMapping.getBlockTexture(MANA_FARMLAND.get())), blocks.modelOutput))));

        // TOP/BOTTOM say whether the column goes on past this block, so one with only TOP is the column's base
        blocks.blockStateOutput.accept(MultiVariantGenerator.dispatch(MANA_STONE_PILLAR.get())
                .with(PropertyDispatch.initial(ManaStonePillarBlock.AXIS, ManaStonePillarBlock.TOP, ManaStonePillarBlock.BOTTOM)
                        .generate((axis, top, bottom) -> {
                            MultiVariant v = plainVariant(model("mana_stone_pillar" + (top ? bottom ? "_middle" : "_bottom" : bottom ? "_top" : "")));
                            return switch (axis) {
                                case Y -> v;
                                case Z -> v.with(X_ROT_90);
                                case X -> v.with(X_ROT_90).with(Y_ROT_90);
                            };
                        })));

        blocks.registerSimpleItemModel(MANA_STONE_PILLAR.get(), model("mana_stone_pillar"));

        // Unaimed, it faces along AXIS. Aimed, it turns toward its corner of the altar
        blocks.blockStateOutput.accept(MultiVariantGenerator.dispatch(DENSE_REFLECTING_LENS.get())
                .with(PropertyDispatch.initial(DenseReflectingLensBlock.AIM, DenseReflectingLensBlock.AXIS).generate((aim, axis) -> switch (aim) {
                    case NONE -> plainVariant(model("dense_reflecting_lens")).with(axis == Direction.Axis.X ? Y_ROT_90 : NOP);
                    case SOUTH_EAST -> plainVariant(model("dense_reflecting_lens_aimed"));
                    case SOUTH_WEST -> plainVariant(model("dense_reflecting_lens_aimed")).with(Y_ROT_90);
                    case NORTH_WEST -> plainVariant(model("dense_reflecting_lens_aimed")).with(Y_ROT_180);
                    case NORTH_EAST -> plainVariant(model("dense_reflecting_lens_aimed")).with(Y_ROT_270);
                })));

        // Items
        items.generateFlatItem(SHOOTING_STAR_ITEM.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(MANA_STAR.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(COMPRESSED_MANA_STAR.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(SUPERIOR_MANA_STAR.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(UNFIRED_REFLECTION_LENS.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(METEOR_TABLET.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(DENSE_REFLECTING_LENS_ITEM.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(MANA_APPLE.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(GREATER_MANA_APPLE.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(SUPERIOR_MANA_APPLE.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(MANA_VIAL.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(MANA_POTION.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(GREATER_MANA_POTION.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(MANA_BAND.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(GREATER_MANA_BAND.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(MANA_SHIELD.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(NIGHTWALKERS_CHARM.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(COMET_RIDER.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(STAR_ARROW.get(), ModelTemplates.FLAT_ITEM);
        items.generateFishingRod(STAR_FISHER.get());
        items.generateFlatItem(RAW_METEORITE.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(METEORITE_INGOT.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(METEORITE_UPGRADE_SMITHING_TEMPLATE.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(MANA_STAFF.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        items.itemModelOutput.accept(MANA_BLASTER_MK1.get(), ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath(MODID, "item/mana_blaster_mk1")));
        items.itemModelOutput.accept(MANA_BLASTER_MK2.get(), ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath(MODID, "item/mana_blaster_mk2")));
        items.generateFlatItem(METEORITE_SWORD.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        items.generateFlatItem(LASERBLADE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        items.generateFlatItem(METEORITE_PICKAXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        items.generateFlatItem(METEORITE_AXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        items.generateFlatItem(METEORITE_SHOVEL.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        items.generateFlatItem(METEORITE_HOE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        items.generateTrimmableItem(METEORITE_HELMET.get(), METEORITE_EQUIPMENT, ItemModelGenerators.TRIM_PREFIX_HELMET, false);
        items.generateTrimmableItem(METEORITE_CHESTPLATE.get(), METEORITE_EQUIPMENT, ItemModelGenerators.TRIM_PREFIX_CHESTPLATE, false);
        items.generateTrimmableItem(METEORITE_LEGGINGS.get(), METEORITE_EQUIPMENT, ItemModelGenerators.TRIM_PREFIX_LEGGINGS, false);
        items.generateTrimmableItem(METEORITE_BOOTS.get(), METEORITE_EQUIPMENT, ItemModelGenerators.TRIM_PREFIX_BOOTS, false);

        // Vanilla's 32 compass frames (meteor_compass_00-31), always turned toward the stack's lodestone target
        items.itemModelOutput.accept(METEOR_COMPASS.get(), ItemModelUtils.rangeSelect(
                new CompassAngle(true, CompassAngleState.CompassTarget.LODESTONE), 32.0F, items.createCompassModels(METEOR_COMPASS.get())));
    }

    // Which neighbor lies at each edge (top, right, bottom, left) of a face, as its texture is drawn on a cube
    private static final Map<Direction, Direction[]> FACE_EDGES = Map.of(
            Direction.NORTH, new Direction[]{Direction.UP, Direction.WEST, Direction.DOWN, Direction.EAST},
            Direction.SOUTH, new Direction[]{Direction.UP, Direction.EAST, Direction.DOWN, Direction.WEST},
            Direction.WEST, new Direction[]{Direction.UP, Direction.SOUTH, Direction.DOWN, Direction.NORTH},
            Direction.EAST, new Direction[]{Direction.UP, Direction.NORTH, Direction.DOWN, Direction.SOUTH},
            Direction.UP, new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST},
            Direction.DOWN, new Direction[]{Direction.SOUTH, Direction.EAST, Direction.NORTH, Direction.WEST});

    private static final TextureSlot FACE = TextureSlot.create("face");

    // Attempt at connected textures using multipart blockstates. Does nothing if Fusion exists
    private static void connectedTexture(BlockModelGenerators blocks, Block block) {
        MultiPartGenerator parts = MultiPartGenerator.multiPart(block);

        for (Direction face : Direction.values()) {
            ModelTemplate template = new ModelTemplate(Optional.of(model("connected_face_" + face.getSerializedName())), Optional.empty(), FACE);
            Direction[] edges = FACE_EDGES.get(face);

            for (int mask = 0; mask < 16; mask++) {
                StringBuilder suffix = new StringBuilder("_");
                ConditionBuilder condition = new ConditionBuilder();

                for (int e = 0; e < 4; e++) {
                    boolean connected = (mask >> (3 - e) & 1) == 1;
                    suffix.append(connected ? '1' : '0');
                    condition.term(ConnectedTextureBlock.CONNECTED.get(edges[e]), connected);
                }

                Identifier id = template.createWithSuffix(block, "_" + face.getSerializedName() + suffix,
                        new TextureMapping().put(FACE, TextureMapping.getBlockTexture(block, suffix.toString())), blocks.modelOutput);
                parts.with(condition, plainVariant(id));
            }
        }

        blocks.blockStateOutput.accept(parts);
        blocks.registerSimpleItemModel(block, ModelTemplates.CUBE_ALL.create(block, TextureMapping.cube(block), blocks.modelOutput));
    }

    private static Identifier model(String name) {
        return Identifier.fromNamespaceAndPath(MODID, "block/" + name);
    }
}
