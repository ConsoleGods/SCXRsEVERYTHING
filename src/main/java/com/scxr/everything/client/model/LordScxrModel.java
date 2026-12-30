package com.scxr.everything.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.entity.LordScxrEntity;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

/** Lord Scxr: curls, moustache, nose ring, long coat, one tattooed arm and huge bat wings. All animation is done in code. */
public class LordScxrModel extends HierarchicalModel<LordScxrEntity> implements ArmedModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(ScxrsEverything.MODID, "lord_scxr"), "main");

    private static final float RAD = Mth.DEG_TO_RAD;

    private final ModelPart root, all, body, head, rightArm, leftArm, rightLeg, leftLeg;
    private final ModelPart rightWing, leftWing, rightWingTip, leftWingTip, tailUpper, tailLower, frontRight, frontLeft;

    public LordScxrModel(ModelPart root) {
        this.root = root;
        this.all = root.getChild("all");
        this.body = this.all.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.rightWingTip = this.rightWing.getChild("tip");
        this.leftWingTip = this.leftWing.getChild("tip");
        this.tailUpper = this.body.getChild("tail_upper");
        this.tailLower = this.tailUpper.getChild("tail_lower");
        this.frontRight = this.body.getChild("front_right");
        this.frontLeft = this.body.getChild("front_left");
        this.rightLeg = this.all.getChild("right_leg");
        this.leftLeg = this.all.getChild("left_leg");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        // "all" pivots at the hips so he can bow and kneel
        PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 12, 0));
        CubeDeformation none = CubeDeformation.NONE;

        PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4, -12, -2, 8, 12, 4, none)
                .texOffs(24, 16).addBox(-4, -12, -2, 8, 12, 4, new CubeDeformation(0.35F)), PartPose.ZERO);

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8, none)
                .texOffs(32, 0).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(0.45F)), PartPose.offset(0, -12, 0));
        // loose curls: x, y, z, size, tilt
        float[][] curls = {
                {-3.6F, -8.6F, -3.2F, 3.0F, 18}, {-1.2F, -9.2F, -3.6F, 3.2F, -14}, {1.6F, -9.0F, -3.4F, 3.0F, 24}, {3.4F, -8.2F, -2.6F, 2.8F, -20},
                {-4.6F, -7.4F, -0.6F, 3.0F, 30}, {4.6F, -7.4F, -0.4F, 3.0F, -28}, {-2.4F, -9.6F, 0.2F, 3.6F, 12}, {1.8F, -9.7F, 0.4F, 3.6F, -10},
                {-3.8F, -8.0F, 3.4F, 3.2F, -22}, {0.2F, -8.8F, 3.8F, 3.4F, 16}, {3.8F, -7.8F, 3.2F, 3.2F, 26}, {-4.5F, -5.0F, 2.6F, 2.8F, 14},
                {4.5F, -5.0F, 2.6F, 2.8F, -16}, {-2.0F, -4.6F, 4.4F, 3.0F, -12}, {2.0F, -4.6F, 4.4F, 3.0F, 18}, {-4.5F, -4.2F, -0.8F, 2.2F, -20}, {4.5F, -4.2F, -0.8F, 2.2F, 22}};
        for (int i = 0; i < curls.length; i++) {
            float[] c = curls[i];
            float h = c[3] / 2;
            head.addOrReplaceChild("curl" + i, CubeListBuilder.create().texOffs(64, 0).addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3, new CubeDeformation(h - 1.5F)),
                    PartPose.offsetAndRotation(c[0], c[1], c[2], c[4] * RAD, c[4] * 1.7F * RAD, c[4] * -1.2F * RAD));
        }
        // one long curl hanging over the forehead
        head.addOrReplaceChild("fringe", CubeListBuilder.create().texOffs(78, 0).addBox(-0.5F, 0, -0.5F, 1, 3, 1, none), PartPose.offsetAndRotation(0.9F, -8.0F, -4.4F, 0, 0, -20 * RAD));
        head.addOrReplaceChild("fringe2", CubeListBuilder.create().texOffs(78, 0).addBox(-0.5F, 0, -0.5F, 1, 2, 1, none), PartPose.offsetAndRotation(-1.4F, -8.0F, -4.4F, 0, 0, 24 * RAD));
        // nose, moustache, septum ring
        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(84, 0).addBox(-0.75F, -4.4F, -4.7F, 1.5F, 2.0F, 1, none), PartPose.ZERO);
        head.addOrReplaceChild("stache_r", CubeListBuilder.create().texOffs(64, 8).addBox(-2.6F, 0, -0.5F, 2.6F, 0.9F, 1, none), PartPose.offsetAndRotation(0, -2.3F, -4.35F, 0, 0, -16 * RAD));
        head.addOrReplaceChild("stache_l", CubeListBuilder.create().texOffs(64, 8).mirror().addBox(0, 0, -0.5F, 2.6F, 0.9F, 1, none), PartPose.offsetAndRotation(0, -2.3F, -4.35F, 0, 0, 16 * RAD));
        head.addOrReplaceChild("ring", CubeListBuilder.create().texOffs(76, 8)
                .addBox(-0.55F, -2.55F, -5.0F, 0.3F, 0.45F, 0.4F, none).addBox(0.25F, -2.55F, -5.0F, 0.3F, 0.45F, 0.4F, none), PartPose.ZERO);

        // high collar
        body.addOrReplaceChild("collar_back", CubeListBuilder.create().texOffs(0, 40).addBox(-5, -5, 0, 10, 6, 1, none), PartPose.offsetAndRotation(0, -11.6F, 2.4F, -14 * RAD, 0, 0));
        body.addOrReplaceChild("collar_r", CubeListBuilder.create().texOffs(24, 40).addBox(0, -4.5F, -4.2F, 0.6F, 5, 5, none), PartPose.offsetAndRotation(-4.8F, -11.6F, 2.2F, 0, 14 * RAD, -12 * RAD));
        body.addOrReplaceChild("collar_l", CubeListBuilder.create().texOffs(24, 40).mirror().addBox(-0.6F, -4.5F, -4.2F, 0.6F, 5, 5, none), PartPose.offsetAndRotation(4.8F, -11.6F, 2.2F, 0, -14 * RAD, 12 * RAD));

        PartDefinition ra = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(48, 16).addBox(-3, -2, -2, 4, 12, 4, none)
                .texOffs(80, 16).addBox(-3, -2, -2, 4, 12, 4, new CubeDeformation(0.3F)), PartPose.offset(-5, -10, 0));
        PartDefinition la = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(64, 16).addBox(-1, -2, -2, 4, 12, 4, none), PartPose.offset(5, -10, 0));
        spikes(ra, -1.0F, 1);
        spikes(la, 1.0F, -1);

        // coat: long two-part tail behind, open panels in front
        body.addOrReplaceChild("tail_upper", CubeListBuilder.create().texOffs(52, 34).addBox(-4.8F, 0, -0.5F, 9.6F, 7, 1, none), PartPose.offset(0, -0.4F, 2.4F))
                .addOrReplaceChild("tail_lower", CubeListBuilder.create().texOffs(52, 43).addBox(-5.4F, 0, -0.5F, 10.8F, 6, 1, none), PartPose.offset(0, 6.9F, 0));
        body.addOrReplaceChild("front_right", CubeListBuilder.create().texOffs(36, 34).addBox(-2.2F, 0, -0.4F, 3.4F, 10, 0.8F, none), PartPose.offset(-2.6F, -0.4F, -2.3F));
        body.addOrReplaceChild("front_left", CubeListBuilder.create().texOffs(36, 34).mirror().addBox(-1.2F, 0, -0.4F, 3.4F, 10, 0.8F, none), PartPose.offset(2.6F, -0.4F, -2.3F));

        all.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(96, 16).addBox(-2, 0, -2, 4, 12, 4, none), PartPose.offset(-1.95F, 0, 0));
        all.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(96, 16).mirror().addBox(-2, 0, -2, 4, 12, 4, none), PartPose.offset(1.95F, 0, 0));

        // wings: flat membranes with solid bones
        for (int s = -1; s <= 1; s += 2) {
            boolean right = s < 0;
            CubeListBuilder inner = CubeListBuilder.create().mirror(!right);
            inner.texOffs(0, 76).addBox(right ? -16 : 0, -2, 0, 16, 20, 0, none);
            inner.texOffs(0, 62).addBox(right ? -16 : 0, -2.6F, -0.7F, 16, 1.4F, 1.4F, none);
            PartDefinition wing = body.addOrReplaceChild(right ? "right_wing" : "left_wing", inner, PartPose.offset(1.6F * s, -9.5F, 2.8F));
            CubeListBuilder outer = CubeListBuilder.create().mirror(!right);
            outer.texOffs(40, 76).addBox(right ? -20 : 0, -2, 0, 20, 24, 0, none);
            outer.texOffs(0, 68).addBox(right ? -20 : 0, -2.5F, -0.6F, 20, 1.1F, 1.1F, none);
            outer.texOffs(64, 12).addBox(right ? -0.6F : -0.6F, -5.0F, -0.6F, 1.2F, 3, 1.2F, none);
            wing.addOrReplaceChild("tip", outer, PartPose.offset(16.0F * s, 0, 0));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void spikes(PartDefinition arm, float x, int side) {
        PartDefinition pad = arm.addOrReplaceChild("pad", CubeListBuilder.create().texOffs(0, 50).addBox(-3, -1.6F, -2.8F, 6, 3, 5.6F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(x, -1.6F, 0, 0, 0, -10 * side * RAD));
        for (int i = 0; i < 3; i++) {
            pad.addOrReplaceChild("spike" + i, CubeListBuilder.create().texOffs(24, 52).addBox(-0.5F, -3.4F + i * 0.4F, -0.5F, 1, 3.4F, 1, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(side * (-2.0F + i * 1.9F), -1.4F, 0, 0, 0, -side * (34 - i * 18) * RAD));
        }
    }

    @Override public ModelPart root() { return this.root; }

    public ModelPart body() { return this.body; }
    public float leftArmPitch() { return this.leftArm.xRot + this.body.xRot; }
    public float leftArmYaw() { return this.leftArm.yRot; }
    public float lift() { return (12 - this.all.y) / 16.0F; }

    public void translateToHead(PoseStack pose) {
        this.root.translateAndRotate(pose);
        this.all.translateAndRotate(pose);
        this.body.translateAndRotate(pose);
        this.head.translateAndRotate(pose);
    }

    public void translateToBody(PoseStack pose) {
        this.root.translateAndRotate(pose);
        this.all.translateAndRotate(pose);
        this.body.translateAndRotate(pose);
    }

    @Override
    public void translateToHand(HumanoidArm side, PoseStack pose) {
        this.translateToBody(pose);
        (side == HumanoidArm.RIGHT ? this.rightArm : this.leftArm).translateAndRotate(pose);
    }

    /** 0 before a, 1 after b, smooth in between. */
    private static float ramp(float t, float a, float b) {
        float x = Mth.clamp((t - a) / (b - a), 0, 1);
        return x * x * (3 - 2 * x);
    }

    private static float mix(float a, float b, float k) { return a + (b - a) * k; }

    @Override
    public void setupAnim(LordScxrEntity e, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        limbAmount = Math.min(limbAmount, 1.0F);
        float breathe = Mth.sin(age * 0.07F);
        float t = age - e.attackStart;

        this.head.yRot = headYaw * RAD * 0.8F;
        this.head.xRot = headPitch * RAD;
        this.head.zRot = 6 * RAD;

        float swing = Mth.cos(limbSwing * 0.55F) * limbAmount;
        this.rightLeg.xRot = swing * 0.9F;
        this.leftLeg.xRot = -swing * 0.9F;
        this.rightLeg.zRot = 0.05F;
        this.leftLeg.zRot = -0.05F;
        this.rightArm.xRot = -swing * 0.5F - 0.12F;
        this.leftArm.xRot = swing * 0.5F;
        this.rightArm.zRot = 0.14F + breathe * 0.03F;
        this.leftArm.zRot = -0.14F - breathe * 0.03F;
        this.body.xRot = 0.06F + limbAmount * 0.12F;
        this.tailUpper.xRot = 0.10F + limbAmount * 0.65F + breathe * 0.03F;
        this.tailLower.xRot = 0.05F + limbAmount * 0.35F + Mth.sin(age * 0.11F) * 0.07F;
        this.frontRight.xRot = Math.min(0, this.rightLeg.xRot) - 0.05F;
        this.frontLeft.xRot = Math.min(0, this.leftLeg.xRot) - 0.05F;

        // wings half folded at rest
        float spread = 0.35F + breathe * 0.05F + limbAmount * 0.15F;

        if (e.deathTime > 0) {
            float k = ramp(e.deathTime + age - (int) age, 0, 40);
            this.kneel(k);
            this.head.xRot = mix(this.head.xRot, 0.9F, k);
            this.setWings(mix(spread, 0.0F, k), 0);
            return;
        }
        if (!e.isAwake()) {
            this.sleepPose(1, breathe);
            return;
        }

        switch (e.getAttack()) {
            case AWAKEN -> {
                float up = ramp(t, 14, 36), open = ramp(t, 36, 42) * (1 - ramp(t, 52, 60));
                this.sleepPose(1 - up, breathe);
                spread = mix(up * spread, 1.25F, open);
                this.rightArm.zRot += open * 1.1F;
                this.leftArm.zRot -= open * 1.1F;
                this.head.xRot -= open * 0.5F;
                if (up < 1) return;
            }
            case SLASH -> {
                float back = ramp(t, 0, 6), hit = ramp(t, 6, 9), back2 = ramp(t, 11, 15), hit2 = ramp(t, 15, 18), end = 1 - ramp(t, 20, 26);
                this.rightArm.xRot = (-2.5F * back + 2.2F * hit - 1.9F * back2 + 1.7F * hit2) * end;
                this.rightArm.yRot = (0.7F * back - 1.5F * hit + 1.0F * back2 - 0.6F * hit2) * end;
                this.body.yRot = (0.55F * back - 1.15F * hit + 1.2F * back2 - 0.8F * hit2) * end;
                this.leftArm.zRot -= 0.6F * end;
                spread += 0.25F * hit * end;
            }
            case GRASP -> {
                // the hand rises beside his face, then crushes
                float up = ramp(t, 0, 12), crush = ramp(t, 42, 46), end = 1 - ramp(t, 54, 64);
                this.leftArm.xRot = mix(this.leftArm.xRot, mix(-2.55F, -1.45F, crush), up * end);
                this.leftArm.zRot = mix(this.leftArm.zRot, mix(0.62F, 0.10F, crush), up * end);
                this.head.zRot = mix(this.head.zRot, 0.30F, up * end);
                this.head.xRot += 0.12F * up * end;
                spread += 0.45F * up * end;
            }
            case EXECUTE -> {
                float ready = ramp(t, 0, 16), go = ramp(t, 32, 34), end = 1 - ramp(t, 46, 58);
                this.body.xRot = mix(this.body.xRot, mix(0.45F, 0.75F, go), ready * end);
                this.rightArm.xRot = mix(this.rightArm.xRot, mix(0.9F, -1.75F, go), ready * end);
                this.rightArm.yRot = mix(0, mix(-0.5F, 0.35F, go), ready * end);
                this.leftArm.xRot = mix(this.leftArm.xRot, mix(-1.2F, 0.9F, go), ready * end);
                this.head.xRot -= 0.45F * ready * end;
                this.rightLeg.xRot = mix(this.rightLeg.xRot, 0.8F, ready * end);
                this.leftLeg.xRot = mix(this.leftLeg.xRot, -0.6F, ready * end);
                this.tailUpper.xRot += 0.9F * go * end;
                spread = mix(spread, mix(0.9F, -0.25F, go), ready * end);
            }
            case BATS -> {
                float up = ramp(t, 0, 9) * (1 - ramp(t, 36, 44));
                this.rightArm.zRot = mix(this.rightArm.zRot, 1.5F, up);
                this.leftArm.zRot = mix(this.leftArm.zRot, -1.5F, up);
                this.rightArm.xRot = mix(this.rightArm.xRot, -0.4F, up);
                this.leftArm.xRot = mix(this.leftArm.xRot, -0.4F, up);
                this.head.xRot -= 0.45F * up;
                spread = mix(spread, 1.2F + 0.18F * Mth.sin(age * 0.9F), up);
            }
            case BLACKOUT -> {
                float wrap = ramp(t, 0, 10) * (1 - ramp(t, 13, 17)), up = ramp(t, 13, 21), hit = ramp(t, 22, 25), end = 1 - ramp(t, 30, 38);
                spread = mix(spread, -0.75F, wrap);
                this.rightArm.xRot = mix(this.rightArm.xRot, mix(-2.9F, -0.3F, hit), up * end);
                this.body.xRot += 0.5F * hit * end;
                this.leftArm.zRot -= 0.5F * up * end;
            }
            case HORIZON -> {
                float rise = ramp(t, 0, 14), burst = ramp(t, 80, 84), end = 1 - ramp(t, 92, 104);
                float shake = Mth.sin(age * 1.9F) * 0.03F * ramp(t, 20, 80) * (1 - burst);
                this.rightArm.zRot = mix(this.rightArm.zRot, mix(0.5F, 1.9F, burst), rise * end);
                this.leftArm.zRot = mix(this.leftArm.zRot, mix(-0.5F, -1.9F, burst), rise * end);
                this.rightArm.xRot = mix(this.rightArm.xRot, mix(-1.5F, 0, burst), rise * end) + shake;
                this.leftArm.xRot = mix(this.leftArm.xRot, mix(-1.5F, 0, burst), rise * end) - shake;
                this.head.xRot = mix(this.head.xRot, mix(0.35F, -0.7F, burst), rise * end);
                this.all.y -= (4.0F + Mth.sin(age * 0.12F)) * rise * end;
                this.rightLeg.xRot = mix(this.rightLeg.xRot, 0.35F, rise * end);
                this.leftLeg.xRot = mix(this.leftLeg.xRot, 0.15F, rise * end);
                spread = mix(spread, mix(0.7F, 1.35F, burst), rise * end);
            }
            case SMOKE -> {
                float sit = ramp(t, 2, 14), hold = ramp(t, 16, 30);
                boolean pull = LordScxrEntity.isPulling((int) t);
                // floats cross-legged above the altar
                this.all.y -= (5.0F + Mth.sin(age * 0.09F) * 1.2F) * sit;
                this.rightLeg.xRot = mix(this.rightLeg.xRot, -1.45F, sit);
                this.leftLeg.xRot = mix(this.leftLeg.xRot, -1.45F, sit);
                this.rightLeg.yRot = -0.62F * sit;
                this.leftLeg.yRot = 0.62F * sit;
                this.rightLeg.zRot = 0.2F * sit;
                this.leftLeg.zRot = -0.2F * sit;
                this.frontRight.xRot = this.frontLeft.xRot = -1.35F * sit;
                this.body.xRot = mix(this.body.xRot, pull ? 0.16F : -0.10F, sit);
                this.leftArm.xRot = mix(this.leftArm.xRot, -1.22F, hold);
                this.leftArm.yRot = 0.66F * hold;
                this.leftArm.zRot = mix(this.leftArm.zRot, 0, hold);
                this.rightArm.xRot = mix(this.rightArm.xRot, -0.75F, sit);
                this.rightArm.zRot = mix(this.rightArm.zRot, 0.25F, sit);
                this.head.yRot *= 0.3F;
                this.head.zRot = 0;
                this.head.xRot = hold < 1 ? 0 : pull ? 0.42F : -0.62F;      // down to the pipe, then back to breathe out
                spread = mix(spread, pull ? 0.45F : 1.05F, sit);
            }
            case STAGGER -> {
                float k = ramp(t, 0, 6);
                this.kneel(k);
                this.head.xRot = mix(this.head.xRot, 0.75F, k) + Mth.sin(age * 1.7F) * 0.04F;
                this.rightArm.xRot = mix(this.rightArm.xRot, -0.8F, k);
                this.leftArm.xRot = mix(this.leftArm.xRot, -0.35F, k);
                spread = mix(spread, 0.1F, k);
            }
            case ASCEND -> {
                float curl = ramp(t, 0, 16) * (1 - ramp(t, 42, 45)), open = ramp(t, 42, 46), end = 1 - ramp(t, 70, 84), shake = Mth.sin(age * 2.3F) * 0.05F * curl;
                this.body.xRot = mix(this.body.xRot, 0.75F, curl) - 0.25F * open * end;
                this.head.xRot = mix(this.head.xRot, 0.6F, curl) - 0.75F * open * end;
                this.leftArm.xRot = mix(this.leftArm.xRot, -1.5F, curl) + shake;
                this.leftArm.yRot = 0.7F * curl;
                this.rightArm.xRot = mix(this.rightArm.xRot, -1.0F, curl) - shake;
                this.rightArm.zRot += 1.25F * open * end;
                this.leftArm.zRot -= 1.25F * open * end;
                spread = mix(mix(spread, -0.6F, curl), 1.35F, open * end);
            }
            case UNLEASH -> {
                float up = ramp(t, 18, 100) * (1 - ramp(t, 142, 164)), drop = ramp(t, 0, 20), burst = ramp(t, 102, 105), end = 1 - ramp(t, 146, 168);
                float shake = Mth.sin(age * 2.7F) * 0.05F * ramp(t, 40, 100) * (1 - burst);
                this.all.y -= 15.0F * up + Mth.sin(age * 0.1F) * up;
                // hangs in the air, head down... then throws it back
                this.head.xRot = mix(this.head.xRot, mix(0.85F, -0.85F, burst), drop * end);
                this.head.zRot *= 1 - drop * end;
                this.body.xRot = mix(this.body.xRot, mix(0.22F, -0.35F, burst), drop * end);
                this.rightArm.xRot = mix(this.rightArm.xRot, mix(0.15F, -0.3F, burst), drop * end) + shake;
                this.leftArm.xRot = mix(this.leftArm.xRot, mix(0.15F, -0.3F, burst), drop * end) - shake;
                this.rightArm.zRot = mix(this.rightArm.zRot, mix(0.35F + 0.5F * up, 1.75F, burst), drop * end);
                this.leftArm.zRot = mix(this.leftArm.zRot, mix(-0.35F - 0.5F * up, -1.75F, burst), drop * end);
                this.rightLeg.xRot = mix(this.rightLeg.xRot, 0.35F, up);
                this.leftLeg.xRot = mix(this.leftLeg.xRot, 0.12F, up);
                this.tailUpper.xRot += 0.4F * up;
                spread = mix(spread, mix(-0.2F - 0.5F * (1 - burst), 1.4F, burst), drop * end);
            }
            case WOLVES -> {
                float howl = ramp(t, 0, 7) * (1 - ramp(t, 16, 20)), point = ramp(t, 17, 22) * (1 - ramp(t, 34, 44));
                this.head.xRot -= 0.9F * howl;
                this.rightArm.xRot = mix(this.rightArm.xRot, -1.6F, point);
                this.rightArm.zRot = mix(this.rightArm.zRot, 0.05F, point);
                this.leftArm.zRot -= 0.8F * howl;
                this.body.xRot += 0.25F * point - 0.2F * howl;
                spread += 0.5F * Math.max(howl, point);
            }
            case FLASH -> {
                int step = e.getStage() == LordScxrEntity.BLACK_STORM ? 10 : 12, hits = e.getStage() == LordScxrEntity.BLACK_STORM ? 5 : 4;
                float u = t - 4, end = 4 + hits * step;
                if (u >= 0 && t < end) {
                    int k = (int) (u / step);
                    float v = u % step, back = ramp(v, 0, step - 5), hit = ramp(v, step - 5, step - 2), side = k % 2 == 0 ? 1 : -1;
                    this.rightArm.xRot = k % 3 == 2 ? -2.9F * back + 2.7F * hit : -1.5F;
                    this.rightArm.yRot = k % 3 == 2 ? 0 : side * (1.1F * back - 2.3F * hit);
                    this.rightArm.zRot = 0;
                    this.body.yRot = side * (0.6F * back - 1.3F * hit);
                    this.body.xRot = 0.35F;
                    this.leftArm.xRot = 0.8F;
                    this.rightLeg.xRot = 0.75F;
                    this.leftLeg.xRot = -0.65F;
                    this.tailUpper.xRot += 0.8F;
                    spread = 0.75F;
                } else if (u >= 0) {
                    float v = t - end, back = ramp(v, 0, 5), hit = ramp(v, 6, 9), rest = 1 - ramp(v, 14, 24);
                    this.rightArm.xRot = (-3.0F * back + 2.6F * hit) * rest;
                    this.leftArm.xRot = (-2.8F * back + 2.4F * hit) * rest;
                    this.leftArm.yRot = 0.4F * rest;
                    this.body.xRot += (-0.3F * back + 0.95F * hit) * rest;
                    this.all.y -= 7 * back * (1 - hit);
                    spread = mix(spread, mix(1.3F, 0.2F, hit), rest);
                }
            }
            case STORM -> {
                float up = ramp(t, 0, 12) * (1 - ramp(t, 96, 112));
                this.leftArm.xRot = mix(this.leftArm.xRot, -2.95F, up);
                this.leftArm.zRot = mix(this.leftArm.zRot, 0.15F + 0.06F * Mth.sin(age * 1.5F), up);
                this.head.xRot = mix(this.head.xRot, -0.65F, up);
                this.rightArm.zRot += 0.5F * up;
                this.all.y -= (3.5F + Mth.sin(age * 0.15F)) * up;
                spread = mix(spread, 1.2F + 0.1F * Mth.sin(age * 0.5F), up);
            }
            case CUTS -> {
                // draws once, faster than you can see, then slowly puts the sword away. That is when it all falls apart.
                float low = ramp(t, 0, 7), draw = ramp(t, 10, 12), sheath = ramp(t, 26, 50), done = ramp(t, 52, 54), end = 1 - ramp(t, 74, 92);
                this.body.xRot = mix(this.body.xRot, mix(0.55F, 0.12F, sheath), low * end);
                this.body.yRot = mix(mix(0.7F * low, -0.8F, draw), 0.35F, sheath) * end;
                this.rightArm.xRot = mix(this.rightArm.xRot, mix(mix(-0.75F, -1.5F, draw), -0.6F, sheath), low * end);
                this.rightArm.yRot = mix(mix(-1.15F * low, 1.15F, draw), -0.95F, sheath) * end;
                this.leftArm.xRot = mix(this.leftArm.xRot, -0.55F, low * end);
                this.leftArm.yRot = 0.35F * low * end;
                this.rightLeg.xRot = mix(this.rightLeg.xRot, -0.7F, low * (1 - sheath));
                this.leftLeg.xRot = mix(this.leftLeg.xRot, 0.8F, low * (1 - sheath));
                this.all.y += 1.6F * low * (1 - sheath);
                this.head.xRot = mix(this.head.xRot, mix(0.35F, -0.1F, done), low * end);
                spread = mix(spread, mix(0.05F, 0.9F, done), low * end);
            }
            default -> {}
        }
        this.setWings(spread, e.isEnraged() ? Mth.sin(age * 0.2F) * 0.08F : 0);
    }

    /** spread: -0.75 wrapped around him, 0 folded back, 1.3 fully open. */
    private void setWings(float spread, float flap) {
        float yaw = mix(1.15F, 0.12F, Mth.clamp(spread / 1.3F, 0, 1)) + flap;
        float tip = mix(-1.3F, 0.05F, Mth.clamp(spread / 1.3F, 0, 1));
        if (spread < 0) {
            float w = Mth.clamp(-spread / 0.75F, 0, 1);
            yaw = mix(1.15F, -1.0F, w);
            tip = mix(-1.3F, -1.45F, w);
        }
        float roll = mix(0.25F, -0.32F, Mth.clamp(spread / 1.3F, 0, 1));
        this.rightWing.yRot = yaw;
        this.leftWing.yRot = -yaw;
        this.rightWing.zRot = -roll;
        this.leftWing.zRot = roll;
        this.rightWingTip.yRot = tip;
        this.leftWingTip.yRot = -tip;
        this.rightWingTip.zRot = roll * 0.6F;
        this.leftWingTip.zRot = -roll * 0.6F;
    }

    /** Down on one knee. */
    private void kneel(float k) {
        this.all.y += 5.6F * k;
        this.body.xRot = mix(this.body.xRot, 0.42F, k);
        this.rightLeg.xRot = mix(this.rightLeg.xRot, 1.45F, k);
        this.rightLeg.y += 0.8F * k;
        this.leftLeg.xRot = mix(this.leftLeg.xRot, -1.25F, k);
        this.leftLeg.y += 1.5F * k;
        this.tailUpper.xRot = mix(this.tailUpper.xRot, 0.25F, k);
        this.tailLower.xRot = mix(this.tailLower.xRot, 0.6F, k);
        this.frontLeft.xRot = mix(this.frontLeft.xRot, -1.45F, k);
        this.frontRight.xRot = mix(this.frontRight.xRot, -0.3F, k);
    }

    private void sleepPose(float k, float breathe) {
        this.kneel(k);
        this.head.xRot = mix(this.head.xRot, 0.55F, k);
        this.head.yRot = mix(this.head.yRot, 0, k);
        this.rightArm.xRot = mix(this.rightArm.xRot, -1.35F, k);
        this.rightArm.yRot = mix(this.rightArm.yRot, -0.35F, k);
        this.leftArm.xRot = mix(this.leftArm.xRot, -1.0F, k);
        this.leftArm.yRot = mix(this.leftArm.yRot, 0.35F, k);
        this.setWings(mix(0.35F, -0.45F + breathe * 0.02F, k), 0);
    }
}
