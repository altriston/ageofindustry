package com.ageofindustry.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Entity;

/** Low wheeled robot with a scoop in front. Texture layout: see textures/entity/collector_robot.png (64x64). */
public class CollectorModel<T extends Entity> extends HierarchicalModel<T> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart wheelLeft;
    private final ModelPart wheelRight;

    public CollectorModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.wheelLeft = root.getChild("wheel_l");
        this.wheelRight = root.getChild("wheel_r");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition pd = mesh.getRoot();
        pd.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -10, -4, 10, 7, 8), PartPose.offset(0, 24, 0));
        pd.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 16).addBox(-3, -5, -2, 6, 5, 4), PartPose.offset(0, 14, 0));
        pd.addOrReplaceChild("scoop", CubeListBuilder.create().texOffs(0, 26).addBox(-5, 0, -6, 10, 3, 6), PartPose.offset(0, 18, -4));
        pd.addOrReplaceChild("wheel_l", CubeListBuilder.create().texOffs(40, 0).addBox(-1, -3, -3, 2, 6, 6), PartPose.offset(6.5f, 21, 0));
        pd.addOrReplaceChild("wheel_r", CubeListBuilder.create().texOffs(40, 13).addBox(-1, -3, -3, 2, 6, 6), PartPose.offset(-6.5f, 21, 0));
        pd.addOrReplaceChild("antenna", CubeListBuilder.create().texOffs(40, 26).addBox(-0.5f, -5, -0.5f, 1, 5, 1), PartPose.offset(0, 9, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float) Math.PI / 180f);
        float roll = limbSwing * 1.2f;
        wheelLeft.xRot = roll;
        wheelRight.xRot = roll;
    }

    @Override
    public ModelPart root() { return root; }
}
