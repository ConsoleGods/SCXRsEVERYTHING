package com.scxr.everything.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.client.model.PipeCrewModel;
import com.scxr.everything.entity.PipeCrewEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class PipeCrewRenderer extends MobRenderer<PipeCrewEntity, PipeCrewModel> {
    private final ResourceLocation texture;
    private final float scale;

    public PipeCrewRenderer(EntityRendererProvider.Context ctx, ModelLayerLocation layer, String name, float scale) {
        super(ctx, new PipeCrewModel(ctx.bakeLayer(layer)), 0.5F * scale);
        this.texture = new ResourceLocation(ScxrsEverything.MODID, "textures/entity/" + name + ".png");
        this.scale = scale;
        RenderType glow = RenderType.eyes(new ResourceLocation(ScxrsEverything.MODID, "textures/entity/" + name + "_glow.png"));
        this.addLayer(new EyesLayer<>(this) {
            @Override public @NotNull RenderType renderType() { return glow; }
        });
    }

    @Override protected void scale(@NotNull PipeCrewEntity e, PoseStack pose, float partial) { pose.scale(this.scale, this.scale, this.scale); }
    @Override public @NotNull ResourceLocation getTextureLocation(@NotNull PipeCrewEntity e) { return this.texture; }
}
