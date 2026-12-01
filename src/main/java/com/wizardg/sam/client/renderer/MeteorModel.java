package com.wizardg.sam.client.renderer;

import com.wizardg.sam.SAM;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

// A lumpy rock: a core with tilted lumps stuck into it
// Blockbench model exists so the live meteor can eventually come back :) (models/entity/meteor.bbmodel)
public class MeteorModel extends EntityModel<EntityRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(SAM.MODID, "meteor"), "main");

    public MeteorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-6, -6, -6, 12, 12, 12), PartPose.ZERO);

        lump(root, "lump1", 3, -4, 2, 25, 35, 10, 0, 24, -4, -4, -4, 8, 8, 8);
        lump(root, "lump2", -4, 3, -1, 40, 10, -30, 32, 24, -4, -3, -4, 8, 6, 8);
        lump(root, "lump3", 1, 2, -5, -20, 50, 25, 0, 40, -3, -3, -3, 6, 6, 6);
        lump(root, "lump4", -2, -3, 5, 30, -25, 45, 24, 40, -3, -3, -3, 6, 6, 6);
        lump(root, "lump5", 5, 3, 3, 10, 20, 35, 0, 52, -2.5f, -2.5f, -2.5f, 5, 5, 5);
        lump(root, "lump6", -5, -2, -4, -35, 15, 20, 20, 52, -2.5f, -2.5f, -2.5f, 5, 5, 5);

        return LayerDefinition.create(mesh, 64, 64);
    }

    // Rotation in degrees
    private static void lump(PartDefinition root, String name, float x, float y, float z, float rx, float ry, float rz,
                             int u, int v, float bx, float by, float bz, float w, float h, float d) {
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(bx, by, bz, w, h, d),
                PartPose.offsetAndRotation(x, y, z, rx * Mth.DEG_TO_RAD, ry * Mth.DEG_TO_RAD, rz * Mth.DEG_TO_RAD));
    }
}
