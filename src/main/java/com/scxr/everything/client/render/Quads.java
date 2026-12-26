package com.scxr.everything.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Small helpers for glowing flat quads in entity render types. */
final class Quads {
    private Quads() {}

    static void vertex(PoseStack.Pose pose, VertexConsumer vc, float x, float y, float z, float u, float v, float r, float g, float b, float a) {
        vc.vertex(pose.pose(), x, y, z).color(r, g, b, a).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0, 1, 0).endVertex();
    }

    /** A square in the XY plane, visible from both sides. */
    static void xy(PoseStack pose, VertexConsumer vc, float half, float r, float g, float b, float a) {
        PoseStack.Pose p = pose.last();
        vertex(p, vc, -half, -half, 0, 0, 1, r, g, b, a);
        vertex(p, vc, half, -half, 0, 1, 1, r, g, b, a);
        vertex(p, vc, half, half, 0, 1, 0, r, g, b, a);
        vertex(p, vc, -half, half, 0, 0, 0, r, g, b, a);
        vertex(p, vc, -half, half, 0, 0, 0, r, g, b, a);
        vertex(p, vc, half, half, 0, 1, 0, r, g, b, a);
        vertex(p, vc, half, -half, 0, 1, 1, r, g, b, a);
        vertex(p, vc, -half, -half, 0, 0, 1, r, g, b, a);
    }

    /** A square lying flat on the ground, visible from both sides. */
    static void xz(PoseStack pose, VertexConsumer vc, float half, float r, float g, float b) {
        PoseStack.Pose p = pose.last();
        vertex(p, vc, -half, 0, -half, 0, 0, r, g, b, 1);
        vertex(p, vc, -half, 0, half, 0, 1, r, g, b, 1);
        vertex(p, vc, half, 0, half, 1, 1, r, g, b, 1);
        vertex(p, vc, half, 0, -half, 1, 0, r, g, b, 1);
        vertex(p, vc, half, 0, -half, 1, 0, r, g, b, 1);
        vertex(p, vc, half, 0, half, 1, 1, r, g, b, 1);
        vertex(p, vc, -half, 0, half, 0, 1, r, g, b, 1);
        vertex(p, vc, -half, 0, -half, 0, 0, r, g, b, 1);
    }
}
