package com.scxr.everything.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.entity.SinSigilEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class SinSigilRenderer extends EntityRenderer<SinSigilEntity> {
    private static final ResourceLocation SIGIL = new ResourceLocation(ScxrsEverything.MODID, "textures/entity/sin_sigil.png");
    private static final RenderType RUNES = RenderType.eyes(SIGIL);
    private static final RenderType FILL = RenderType.eyes(new ResourceLocation(ScxrsEverything.MODID, "textures/entity/sin_sigil_fill.png"));
    private static final RenderType PILLAR = RenderType.eyes(new ResourceLocation(ScxrsEverything.MODID, "textures/entity/sin_pillar.png"));

    public SinSigilRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override public @NotNull ResourceLocation getTextureLocation(@NotNull SinSigilEntity e) { return SIGIL; }

    @Override
    public void render(@NotNull SinSigilEntity e, float yaw, float partial, @NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light) {
        float t = e.tickCount + partial, fuse = e.getFuse(), r = e.getRadius();
        float k = Mth.clamp(t / fuse, 0, 1);
        float fade = t > fuse ? Mth.clamp(1 - (t - fuse) / SinSigilEntity.BURST_TICKS, 0, 1) : Mth.clamp(t / 5, 0, 1);
        float red = 1, green = Mth.lerp(k, 0.45F, 0.25F), blue = Mth.lerp(k, 1.0F, 0.3F);

        if (e.isLightning()) {
            if (fuse > 4 && t < fuse) {
                pose.pushPose();
                pose.translate(0, 0.07, 0);
                pose.mulPose(Axis.YP.rotationDegrees(-t * 9));
                Quads.xz(pose, buffers.getBuffer(RUNES), r, 1, 0.10F, 0.18F);
                pose.translate(0, 0.02, 0);
                Quads.xz(pose, buffers.getBuffer(FILL), r * k, 0.95F, 0.05F, 0.12F);
                pose.popPose();
            }
            if (t >= fuse) {
                float a = Mth.clamp(1 - (t - fuse) / 9, 0, 1);
                if (((int) t & 3) == 2) a *= 0.45F;       // flicker
                VertexConsumer vc = buffers.getBuffer(RenderType.lightning());
                long seed = e.getId() * 31L + (int) (t / 3);
                Bolts.bolt(pose, vc, seed, (e.getId() * 7 % 11) - 5, 42, (e.getId() * 13 % 11) - 5, 0, 0, 0, 3.2F, 0.17F, 16, 1, 0.12F, 0.22F, a);
                for (int i = 0; i < 5; i++) {
                    float q = i * 1.2566F + e.getId();
                    Bolts.bolt(pose, vc, seed + i, 0, 0.2F, 0, Mth.cos(q) * r * 1.2F, 0.1F, Mth.sin(q) * r * 1.2F, 0.6F, 0.05F, 4, 1, 0.12F, 0.22F, a);
                }
            }
            return;
        }
        pose.pushPose();
        pose.translate(0, 0.06, 0);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(t * 2.4F));
        // the ring in the texture touches the edge of the quad, so what you see is exactly what gets hit
        Quads.xz(pose, buffers.getBuffer(RUNES), r, red * fade, green * fade, blue * fade);
        pose.popPose();
        pose.translate(0, 0.02, 0);
        float f = fade * (0.35F + 0.5F * k);
        Quads.xz(pose, buffers.getBuffer(FILL), r * k, red * f, green * f * 0.4F, blue * f);

        if (t > fuse) {
            float half = r * (0.35F + 0.65F * fade), h = 14 * (1.3F - 0.3F * fade);
            VertexConsumer vc = buffers.getBuffer(PILLAR);
            for (int i = 0; i < 6; i++) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(i * 30 + t * 6));
                PoseStack.Pose p = pose.last();
                for (int side = 0; side < 2; side++) {
                    float x = side == 0 ? half : -half;
                    Quads.vertex(p, vc, -x, 0, 0, 0, 1, fade, fade, fade, 1);
                    Quads.vertex(p, vc, x, 0, 0, 1, 1, fade, fade, fade, 1);
                    Quads.vertex(p, vc, x, h, 0, 1, 0, fade, fade, fade, 1);
                    Quads.vertex(p, vc, -x, h, 0, 0, 0, fade, fade, fade, 1);
                }
                pose.popPose();
            }
        }
        pose.popPose();
    }
}
