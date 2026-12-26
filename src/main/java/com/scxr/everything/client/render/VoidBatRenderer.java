package com.scxr.everything.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.entity.VoidBatEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class VoidBatRenderer extends EntityRenderer<VoidBatEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(ScxrsEverything.MODID, "void_bat"), "main");
    private static final ResourceLocation TEXTURE = new ResourceLocation(ScxrsEverything.MODID, "textures/entity/void_bat.png");
    private static final RenderType GLOW = RenderType.eyes(new ResourceLocation(ScxrsEverything.MODID, "textures/entity/void_bat_glow.png"));

    private final ModelPart root, right, left;

    public VoidBatRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.root = ctx.bakeLayer(LAYER);
        this.right = this.root.getChild("right");
        this.left = this.root.getChild("left");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, -3, 3, 3, 5)
                .texOffs(16, 0).addBox(-1.5F, -3.5F, -2.6F, 1, 2, 1).texOffs(16, 0).addBox(0.5F, -3.5F, -2.6F, 1, 2, 1), PartPose.ZERO);
        root.addOrReplaceChild("right", CubeListBuilder.create().texOffs(-8, 8).addBox(-10, 0, -4, 10, 0, 8), PartPose.offset(-1.2F, 0, 0));
        root.addOrReplaceChild("left", CubeListBuilder.create().texOffs(-8, 8).mirror().addBox(0, 0, -4, 10, 0, 8), PartPose.offset(1.2F, 0, 0));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override public @NotNull ResourceLocation getTextureLocation(@NotNull VoidBatEntity e) { return TEXTURE; }

    @Override
    public void render(@NotNull VoidBatEntity e, float yaw, float partial, @NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light) {
        float age = e.tickCount + partial;
        pose.pushPose();
        pose.translate(0, 0.25, 0);
        pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partial, e.yRotO, e.getYRot())));
        pose.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partial, e.xRotO, e.getXRot())));
        pose.scale(-1.5F, -1.5F, 1.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        float flap = Mth.sin(age * 1.3F + e.getId()) * 0.8F;
        this.right.zRot = flap;
        this.left.zRot = -flap;
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.root.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
        this.root.render(pose, buffers.getBuffer(GLOW), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
