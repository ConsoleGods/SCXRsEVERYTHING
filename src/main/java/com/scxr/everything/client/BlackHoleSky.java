package com.scxr.everything.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.registry.ModDimensions;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * Draws a black hole where the sun used to be. The vanilla sun texture is replaced by a transparent one
 * (see assets/minecraft/textures/environment/sun.png), so this is the only thing that shows.
 *
 * Layers: a soft additive halo, a slowly rotating additive accretion disk, and an opaque event horizon
 * with a bright photon ring. In the Scxr Realm the time is frozen at dusk, so the black hole hangs at a
 * fixed spot high in the sky.
 */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID, value = Dist.CLIENT)
public class BlackHoleSky {
    private static final ResourceLocation HALO = new ResourceLocation(ScxrsEverything.MODID, "textures/environment/black_hole_halo.png");
    private static final ResourceLocation DISK = new ResourceLocation(ScxrsEverything.MODID, "textures/environment/black_hole_disk.png");
    private static final ResourceLocation CORE = new ResourceLocation(ScxrsEverything.MODID, "textures/environment/black_hole_core.png");

    private static final float BASE_HALF_SIZE = 50.0F;
    private static final float REALM_ELEVATION_DEG = 38.0F;

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || level.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL) return;

        Camera camera = event.getCamera();
        if (camera.getFluidInCamera() != FogType.NONE) return;
        if (camera.getEntity() instanceof LivingEntity living && living.hasEffect(MobEffects.BLINDNESS)) return;

        float partial = event.getPartialTick();
        float clear = 1.0F - level.getRainLevel(partial);
        if (clear <= 0.01F) return;

        boolean realm = level.dimension() == ModDimensions.SCXR_REALM;
        float storm = BossFx.storm(partial);      // it swells and turns red during the boss's last stages
        float half = BASE_HALF_SIZE * (realm ? 1.35F : 1.0F) * (1.0F + 1.1F * storm);
        float time = level.getGameTime() + partial;
        float pulse = 0.88F + 0.12F * (float) Math.sin(time * 0.045F);

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
        pose.mulPose(Axis.XP.rotationDegrees(realm ? REALM_ELEVATION_DEG : level.getTimeOfDay(partial) * 360.0F));
        Matrix4f base = pose.last().pose();
        Matrix4f spinning = new Matrix4f(base).rotateY((float) Math.toRadians(time * 0.18F));

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);

        // additive layers: halo + accretion disk
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        quad(base, HALO, half, clear * pulse, storm);
        quad(spinning, DISK, half, clear, storm);

        // opaque event horizon with its photon ring
        RenderSystem.defaultBlendFunc();
        quad(base, CORE, half, clear, 0);

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        pose.popPose();
    }

    private static void quad(Matrix4f matrix, ResourceLocation texture, float half, float alpha, float red) {
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShaderColor(1.0F, 1.0F - 0.75F * red, 1.0F - 0.65F * red, alpha);
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.vertex(matrix, -half, 100.0F, -half).uv(0.0F, 0.0F).endVertex();
        buffer.vertex(matrix, half, 100.0F, -half).uv(1.0F, 0.0F).endVertex();
        buffer.vertex(matrix, half, 100.0F, half).uv(1.0F, 1.0F).endVertex();
        buffer.vertex(matrix, -half, 100.0F, half).uv(0.0F, 1.0F).endVertex();
        BufferUploader.drawWithShader(buffer.end());
    }
}
