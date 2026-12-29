package com.scxr.everything.client.model;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.entity.PipeCrewEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class PipeCrewModel extends HumanoidModel<PipeCrewEntity> {
    public static final ModelLayerLocation CAPTAIN = new ModelLayerLocation(new ResourceLocation(ScxrsEverything.MODID, "captain_47"), "main");
    public static final ModelLayerLocation DECKHAND = new ModelLayerLocation(new ResourceLocation(ScxrsEverything.MODID, "pipe_deckhand"), "main");
    private static final float RAD = Mth.DEG_TO_RAD;

    public PipeCrewModel(ModelPart root) { super(root); }

    public static LayerDefinition createCaptain() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition hat = head.addOrReplaceChild("cap", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-6, -8.4F, -6, 12, 1, 12)
                .texOffs(64, 14).addBox(-4.5F, -12, -4.5F, 9, 4, 9)
                .texOffs(64, 28).addBox(-2.5F, -13, -5.4F, 5, 4.4F, 1), PartPose.rotation(-4 * RAD, 0, 3 * RAD));
        // folded-up brim on both sides
        hat.addOrReplaceChild("brim_r", CubeListBuilder.create().texOffs(0, 66).addBox(-0.5F, -4, -6, 1, 4, 12), PartPose.offsetAndRotation(-6, -7.6F, 0, 0, 0, 16 * RAD));
        hat.addOrReplaceChild("brim_l", CubeListBuilder.create().texOffs(0, 66).mirror().addBox(-0.5F, -4, -6, 1, 4, 12), PartPose.offsetAndRotation(6, -7.6F, 0, 0, 0, -16 * RAD));
        // beard of hoses
        for (int i = 0; i < 7; i++) {
            float x = -3.3F + i * 1.1F, len = 6.4F - Math.abs(i - 3) * 1.1F;
            head.addOrReplaceChild("hose" + i, CubeListBuilder.create().texOffs(80, 28).addBox(-0.6F, 0, -0.6F, 1.2F, len, 1.2F), PartPose.offsetAndRotation(x, -1.4F, -4.1F + 0.25F * Math.abs(i - 3), (-10 + (i % 3) * 5) * RAD, 0, (3 - i) * 4 * RAD));
        }
        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(90, 28).addBox(-0.8F, -4, -5.2F, 1.6F, 2.2F, 1.4F), PartPose.ZERO);

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4)
                .texOffs(16, 32).addBox(-4, 0, -2, 8, 12, 4, new CubeDeformation(0.35F)), PartPose.ZERO);
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(64, 52).addBox(-4.8F, 0, -0.5F, 9.6F, 9, 1), PartPose.offsetAndRotation(0, 11.6F, 2.2F, 10 * RAD, 0, 0));
        body.addOrReplaceChild("stacks", CubeListBuilder.create().texOffs(108, 28).addBox(-3.2F, -4, 2.4F, 2, 9, 2).texOffs(108, 28).addBox(1.2F, -6, 2.4F, 2, 11, 2), PartPose.ZERO);

        PartDefinition ra = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3, -2, -2, 4, 12, 4), PartPose.offset(-5, 2, 0));
        ra.addOrReplaceChild("pad", CubeListBuilder.create().texOffs(96, 14).addBox(-3.6F, -2.8F, -2.6F, 5, 1.6F, 5.2F), PartPose.rotation(0, 0, -8 * RAD));
        // a length of pipe with an elbow joint as a club
        ra.addOrReplaceChild("club", CubeListBuilder.create().texOffs(64, 66).addBox(-2, 8, -17, 2, 2, 20).texOffs(108, 66).addBox(-2.8F, 5.4F, -20, 3.6F, 5.4F, 3.8F).texOffs(108, 78).addBox(-3.3F, 4.2F, -20.5F, 4.6F, 1.5F, 4.8F), PartPose.ZERO);

        // the left arm is one big steam pipe
        PartDefinition la = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(64, 36).addBox(-1.3F, -2, -2.3F, 4.6F, 9, 4.6F), PartPose.offset(5, 2, 0));
        la.addOrReplaceChild("flange_top", CubeListBuilder.create().texOffs(84, 36).addBox(-2, -2.6F, -3, 6, 2, 6), PartPose.ZERO);
        la.addOrReplaceChild("flange_low", CubeListBuilder.create().texOffs(84, 36).addBox(-2, 6.6F, -3, 6, 2, 6).texOffs(84, 45).addBox(-1.5F, 8.4F, -2.5F, 5, 3, 5), PartPose.ZERO);
        la.addOrReplaceChild("valve", CubeListBuilder.create().texOffs(106, 45).addBox(3.2F, 1.4F, -2, 1, 4, 4), PartPose.ZERO);

        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2, 0, -2, 4, 12, 4).texOffs(0, 34).addBox(-2, 6, -2, 4, 6, 4, new CubeDeformation(0.45F)), PartPose.offset(-1.9F, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2, 0, -2, 4, 12, 4).texOffs(0, 34).mirror().addBox(-2, 6, -2, 4, 6, 4, new CubeDeformation(0.45F)), PartPose.offset(1.9F, 12, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createDeckhand() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        PartDefinition root = mesh.getRoot();
        // brass diving helmet instead of a face
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(64, 0).addBox(-5, -9.6F, -5, 10, 10, 10), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("rings", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-3.5F, -8.2F, -6, 7, 7, 1)
                .texOffs(104, 10).addBox(-1.5F, -11.6F, -1.5F, 3, 2, 3)
                .texOffs(84, 36).addBox(-5.6F, -1.2F, -5.6F, 11.2F, 1.8F, 11.2F)
                .texOffs(0, 40).addBox(4.8F, -7.2F, -2.4F, 1, 5, 5).texOffs(0, 40).addBox(-5.8F, -7.2F, -2.4F, 1, 5, 5), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4), PartPose.ZERO);
        body.addOrReplaceChild("tank", CubeListBuilder.create().texOffs(64, 22).addBox(-3, 1, 2, 6, 9, 4).texOffs(104, 16).addBox(-1, -0.6F, 3, 2, 1.8F, 2), PartPose.ZERO);
        body.addOrReplaceChild("hose", CubeListBuilder.create().texOffs(86, 22).addBox(-0.7F, 0, -0.7F, 1.4F, 7, 1.4F), PartPose.offsetAndRotation(3.4F, -3.8F, 4.8F, -8 * RAD, 0, 18 * RAD));
        PartDefinition ra = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3, -2, -2, 4, 12, 4), PartPose.offset(-5, 2, 0));
        // oversized wrench
        ra.addOrReplaceChild("wrench", CubeListBuilder.create().texOffs(64, 66).addBox(-1.7F, 8.3F, -11, 1.4F, 1.4F, 13)
                .texOffs(96, 66).addBox(-1.8F, 6.6F, -13.4F, 1.6F, 4.8F, 2.6F).texOffs(96, 76).addBox(-1.8F, 9.8F, -16, 1.6F, 1.6F, 3).texOffs(96, 76).addBox(-1.8F, 6.6F, -15.2F, 1.6F, 1.6F, 2.2F), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1, -2, -2, 4, 12, 4), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(-1.9F, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(1.9F, 12, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(PipeCrewEntity e, float limbSwing, float limbAmount, float age, float yaw, float pitch) {
        super.setupAnim(e, limbSwing, limbAmount, age, yaw, pitch);
        if (e.isVenting()) {
            float shake = Mth.sin(age * 2.4F) * 0.06F;
            this.leftArm.xRot = -2.9F + shake;
            this.leftArm.zRot = 0.15F;
            this.rightArm.xRot = -0.7F;
            this.rightArm.zRot = 0.7F + shake;
            this.head.xRot -= 0.35F;
            this.body.zRot = shake * 0.4F;
        } else {
            this.body.zRot = 0;
            this.rightArm.xRot -= 0.35F;     // weapon carried ready
        }
    }
}
