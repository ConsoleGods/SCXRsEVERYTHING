package com.scxr.everything.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.doe.DoeEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class DoeRenderer extends MobRenderer<DoeEntity, DoeRenderer.Model> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(ScxrsEverything.MODID, "doe"), "main");
    private static final ResourceLocation TEXTURE = new ResourceLocation(ScxrsEverything.MODID, "textures/entity/doe.png");

    public DoeRenderer(EntityRendererProvider.Context ctx) { super(ctx, new Model(ctx.bakeLayer(LAYER)), 0.5F); }

    /** Set while the dialogue screen draws him, where a name tag would only be in the way. */
    public static boolean portrait;

    @Override protected boolean shouldShowName(@NotNull DoeEntity e) { return !portrait && super.shouldShowName(e); }
    @Override public @NotNull ResourceLocation getTextureLocation(@NotNull DoeEntity e) { return TEXTURE; }
    @Override protected void scale(@NotNull DoeEntity e, PoseStack pose, float partial) { pose.scale(0.9375F, 0.9375F, 0.9375F); }

    /** While he yells, the words hang over his head. */
    @Override
    public void render(@NotNull DoeEntity e, float yaw, float partial, @NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light) {
        super.render(e, yaw, partial, pose, buffers, light);
        if (e.getYell() <= 0 || portrait) return;
        float t = DoeEntity.YELL_TIME - e.getYell() + partial, pop = Math.min(1, t / 4) * (1 + 0.3F * Math.max(0, 1 - t / 10));
        Component text = Component.translatable("doe.scxrs_everything.yell");
        pose.pushPose();
        pose.translate(0, e.getBbHeight() + 0.85, 0);
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 1.7F) * 4 * Math.max(0, 1 - t / 30)));
        pose.scale(-0.027F * pop, -0.027F * pop, 0.027F);
        Font font = this.getFont();
        font.drawInBatch(text, -font.width(text) / 2F, 0, 0xFFFF3B4E, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0x66000000, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    public static class Model extends HumanoidModel<DoeEntity> {
        private final ModelPart jaw;

        public Model(ModelPart root) {
            super(root);
            this.jaw = this.head.getChild("jaw");
        }

        public static LayerDefinition create() {
            MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
            PartDefinition root = mesh.getRoot();
            PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8)
                    .texOffs(32, 0).addBox(-1, -4.2F, -5.6F, 2, 2.6F, 1.8F), PartPose.ZERO);
            root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
            head.addOrReplaceChild("fedora", CubeListBuilder.create().texOffs(64, 0).addBox(-6.5F, -8.2F, -6.5F, 13, 1, 13)
                    .texOffs(64, 14).addBox(-4.5F, -12.2F, -4.5F, 9, 4, 9).texOffs(64, 27).addBox(-3, -13, -3.5F, 6, 1, 7), PartPose.rotation(-0.10F, 0, 0.09F));
            head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(40, 0).addBox(-2, 0, -0.35F, 4, 1.8F, 0.4F), PartPose.offset(0, -1.7F, -4.02F));
            PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4)
                    .texOffs(16, 32).addBox(-4, 0, -2, 8, 12, 4, new CubeDeformation(0.4F)), PartPose.ZERO);
            body.addOrReplaceChild("coat_l", CubeListBuilder.create().texOffs(64, 36).addBox(0, 0, -2.5F, 4.5F, 8, 5), PartPose.offsetAndRotation(0, 11.7F, 0, 0, 0, -0.07F));
            body.addOrReplaceChild("coat_r", CubeListBuilder.create().texOffs(64, 50).addBox(-4.5F, 0, -2.5F, 4.5F, 8, 5), PartPose.offsetAndRotation(0, 11.7F, 0, 0, 0, 0.07F));
            body.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(84, 36).addBox(-4.6F, -1.4F, -2.7F, 9.2F, 2.4F, 5.4F), PartPose.ZERO);
            root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3, -2, -2, 4, 12, 4).texOffs(40, 32).addBox(-3, -2, -2, 4, 10, 4, new CubeDeformation(0.4F)), PartPose.offset(-5, 2, 0));
            PartDefinition la = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1, -2, -2, 4, 12, 4).texOffs(40, 32).mirror().addBox(-1, -2, -2, 4, 10, 4, new CubeDeformation(0.4F)), PartPose.offset(5, 2, 0));
            la.addOrReplaceChild("briefcase", CubeListBuilder.create().texOffs(84, 50).addBox(-0.2F, 11, -5, 2.4F, 7, 10).texOffs(110, 50).addBox(0.5F, 9.8F, -1.5F, 1, 1.4F, 3), PartPose.ZERO);
            root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(-1.9F, 12, 0));
            root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(1.9F, 12, 0));
            return LayerDefinition.create(mesh, 128, 128);
        }

        @Override
        public void setupAnim(@NotNull DoeEntity e, float limbSwing, float limbAmount, float age, float yaw, float pitch) {
            super.setupAnim(e, limbSwing, limbAmount, age, yaw, pitch);
            this.leftArm.xRot *= 0.35F;      // the briefcase keeps that arm down
            this.jaw.y = -1.7F;
            this.jaw.visible = e.getYell() > 0;
            if (e.getYell() > 0) {
                float shake = Mth.sin(age * 2.6F) * 0.12F;
                this.rightArm.xRot = -2.5F + shake;
                this.rightArm.zRot = -0.45F;
                this.leftArm.xRot = -0.55F - shake;
                this.leftArm.zRot = -0.75F;
                this.head.xRot -= 0.18F + shake * 0.4F;
                this.head.zRot = shake * 0.5F;
                this.jaw.yScale = 1.5F + Mth.sin(age * 1.7F) * 0.6F;
            } else {
                this.head.zRot = 0;
            }
        }
    }
}
