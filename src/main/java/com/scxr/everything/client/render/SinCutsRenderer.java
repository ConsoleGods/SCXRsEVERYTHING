package com.scxr.everything.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.entity.SinCutsEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

/** Thin red lines on the floor that turn into 37 sheets of light when they are cut. */
public class SinCutsRenderer extends EntityRenderer<SinCutsEntity> {
    public SinCutsRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override public @NotNull ResourceLocation getTextureLocation(@NotNull SinCutsEntity e) { return new ResourceLocation(ScxrsEverything.MODID, "textures/entity/sin_sigil.png"); }

    @Override
    public void render(@NotNull SinCutsEntity e, float yaw, float partial, @NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light) {
        float t = e.tickCount + partial;
        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());
        Matrix4f m = pose.last().pose();
        float[][] lines = e.lines();
        for (int i = 0; i < lines.length; i++) {
            float appear = Mth.clamp((t - i * 0.6F) / 4, 0, 1);         // they flick on one after another
            if (appear <= 0) continue;
            float c = Mth.cos(lines[i][0]), s = Mth.sin(lines[i][0]), off = lines[i][1], half = Mth.sqrt(SinCutsEntity.RADIUS * SinCutsEntity.RADIUS - off * off);
            float ox = -s * off, oz = c * off, x0 = ox - c * half, z0 = oz - s * half, x1 = Mth.lerp(appear, x0, ox + c * half), z1 = Mth.lerp(appear, z0, oz + s * half);
            if (t < SinCutsEntity.FUSE) {
                float glow = 0.35F + 0.45F * t / SinCutsEntity.FUSE, w = SinCutsEntity.HALF_WIDTH;
                Bolts.ribbon(m, vc, x0, 0.07F, z0, x1, 0.07F, z1, -s * w, 0, c * w, 0.9F, 0.02F, 0.08F, glow * 0.35F);
                Bolts.ribbon(m, vc, x0, 0.09F, z0, x1, 0.09F, z1, -s * 0.05F, 0, c * 0.05F, 1, 0.5F, 0.55F, glow);
            } else {
                float f = Mth.clamp(1 - (t - SinCutsEntity.FUSE) / SinCutsEntity.BURST, 0, 1), h = 5.5F, lean = lines[i][2] * h;
                sheet(m, vc, x0, z0, x1, z1, -s * lean, c * lean, h, 0.95F, 0.05F, 0.14F, f * f * 0.42F);
                Bolts.ribbon(m, vc, x0, 1.3F, z0, x1, 1.3F, z1, 0, 0.09F * f, 0, 1, 0.9F, 0.92F, f);
                Bolts.ribbon(m, vc, x0, 0.08F, z0, x1, 0.08F, z1, -s * 0.12F, 0, c * 0.12F, 1, 0.7F, 0.75F, f);
            }
        }
    }

    private static void sheet(Matrix4f m, VertexConsumer vc, float x0, float z0, float x1, float z1, float lx, float lz, float h, float r, float g, float b, float a) {
        for (int side = 0; side < 2; side++) {
            float ax = side == 0 ? x0 : x1, az = side == 0 ? z0 : z1, bx = side == 0 ? x1 : x0, bz = side == 0 ? z1 : z0;
            vc.vertex(m, ax, 0, az).color(r, g, b, a).endVertex();
            vc.vertex(m, bx, 0, bz).color(r, g, b, a).endVertex();
            vc.vertex(m, bx + lx, h, bz + lz).color(r * 0.4F, 0, 0, 0).endVertex();
            vc.vertex(m, ax + lx, h, az + lz).color(r * 0.4F, 0, 0, 0).endVertex();
        }
    }
}
