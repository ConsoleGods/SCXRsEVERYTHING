package com.scxr.everything.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.client.model.LordScxrModel;
import com.scxr.everything.entity.LordScxrEntity;
import com.scxr.everything.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class LordScxrRenderer extends MobRenderer<LordScxrEntity, LordScxrModel> {
    private static final ResourceLocation TEXTURE = tex("lord_scxr"), AWAKENED = tex("lord_scxr_awakened"), ENERGY = tex("sin_energy"), FLAMES = tex("sin_aura");
    private static final RenderType GLOW = RenderType.eyes(tex("lord_scxr_glow")), GLOW_AWAKENED = RenderType.eyes(tex("lord_scxr_awakened_glow"));
    private static final RenderType HALO = RenderType.eyes(tex("void_halo"));
    private static final RenderType DISK = RenderType.eyes(tex("void_disk"));
    private static final RenderType CORE = RenderType.entityCutoutNoCull(tex("void_core"));
    private static final int FLAME_FRAMES = 16;
    private static final float SCALE = 2.0F;

    private static ResourceLocation tex(String name) {
        return new ResourceLocation(ScxrsEverything.MODID, "textures/entity/" + name + ".png");
    }

    public LordScxrRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new LordScxrModel(ctx.bakeLayer(LordScxrModel.LAYER)), 1.1F);
        this.addLayer(new HaloLayer(this));
        this.addLayer(new GlowLayer(this));
        this.addLayer(new ItemInHandLayer<>(this, ctx.getItemInHandRenderer()) {
            @Override
            public void render(@NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light, @NotNull LordScxrEntity e, float limb, float amount, float partial, float age, float yaw, float pitch) {
                if (e.getAttack() != LordScxrEntity.Attack.SMOKE) super.render(pose, buffers, light, e, limb, amount, partial, age, yaw, pitch);
            }
        });
        this.addLayer(new BubblerLayer(this));
        this.addLayer(new BladesLayer(this));
        this.addLayer(new EnergyLayer(this));
    }

    private static float time(LordScxrEntity e, float partial) { return e.tickCount + partial - e.attackStart; }

    /** 0..1: how far into the last form he looks. The change happens inside the flash of the explosion. */
    private static boolean awakened(LordScxrEntity e) { return e.getStage() >= LordScxrEntity.BLACK_STORM; }

    @Override public @NotNull ResourceLocation getTextureLocation(@NotNull LordScxrEntity e) { return awakened(e) ? AWAKENED : TEXTURE; }

    private static float bodyScale(LordScxrEntity e, float partial) {
        float s = SCALE;
        if (e.getAttack() == LordScxrEntity.Attack.UNLEASH) s += 0.35F * Mth.clamp((time(e, partial) - 70) / 36, 0, 1);
        else if (awakened(e)) s += 0.35F;
        if (e.deathTime > 45) s *= Mth.clamp(1 - (e.deathTime + partial - 45) / 28.0F, 0.02F, 1);
        return s;
    }

    @Override
    protected void scale(@NotNull LordScxrEntity e, PoseStack pose, float partial) {
        float s = bodyScale(e, partial);
        pose.scale(s, s, s);
    }

    /** Keeps his face readable in the dark arena. */
    @Override protected int getBlockLightLevel(@NotNull LordScxrEntity e, @NotNull BlockPos pos) { return Math.max(e.getStage() >= LordScxrEntity.RED_SMOKE ? 15 : 11, super.getBlockLightLevel(e, pos)); }

    /** He kneels and collapses into the void instead of tipping over. */
    @Override protected float getFlipDegrees(@NotNull LordScxrEntity e) { return 0; }

    @Override
    public void render(@NotNull LordScxrEntity e, float yaw, float partial, @NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light) {
        super.render(e, yaw, partial, pose, buffers, light);
        float age = e.tickCount + partial, t = time(e, partial);
        if (e.isAlive() && e.getStage() >= LordScxrEntity.RED_SMOKE) this.afterimages(e, partial, pose, buffers);
        this.aura(e, partial, age, t, pose, buffers);

        float grow = 0;
        if (e.isAlive() && e.getAttack() == LordScxrEntity.Attack.HORIZON) {
            grow = t < 82 ? Mth.clamp((t - 6) / 76.0F, 0, 1) : Mth.clamp(1.6F - (t - 82) / 5.0F, 0, 1.6F);
        } else if (e.isAlive() && e.getAttack() == LordScxrEntity.Attack.UNLEASH) {
            grow = t < 104 ? 1.35F * Mth.clamp((t - 24) / 74.0F, 0, 1) : Mth.clamp(2.2F - (t - 104) / 3.0F, 0, 2.2F);
        } else if (e.deathTime > 20) {
            float d = e.deathTime + partial - 20;
            grow = Mth.clamp(d / 25.0F, 0, 1) * Mth.clamp((52 - d) / 10.0F, 0, 1);
        }
        if (grow <= 0) return;
        // a black hole opens above him
        float red = e.getStage() >= LordScxrEntity.RED_SMOKE ? 1 : 0;
        pose.pushPose();
        pose.translate(0, e.deathTime > 0 ? 2.0 : 6.4 + (e.getAttack() == LordScxrEntity.Attack.UNLEASH ? 2.6 : 0), 0);
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        blackHole(pose, buffers, 6.5F * grow, age * (red > 0 ? 9.0F : 4.0F), red);
        pose.popPose();
    }

    /** Red copies of him hang in the air where he just was. */
    private void afterimages(LordScxrEntity e, float partial, PoseStack pose, MultiBufferSource buffers) {
        double x = Mth.lerp(partial, e.xo, e.getX()), y = Mth.lerp(partial, e.yo, e.getY()), z = Mth.lerp(partial, e.zo, e.getZ());
        float s = bodyScale(e, partial);
        for (LordScxrEntity.Ghost g : e.ghosts) {
            float a = 1 - (e.tickCount - g.tick() + partial) / LordScxrEntity.GHOST_TICKS;
            double dx = g.x() - x, dy = g.y() - y, dz = g.z() - z;
            if (a <= 0 || dx * dx + dy * dy + dz * dz < 1.0) continue;
            pose.pushPose();
            pose.translate(dx, dy, dz);
            pose.mulPose(Axis.YP.rotationDegrees(180 - g.yaw()));
            pose.scale(-s, -s, s);
            pose.translate(0, -1.501F, 0);
            this.model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 0.12F, 0.18F, a * 0.55F);
            pose.popPose();
        }
    }

    /** The flames of his power: none, then red, then a storm of it. */
    private void aura(LordScxrEntity e, float partial, float age, float t, PoseStack pose, MultiBufferSource buffers) {
        if (!e.isAlive()) return;
        float k = e.getStage() == LordScxrEntity.BLACK_STORM ? 1.0F : e.getStage() == LordScxrEntity.RED_SMOKE ? 0.55F : 0;
        float size = k;
        if (e.getAttack() == LordScxrEntity.Attack.ASCEND) {
            k = t < 44 ? 0.4F * t / 44 : 1.0F - 0.45F * Mth.clamp((t - 60) / 24, 0, 1);
            size = t < 44 ? 0.4F : k + 0.5F * Mth.clamp(1 - (t - 44) / 14, 0, 1);
        } else if (e.getAttack() == LordScxrEntity.Attack.UNLEASH) {
            k = t < 104 ? 0.35F + 0.35F * t / 104 : 1.0F;
            size = t < 104 ? 0.55F + 0.3F * t / 104 : 1.0F + 0.9F * Mth.clamp(1 - (t - 104) / 26, 0, 1);
        }
        if (k <= 0) return;
        float lift = this.model.lift() * bodyScale(e, partial);
        VertexConsumer vc = buffers.getBuffer(RenderType.eyes(FLAMES));
        for (int i = 0; i < 2; i++) {
            int frame = (int) (age * 0.9F + i * 7) % FLAME_FRAMES;
            float v0 = frame / (float) FLAME_FRAMES, v1 = (frame + 1) / (float) FLAME_FRAMES, w = (2.3F + 3.0F * size) * (i == 0 ? 1 : 0.72F), h = (4.4F + 6.2F * size) * (i == 0 ? 1 : 0.8F);
            float bright = k * (i == 0 ? 0.75F : 0.9F), g = i == 0 ? 0.55F : 1.0F;
            pose.pushPose();
            pose.translate(0, lift - 0.25, 0);
            pose.mulPose(Axis.YP.rotationDegrees(-this.entityRenderDispatcher.camera.getYRot()));
            pose.translate(0, 0, i == 0 ? 0.9 : 0.6);       // behind him as you look at him
            if (i == 1) pose.scale(-1, 1, 1);
            PoseStack.Pose p = pose.last();
            for (int side = 0; side < 2; side++) {
                float a = side == 0 ? -w : w;
                Quads.vertex(p, vc, a, 0, 0, side, v1, bright, bright * g, bright * g, 1);
                Quads.vertex(p, vc, -a, 0, 0, 1 - side, v1, bright, bright * g, bright * g, 1);
                Quads.vertex(p, vc, -a, h, 0, 1 - side, v0, bright, bright * g, bright * g, 1);
                Quads.vertex(p, vc, a, h, 0, side, v0, bright, bright * g, bright * g, 1);
            }
            pose.popPose();
        }
        // sparks crawl over him in the last stage
        boolean charging = e.getAttack() == LordScxrEntity.Attack.UNLEASH || e.getAttack() == LordScxrEntity.Attack.ASCEND;
        if (e.getStage() < LordScxrEntity.BLACK_STORM && !charging) return;
        VertexConsumer arcs = buffers.getBuffer(RenderType.lightning());
        java.util.Random r = new java.util.Random((long) (age / 2) * 7919L + e.getId());
        pose.pushPose();
        pose.translate(0, lift, 0);
        for (int i = 0; i < (charging ? 7 : 4); i++) {
            float a = r.nextFloat() * Mth.TWO_PI, b = a + (r.nextFloat() - 0.5F) * 2.4F, reach = 1.0F + r.nextFloat() * (charging ? 1.6F : 0.9F);
            Bolts.bolt(pose, arcs, r.nextLong(), Mth.cos(a) * reach, 0.2F + r.nextFloat() * 4.4F, Mth.sin(a) * reach, Mth.cos(b) * reach * 1.3F, 0.2F + r.nextFloat() * 4.4F, Mth.sin(b) * reach * 1.3F, 0.7F, 0.035F, 6, 1, 0.15F, 0.25F, 0.9F);
        }
        pose.popPose();
    }

    private static void blackHole(PoseStack pose, MultiBufferSource buffers, float half, float spin, float red) {
        float g = 1 - 0.72F * red, b = 1 - 0.62F * red;
        Quads.xy(pose, buffers.getBuffer(HALO), half, 1, g, b, 1);
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(spin));
        Quads.xy(pose, buffers.getBuffer(DISK), half, 1, g, b, 1);
        pose.popPose();
        // solid black centre, slightly in front of the glow from either side
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(0, 0, side * 0.015F * half);
            Quads.xy(pose, buffers.getBuffer(CORE), half, 1, 1, 1, 1);
            pose.popPose();
        }
    }

    private static class GlowLayer extends RenderLayer<LordScxrEntity, LordScxrModel> {
        GlowLayer(RenderLayerParent<LordScxrEntity, LordScxrModel> parent) { super(parent); }

        @Override
        public void render(@NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light, LordScxrEntity e, float limb, float amount, float partial, float age, float yaw, float pitch) {
            float k = e.getStage() == LordScxrEntity.RED_SMOKE ? 0.85F + 0.15F * Mth.sin(age * 0.3F) : awakened(e) ? 0.8F + 0.2F * Mth.sin(age * 0.45F) : 1.0F;
            this.getParentModel().renderToBuffer(pose, buffers.getBuffer(awakened(e) ? GLOW_AWAKENED : GLOW), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, k, k, k, 1);
        }
    }

    /** Red energy washing over his body in the last stage. */
    private static class EnergyLayer extends RenderLayer<LordScxrEntity, LordScxrModel> {
        EnergyLayer(RenderLayerParent<LordScxrEntity, LordScxrModel> parent) { super(parent); }

        @Override
        public void render(@NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light, LordScxrEntity e, float limb, float amount, float partial, float age, float yaw, float pitch) {
            float k = awakened(e) ? 0.42F : e.getAttack() == LordScxrEntity.Attack.UNLEASH ? 0.4F * Mth.clamp(time(e, partial) / 100, 0, 1) : 0;
            if (k <= 0 || e.deathTime > 0) return;
            pose.pushPose();
            pose.scale(1.03F, 1.01F, 1.03F);
            this.getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.energySwirl(ENERGY, age * 0.012F % 1.0F, -age * 0.02F % 1.0F)), light, OverlayTexture.NO_OVERLAY, k, k * 0.10F, k * 0.16F, 1);
            pose.popPose();
        }
    }

    /** The Blood Bubbler in his left hand during the healing phase. */
    private static class BubblerLayer extends RenderLayer<LordScxrEntity, LordScxrModel> {
        private ItemStack bubbler = ItemStack.EMPTY;

        BubblerLayer(RenderLayerParent<LordScxrEntity, LordScxrModel> parent) { super(parent); }

        @Override
        public void render(@NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light, LordScxrEntity e, float limb, float amount, float partial, float age, float yaw, float pitch) {
            float t = time(e, partial);
            if (e.getAttack() != LordScxrEntity.Attack.SMOKE || t < 16 || e.deathTime > 0) return;
            if (this.bubbler.isEmpty()) this.bubbler = new ItemStack(ModItems.BLOOD_BUBBLER.get());
            pose.pushPose();
            this.getParentModel().translateToHand(HumanoidArm.LEFT, pose);
            pose.translate(0.5 / 16, 10.0 / 16, -1.5 / 16);
            pose.mulPose(Axis.YP.rotation(-this.getParentModel().leftArmYaw()));
            pose.mulPose(Axis.XP.rotation(-this.getParentModel().leftArmPitch()));      // keep it upright whatever the arm does
            pose.scale(-1, -1, 1);
            pose.mulPose(Axis.YP.rotationDegrees(180));
            float s = 0.60F * Mth.clamp((t - 16) / 8, 0, 1);
            pose.scale(s, s, s);
            LordScxrRenderer.bubblerLit = LordScxrEntity.isPulling((int) t);
            Minecraft.getInstance().getItemRenderer().renderStatic(e, this.bubbler, ItemDisplayContext.NONE, false, pose, buffers, e.level(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
            LordScxrRenderer.bubblerLit = false;
            pose.popPose();
        }
    }

    /** Read by the item's "lit" property while the boss is holding it. */
    public static boolean bubblerLit;

    /** The black hole that hangs behind his head like a halo. */
    private static class HaloLayer extends RenderLayer<LordScxrEntity, LordScxrModel> {
        HaloLayer(RenderLayerParent<LordScxrEntity, LordScxrModel> parent) { super(parent); }

        @Override
        public void render(@NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light, LordScxrEntity e, float limb, float amount, float partial, float age, float yaw, float pitch) {
            if (e.isInvisible()) return;
            int stage = e.getStage();
            float open = e.isAwake() ? Mth.clamp((age - e.attackStart) / 40.0F, e.getAttack() == LordScxrEntity.Attack.AWAKEN ? 0.35F : 1.0F, 1.0F) : 0.35F;
            pose.pushPose();
            this.getParentModel().translateToBody(pose);
            pose.translate(0, -17.0 / 16, 7.5 / 16);
            float half = 1.35F * open * (stage >= LordScxrEntity.BLACK_STORM ? 1.7F : e.isEnraged() ? 1.25F : 1.0F) * (1 + 0.03F * Mth.sin(age * 0.09F));
            blackHole(pose, buffers, half, age * (stage >= LordScxrEntity.BLACK_STORM ? 8.0F : e.isEnraged() ? 3.2F : 1.4F), stage >= LordScxrEntity.RED_SMOKE ? 1 : 0);
            pose.popPose();
        }
    }

    /** From half health: copies of the sword circle him. Two rings in the last stage. */
    private static class BladesLayer extends RenderLayer<LordScxrEntity, LordScxrModel> {
        private ItemStack blade = ItemStack.EMPTY;

        BladesLayer(RenderLayerParent<LordScxrEntity, LordScxrModel> parent) { super(parent); }

        @Override
        public void render(@NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light, LordScxrEntity e, float limb, float amount, float partial, float age, float yaw, float pitch) {
            if (!e.isEnraged() || e.deathTime > 0 || e.isInvisible() || e.getAttack() == LordScxrEntity.Attack.SMOKE || e.getAttack() == LordScxrEntity.Attack.STAGGER) return;
            if (this.blade.isEmpty()) this.blade = new ItemStack(ModItems.THIRTY_SEVEN_SINS_SWORD.get());
            boolean last = awakened(e);
            for (int i = 0; i < (last ? 12 : 6); i++) {
                boolean outer = i >= 6;
                float a = outer ? -age * 0.09F + (i - 6) * Mth.TWO_PI / 6 : age * (last ? 0.12F : 0.06F) + i * Mth.TWO_PI / 6, r = outer ? 2.9F : last ? 1.95F : 1.55F;
                pose.pushPose();
                pose.translate(Mth.cos(a) * r, (outer ? 0.75F : 0.45F) + Mth.sin(age * 0.08F + i * 1.7F) * 0.1F, Mth.sin(a) * r);
                pose.mulPose(Axis.YP.rotation(-a));
                pose.mulPose(Axis.ZP.rotationDegrees(outer ? 200 : 14));
                float size = last ? 0.33F : 0.46F;
                pose.scale(size, size, size);
                Minecraft.getInstance().getItemRenderer().renderStatic(this.blade, ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffers, e.level(), i);
                pose.popPose();
            }
        }
    }
}
