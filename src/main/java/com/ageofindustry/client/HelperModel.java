package com.ageofindustry.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** Boxy humanoid robot with a backpack. Texture layout: see textures/entity/mechanical_helper.png (64x64). */
public class HelperModel<T extends Entity> extends HierarchicalModel<T> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart armLeft, armRight, legLeft, legRight;

    public HelperModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.armLeft = root.getChild("arm_l");
        this.armRight = root.getChild("arm_r");
        this.legLeft = root.getChild("leg_l");
        this.legRight = root.getChild("leg_r");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition pd = mesh.getRoot();
        pd.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -10, -2, 8, 10, 4), PartPose.offset(0, 18, 0));
        pd.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 16).addBox(-4, -8, -4, 8, 8, 8), PartPose.offset(0, 8, 0));
        pd.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(32, 0).addBox(-2, 0, -2, 4, 6, 4), PartPose.offset(-2, 18, 0));
        pd.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(48, 0).addBox(-2, 0, -2, 4, 6, 4), PartPose.offset(2, 18, 0));
        pd.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(0, 32).addBox(-2, -1, -2, 3, 10, 4), PartPose.offset(-5, 9, 0));
        pd.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(16, 32).addBox(-1, -1, -2, 3, 10, 4), PartPose.offset(5, 9, 0));
        pd.addOrReplaceChild("pack", CubeListBuilder.create().texOffs(32, 16).addBox(-3, -9, 2, 6, 8, 3), PartPose.offset(0, 18, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float) Math.PI / 180f);
        head.xRot = headPitch * ((float) Math.PI / 180f);
        float swing = Mth.cos(limbSwing * 0.6662f) * 1.2f * limbSwingAmount;
        legRight.xRot = swing;
        legLeft.xRot = -swing;
        armRight.xRot = -swing * 0.8f;
        armLeft.xRot = swing * 0.8f;
    }

    @Override
    public ModelPart root() { return root; }
}
