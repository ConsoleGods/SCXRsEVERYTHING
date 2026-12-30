package com.scxr.everything.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

import java.util.Random;

/** Jagged glowing bolts, drawn into RenderType.lightning() (additive, position + colour). */
final class Bolts {
    private Bolts() {}

    /** From a to b with a bright core and a wide glow. */
    static void bolt(PoseStack pose, VertexConsumer vc, long seed, float ax, float ay, float az, float bx, float by, float bz, float jag, float width, int parts, float r, float g, float b, float a) {
        Random rnd = new Random(seed);
        Matrix4f m = pose.last().pose();
        float px = ax, py = ay, pz = az;
        for (int i = 1; i <= parts; i++) {
            float t = i / (float) parts, k = i == parts ? 0 : jag;
            float x = Mth.lerp(t, ax, bx) + (rnd.nextFloat() - 0.5F) * k, y = Mth.lerp(t, ay, by) + (rnd.nextFloat() - 0.5F) * k * 0.4F, z = Mth.lerp(t, az, bz) + (rnd.nextFloat() - 0.5F) * k;
            segment(m, vc, px, py, pz, x, y, z, width * 2.8F, r, g * 0.4F, b * 0.4F, a * 0.28F);
            segment(m, vc, px, py, pz, x, y, z, width * 1.4F, r, g, b, a * 0.5F);
            segment(m, vc, px, py, pz, x, y, z, width * 0.5F, 1, 0.85F, 0.88F, a);
            if (jag > 1 && parts > 6 && i > 2 && i < parts - 1 && rnd.nextInt(4) == 0) {   // side branch
                float ex = x + (rnd.nextFloat() - 0.5F) * jag * 5, ey = y - 3 - rnd.nextFloat() * 4, ez = z + (rnd.nextFloat() - 0.5F) * jag * 5, mx = (x + ex) / 2 + rnd.nextFloat() - 0.5F, mz = (z + ez) / 2 + rnd.nextFloat() - 0.5F;
                segment(m, vc, x, y, z, mx, (y + ey) / 2, mz, width, r, g, b, a * 0.6F);
                segment(m, vc, mx, (y + ey) / 2, mz, ex, ey, ez, width * 0.6F, r, g, b, a * 0.5F);
            }
            px = x; py = y; pz = z;
        }
    }

    private static void segment(Matrix4f m, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, float w, float r, float g, float b, float a) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
        // two crossed ribbons, each drawn from both sides
        float hx = -dz, hz = dx, hl = Mth.sqrt(hx * hx + hz * hz);
        if (hl < 1.0E-3F) { hx = 1; hz = 0; hl = 1; }
        hx = hx / hl * w; hz = hz / hl * w;
        ribbon(m, vc, x0, y0, z0, x1, y1, z1, hx, 0, hz, r, g, b, a);
        float cx = dy * hz, cy = dz * hx - dx * hz, cz = -dy * hx, cl = Mth.sqrt(cx * cx + cy * cy + cz * cz);
        if (cl > 1.0E-4F) ribbon(m, vc, x0, y0, z0, x1, y1, z1, cx / cl * w, cy / cl * w, cz / cl * w, r, g, b, a);
    }

    static void ribbon(Matrix4f m, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, float ox, float oy, float oz, float r, float g, float b, float a) {
        for (int s = -1; s <= 1; s += 2) {
            float x = ox * s, y = oy * s, z = oz * s;
            vc.vertex(m, x0 - x, y0 - y, z0 - z).color(r, g, b, a).endVertex();
            vc.vertex(m, x0 + x, y0 + y, z0 + z).color(r, g, b, a).endVertex();
            vc.vertex(m, x1 + x, y1 + y, z1 + z).color(r, g, b, a).endVertex();
            vc.vertex(m, x1 - x, y1 - y, z1 - z).color(r, g, b, a).endVertex();
        }
    }
}
