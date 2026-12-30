package com.scxr.everything.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.entity.ShadowWolfEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class ShadowWolfRenderer extends MobRenderer<ShadowWolfEntity, ShadowWolfRenderer.Model> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(ScxrsEverything.MODID, "shadow_wolf"), "main");
    private static final ResourceLocation TEXTURE = new ResourceLocation(ScxrsEverything.MODID, "textures/entity/shadow_wolf.png");
    private static final RenderType GLOW = RenderType.eyes(new ResourceLocation(ScxrsEverything.MODID, "textures/entity/shadow_wolf_glow.png"));

    public ShadowWolfRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new Model(ctx.bakeLayer(LAYER)), 0.6F);
        this.addLayer(new EyesLayer<>(this) {
            @Override public @NotNull RenderType renderType() { return GLOW; }
        });
    }

    @Override protected void scale(@NotNull ShadowWolfEntity e, PoseStack pose, float partial) { pose.scale(1.2F, 1.2F, 1.2F); }
    @Override public @NotNull ResourceLocation getTextureLocation(@NotNull ShadowWolfEntity e) { return TEXTURE; }

    public static class Model extends HierarchicalModel<ShadowWolfEntity> {
        private final ModelPart root, body, neck, head, jaw, tail, fr, fl, br, bl;

        public Model(ModelPart root) {
            super(RenderType::entityCutoutNoCull);
            this.root = root;
            this.body = root.getChild("body");
            this.neck = this.body.getChild("neck");
            this.head = this.neck.getChild("head");
            this.jaw = this.head.getChild("jaw");
            this.tail = this.body.getChild("tail");
            this.fr = root.getChild("fr"); this.fl = root.getChild("fl"); this.br = root.getChild("br"); this.bl = root.getChild("bl");
        }

        public static LayerDefinition create() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            float r = Mth.DEG_TO_RAD;
            PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-3.5F, -4, -7, 7, 8, 8)          // chest
                    .texOffs(30, 0).addBox(-2.5F, -3.2F, 1, 5, 6, 8), PartPose.offset(0, 11, 0));
            PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 16).addBox(-2.5F, -3, -5, 5, 6, 6), PartPose.offsetAndRotation(0, -1.8F, -5.5F, -28 * r, 0, 0));
            PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                    .texOffs(22, 16).addBox(-3, -3.2F, -5, 6, 5.4F, 5)
                    .texOffs(44, 16).addBox(-1.5F, -1.2F, -10, 3, 2.2F, 5)
                    .texOffs(0, 28).addBox(-3, -6.4F, -1.8F, 2, 3.6F, 1).texOffs(0, 28).mirror().addBox(1, -6.4F, -1.8F, 2, 3.6F, 1)
                    .texOffs(44, 24).addBox(-1.4F, 0.9F, -9.8F, 2.8F, 1.2F, 0.1F), PartPose.offsetAndRotation(0, -1.4F, -4, 28 * r, 0, 0));
            head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(44, 28).addBox(-1.3F, 0, -4.6F, 2.6F, 1, 4.8F).texOffs(44, 24).addBox(-1.2F, -1.1F, -4.5F, 2.4F, 1.2F, 0.1F), PartPose.offsetAndRotation(0, 1.2F, -4.8F, 16 * r, 0, 0));
            // smoke-like spikes along the back
            for (int i = 0; i < 6; i++) {
                PartDefinition parent = i < 2 ? neck : body;
                float z = i < 2 ? -2.5F + i * 3 : -6.0F + (i - 2) * 3.6F, y = i < 2 ? -2.6F : i < 4 ? -3.6F : -2.9F;
                parent.addOrReplaceChild("spike" + i, CubeListBuilder.create().texOffs(8, 28).addBox(-0.5F, -4.6F + i * 0.4F, -1.2F, 1, 5, 2.4F), PartPose.offsetAndRotation((i % 2 - 0.5F) * 0.8F, y, z, -48 * r, 0, (i % 2 - 0.5F) * 16 * r));
            }
            PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(18, 28).addBox(-1.2F, -1.2F, 0, 2.4F, 2.4F, 6), PartPose.offsetAndRotation(0, -1.8F, 8.4F, -22 * r, 0, 0));
            tail.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(18, 38).addBox(-1.7F, -1.7F, 0, 3.4F, 3.4F, 6), PartPose.offsetAndRotation(0, 0, 5.6F, 24 * r, 0, 0));
            for (String leg : new String[]{"fr", "fl", "br", "bl"}) {
                boolean front = leg.charAt(0) == 'f', right = leg.charAt(1) == 'r';
                root.addOrReplaceChild(leg, CubeListBuilder.create().texOffs(front ? 0 : 38, 36).mirror(!right).addBox(-1.2F, -1, -1.4F, 2.4F, 11, 2.8F).texOffs(0, 50).addBox(-1.4F, 8.8F, -2.6F, 2.8F, 1.3F, 4),
                        PartPose.offset((right ? -1 : 1) * (front ? 2.4F : 2.0F), 14, front ? -4.4F : 6.6F));
            }
            return LayerDefinition.create(mesh, 64, 64);
        }

        @Override public @NotNull ModelPart root() { return this.root; }

        @Override
        public void setupAnim(@NotNull ShadowWolfEntity e, float swing, float amount, float age, float yaw, float pitch) {
            this.root.getAllParts().forEach(ModelPart::resetPose);
            amount = Math.min(1, amount * 1.3F);
            // a bounding gallop: front and back pairs move against each other
            float g = swing * 0.75F;
            this.fr.xRot = Mth.cos(g) * 1.25F * amount;
            this.fl.xRot = Mth.cos(g + 0.5F) * 1.25F * amount;
            this.br.xRot = Mth.cos(g + 3.0F) * 1.2F * amount;
            this.bl.xRot = Mth.cos(g + 3.5F) * 1.2F * amount;
            this.body.y += Mth.sin(g) * 1.3F * amount;
            this.body.xRot = Mth.cos(g) * 0.14F * amount;
            this.neck.xRot += 0.35F * amount - Mth.cos(g) * 0.12F * amount;
            this.head.yRot = yaw * Mth.DEG_TO_RAD * 0.7F;
            this.head.xRot += pitch * Mth.DEG_TO_RAD * 0.6F - 0.3F * amount;
            this.jaw.xRot += 0.22F + 0.12F * Mth.sin(age * 0.35F) + this.attackTime * 0.5F;
            this.tail.xRot += 0.12F * Mth.sin(age * 0.2F) + 0.25F * amount;
            this.tail.yRot = 0.25F * Mth.sin(age * 0.16F);
        }
    }
}
