package com.scxr.everything.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class LordScxrRenderer extends MobRenderer<LordScxrEntity, LordScxrModel> {
    private static final ResourceLocation TEXTURE = tex("lord_scxr");
    private static final RenderType GLOW = RenderType.eyes(tex("lord_scxr_glow"));
    private static final RenderType HALO = RenderType.eyes(tex("void_halo"));
    private static final RenderType DISK = RenderType.eyes(tex("void_disk"));
    private static final RenderType CORE = RenderType.entityCutoutNoCull(tex("void_core"));
    private static final float SCALE = 2.0F;

    private static ResourceLocation tex(String name) {
        return new ResourceLocation(ScxrsEverything.MODID, "textures/entity/" + name + ".png");
    }

    public LordScxrRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new LordScxrModel(ctx.bakeLayer(LordScxrModel.LAYER)), 1.1F);
        this.addLayer(new HaloLayer(this));
        this.addLayer(new EyesLayer<>(this) {
            @Override public @NotNull RenderType renderType() { return GLOW; }
        });
        this.addLayer(new ItemInHandLayer<>(this, ctx.getItemInHandRenderer()));
        this.addLayer(new BladesLayer(this));
    }

    @Override public @NotNull ResourceLocation getTextureLocation(@NotNull LordScxrEntity e) { return TEXTURE; }

    @Override
    protected void scale(@NotNull LordScxrEntity e, PoseStack pose, float partial) {
        float s = SCALE;
        if (e.deathTime > 45) s *= Mth.clamp(1 - (e.deathTime + partial - 45) / 28.0F, 0.02F, 1);
        pose.scale(s, s, s);
    }

    /** Keeps his face readable in the dark arena. */
    @Override protected int getBlockLightLevel(@NotNull LordScxrEntity e, @NotNull BlockPos pos) { return Math.max(11, super.getBlockLightLevel(e, pos)); }

    /** He kneels and collapses into the void instead of tipping over. */
    @Override protected float getFlipDegrees(@NotNull LordScxrEntity e) { return 0; }

    @Override
    public void render(@NotNull LordScxrEntity e, float yaw, float partial, @NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light) {
        super.render(e, yaw, partial, pose, buffers, light);
        float grow = 0;
        if (e.isAlive() && e.getAttack() == LordScxrEntity.Attack.HORIZON) {
            float t = e.tickCount + partial - e.attackStart;
            grow = t < 82 ? Mth.clamp((t - 6) / 76.0F, 0, 1) : Mth.clamp(1.6F - (t - 82) / 5.0F, 0, 1.6F);
        } else if (e.deathTime > 20) {
            float t = e.deathTime + partial - 20;
            grow = Mth.clamp(t / 25.0F, 0, 1) * Mth.clamp((52 - t) / 10.0F, 0, 1);
        }
        if (grow <= 0) return;
        // Event Horizon: a black hole opens above him
        float age = e.tickCount + partial;
        pose.pushPose();
        pose.translate(0, e.deathTime > 0 ? 2.0 : 6.4, 0);
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        float size = 6.5F * grow;
        blackHole(pose, buffers, size, age * 4.0F, 1);
        pose.popPose();
    }

    private static void blackHole(PoseStack pose, MultiBufferSource buffers, float half, float spin, float bright) {
        Quads.xy(pose, buffers.getBuffer(HALO), half, bright, bright, bright, 1);
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(spin));
        Quads.xy(pose, buffers.getBuffer(DISK), half, bright, bright, bright, 1);
        pose.popPose();
        // solid black centre, slightly in front of the glow from either side
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(0, 0, side * 0.015F * half);
            Quads.xy(pose, buffers.getBuffer(CORE), half, 1, 1, 1, 1);
            pose.popPose();
        }
    }

    /** The black hole that hangs behind his head like a halo. */
    private static class HaloLayer extends RenderLayer<LordScxrEntity, LordScxrModel> {
        HaloLayer(RenderLayerParent<LordScxrEntity, LordScxrModel> parent) { super(parent); }

        @Override
        public void render(@NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light, LordScxrEntity e, float limb, float amount, float partial, float age, float yaw, float pitch) {
            if (e.isInvisible()) return;
            float open = e.isAwake() ? Mth.clamp((age - e.attackStart) / 40.0F, e.getAttack() == LordScxrEntity.Attack.AWAKEN ? 0.35F : 1.0F, 1.0F) : 0.35F;
            pose.pushPose();
            this.getParentModel().translateToBody(pose);
            pose.translate(0, -17.0 / 16, 7.5 / 16);
            float half = 1.35F * open * (e.isEnraged() ? 1.25F : 1.0F) * (1 + 0.03F * Mth.sin(age * 0.09F));
            blackHole(pose, buffers, half, age * (e.isEnraged() ? 3.2F : 1.4F), 1);
            pose.popPose();
        }
    }

    /** Second phase: six copies of the sword circle him. */
    private static class BladesLayer extends RenderLayer<LordScxrEntity, LordScxrModel> {
        private ItemStack blade = ItemStack.EMPTY;

        BladesLayer(RenderLayerParent<LordScxrEntity, LordScxrModel> parent) { super(parent); }

        @Override
        public void render(@NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light, LordScxrEntity e, float limb, float amount, float partial, float age, float yaw, float pitch) {
            if (!e.isEnraged() || e.deathTime > 0 || e.isInvisible()) return;
            if (this.blade.isEmpty()) this.blade = new ItemStack(ModItems.THIRTY_SEVEN_SINS_SWORD.get());
            for (int i = 0; i < 6; i++) {
                float a = age * 0.06F + i * Mth.TWO_PI / 6;
                pose.pushPose();
                pose.translate(Mth.cos(a) * 1.55F, 0.45F + Mth.sin(age * 0.08F + i * 1.7F) * 0.1F, Mth.sin(a) * 1.55F);
                pose.mulPose(Axis.YP.rotation(-a));
                pose.mulPose(Axis.ZP.rotationDegrees(14));
                pose.scale(0.46F, 0.46F, 0.46F);
                Minecraft.getInstance().getItemRenderer().renderStatic(this.blade, ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffers, e.level(), i);
                pose.popPose();
            }
        }
    }
}
