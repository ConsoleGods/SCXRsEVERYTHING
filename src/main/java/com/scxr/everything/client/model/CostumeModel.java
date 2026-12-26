package com.scxr.everything.client.model;

import com.scxr.everything.ScxrsEverything;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/** 3D outfits. The humanoid parts themselves are empty; each outfit piece is a child that is shown for its own slot. */
public class CostumeModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation BUNNY = new ModelLayerLocation(new ResourceLocation(ScxrsEverything.MODID, "bunny_outfit"), "main");
    public static final ModelLayerLocation MAID = new ModelLayerLocation(new ResourceLocation(ScxrsEverything.MODID, "maid_dress"), "main");
    private static final float RAD = Mth.DEG_TO_RAD;

    private final ModelPart rootPart;

    public CostumeModel(ModelPart root) {
        super(root);
        this.rootPart = root;
    }

    private static MeshDefinition empty() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12, 0));
        return mesh;
    }

    public static LayerDefinition createBunny() {
        MeshDefinition mesh = empty();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.getChild("head");
        PartDefinition ears = head.addOrReplaceChild("ears", CubeListBuilder.create().texOffs(0, 0).addBox(-4.6F, -8.8F, -0.9F, 9.2F, 1, 1.8F)
                .texOffs(0, 0).addBox(-4.8F, -8.4F, -0.7F, 0.8F, 4, 1.4F).texOffs(0, 0).addBox(4.0F, -8.4F, -0.7F, 0.8F, 4, 1.4F), PartPose.ZERO);
        ears.addOrReplaceChild("right", CubeListBuilder.create().texOffs(0, 6).addBox(-1.5F, -7, -0.5F, 3, 7, 1), PartPose.offsetAndRotation(-2.1F, -8.6F, 0, -6 * RAD, 0, -12 * RAD))
                .addOrReplaceChild("tip", CubeListBuilder.create().texOffs(10, 6).addBox(-1.5F, -4, -0.5F, 3, 4, 1), PartPose.offsetAndRotation(0, -6.8F, 0, 8 * RAD, 0, -6 * RAD));
        ears.addOrReplaceChild("left", CubeListBuilder.create().texOffs(0, 6).mirror().addBox(-1.5F, -7, -0.5F, 3, 7, 1), PartPose.offsetAndRotation(2.1F, -8.6F, 0, -6 * RAD, 0, 12 * RAD))
                .addOrReplaceChild("tip", CubeListBuilder.create().texOffs(10, 6).mirror().addBox(-1.5F, -4, -0.5F, 3, 4, 1), PartPose.offsetAndRotation(0, -6.6F, 0, 74 * RAD, 0, 8 * RAD));

        PartDefinition body = root.getChild("body");
        PartDefinition top = body.addOrReplaceChild("top", CubeListBuilder.create().texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4, new CubeDeformation(0.42F)), PartPose.ZERO);
        top.addOrReplaceChild("tie_r", CubeListBuilder.create().texOffs(20, 0).addBox(-2.6F, -1, -0.5F, 2.6F, 2, 1), PartPose.offsetAndRotation(0, 0.9F, -2.9F, 0, 14 * RAD, 10 * RAD));
        top.addOrReplaceChild("tie_l", CubeListBuilder.create().texOffs(20, 0).mirror().addBox(0, -1, -0.5F, 2.6F, 2, 1), PartPose.offsetAndRotation(0, 0.9F, -2.9F, 0, -14 * RAD, -10 * RAD));
        top.addOrReplaceChild("knot", CubeListBuilder.create().texOffs(30, 0).addBox(-0.6F, 0.2F, -3.7F, 1.2F, 1.4F, 1.2F), PartPose.ZERO);
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(36, 0).addBox(-2, 9.2F, 2.0F, 4, 4, 3.4F)
                .texOffs(36, 0).addBox(-1.4F, 8.7F, 2.6F, 2.8F, 5, 2.4F).texOffs(36, 0).addBox(-2.5F, 9.8F, 2.6F, 5, 2.8F, 2.4F), PartPose.ZERO);
        body.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(16, 32).addBox(-4, 8, -2, 8, 4, 4, new CubeDeformation(0.26F)), PartPose.ZERO);

        root.getChild("right_arm").addOrReplaceChild("sleeve", CubeListBuilder.create().texOffs(40, 16).addBox(-3, -2, -2, 4, 12, 4, new CubeDeformation(0.32F)), PartPose.ZERO);
        root.getChild("left_arm").addOrReplaceChild("sleeve", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1, -2, -2, 4, 12, 4, new CubeDeformation(0.32F)), PartPose.ZERO);
        for (String side : new String[]{"right_leg", "left_leg"}) {
            PartDefinition leg = root.getChild(side);
            boolean left = side.startsWith("left");
            leg.addOrReplaceChild("tights", CubeListBuilder.create().texOffs(0, 16).mirror(left).addBox(-2, 0, -2, 4, 12, 4, new CubeDeformation(0.24F)), PartPose.ZERO);
            leg.addOrReplaceChild("boot", CubeListBuilder.create().texOffs(0, 34).mirror(left).addBox(-2, 7, -2, 4, 5, 4, new CubeDeformation(0.5F))
                    .texOffs(0, 48).mirror(left).addBox(-2, 9.8F, -3.6F, 4, 2.6F, 1.4F, new CubeDeformation(0.1F))
                    .texOffs(16, 44).mirror(left).addBox(-2.4F, 6.2F, -2.4F, 4.8F, 1.2F, 4.8F, new CubeDeformation(0.25F)), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createMaid() {
        MeshDefinition mesh = empty();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.getChild("body");
        PartDefinition top = body.addOrReplaceChild("top", CubeListBuilder.create().texOffs(0, 0).addBox(-4, 0, -2, 8, 12, 4, new CubeDeformation(0.4F)), PartPose.ZERO);
        // skirt: three widening tiers with a frill at the hem
        top.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-5, 9.4F, -3, 10, 3, 6)
                .texOffs(0, 28).addBox(-6, 12.2F, -4, 12, 3, 8)
                .texOffs(0, 40).addBox(-7, 15.0F, -5, 14, 3, 10)
                .texOffs(0, 54).addBox(-7.6F, 17.6F, -5.6F, 15.2F, 1.4F, 11.2F), PartPose.ZERO);
        top.addOrReplaceChild("apron", CubeListBuilder.create().texOffs(56, 0).addBox(-3.5F, 0, -0.35F, 7, 8.6F, 0.7F), PartPose.offsetAndRotation(0, 9.8F, -3.2F, -15 * RAD, 0, 0));
        top.addOrReplaceChild("bow_front", CubeListBuilder.create().texOffs(56, 14).addBox(-1.8F, 0.6F, -3.2F, 3.6F, 1.8F, 0.8F).texOffs(66, 14).addBox(-0.5F, 0.9F, -3.5F, 1, 1.2F, 1), PartPose.ZERO);
        for (int s = -1; s <= 1; s += 2) {
            top.addOrReplaceChild("bow_back" + s, CubeListBuilder.create().texOffs(56, 20).mirror(s > 0).addBox(s < 0 ? -6 : 0, -2.4F, -0.5F, 6, 4.4F, 1), PartPose.offsetAndRotation(0, 9.2F, 3.4F, 0, 18 * s * RAD, -16 * s * RAD));
            top.addOrReplaceChild("ribbon" + s, CubeListBuilder.create().texOffs(72, 20).mirror(s > 0).addBox(-1.2F, 0, -0.3F, 2.4F, 8.6F, 0.6F), PartPose.offsetAndRotation(0.8F * s, 9.8F, 3.6F, 19 * RAD, 0, -11 * s * RAD));
        }
        top.addOrReplaceChild("knot", CubeListBuilder.create().texOffs(66, 14).addBox(-1, 8.2F, 2.7F, 2, 2, 1.6F), PartPose.ZERO);
        PartDefinition ra = root.getChild("right_arm"), la = root.getChild("left_arm");
        for (int s = -1; s <= 1; s += 2) {
            PartDefinition arm = s < 0 ? ra : la;
            float x = s < 0 ? -3 : -1;
            arm.addOrReplaceChild("sleeve", CubeListBuilder.create()
                    .texOffs(56, 32).mirror(s > 0).addBox(x, -2, -2, 4, 4, 4, new CubeDeformation(0.85F))
                    .texOffs(56, 42).mirror(s > 0).addBox(x, 2.4F, -2, 4, 1, 4, new CubeDeformation(0.6F))
                    .texOffs(76, 32).mirror(s > 0).addBox(x, 7, -2, 4, 2, 4, new CubeDeformation(0.4F)), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    public void showOnly(EquipmentSlot slot) {
        show(this.head, "ears", slot == EquipmentSlot.HEAD);
        show(this.body, "top", slot == EquipmentSlot.CHEST);
        show(this.rightArm, "sleeve", slot == EquipmentSlot.CHEST);
        show(this.leftArm, "sleeve", slot == EquipmentSlot.CHEST);
        show(this.body, "tail", slot == EquipmentSlot.LEGS);
        show(this.body, "hips", slot == EquipmentSlot.LEGS);
        for (ModelPart leg : new ModelPart[]{this.rightLeg, this.leftLeg}) {
            show(leg, "tights", slot == EquipmentSlot.LEGS);
            show(leg, "boot", slot == EquipmentSlot.FEET);
        }
    }

    private static void show(ModelPart parent, String child, boolean visible) {
        if (parent.hasChild(child)) parent.getChild(child).visible = visible;
    }
}
