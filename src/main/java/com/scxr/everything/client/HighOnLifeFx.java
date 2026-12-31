package com.scxr.everything.client;

import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL11;

import java.io.IOException;

/**
 * High On Life: drifting rainbow colours, breathing walls, colour fringes and light trails over the world and your hand.
 * Runs right before the HUD is drawn, so hearts, hotbar and menus stay normal. Shader: shaders/program/high_on_life.fsh
 */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID, value = Dist.CLIENT)
public final class HighOnLifeFx {
    private static final int LINEAR = 9729, NEAREST = 9728;
    private static float strength, strengthO;
    private static int ticks;
    private static PostChain chain;
    private static EffectInstance shader;
    private static int width, height;
    private static long lastFrame;
    private static boolean failed, drawn, freshTrail;

    private HighOnLifeFx() {}

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            strength = strengthO = 0;
            close();
            return;
        }
        if (mc.isPaused()) return;
        ticks++;
        strengthO = strength;
        MobEffectInstance effect = mc.player.getEffect(ModEffects.HIGH_ON_LIFE.get());
        // comes on over 2 seconds, wears off over the last 4
        float wanted = effect == null ? 0 : effect.isInfiniteDuration() ? 1 : Mth.clamp(effect.getDuration() / 80.0F, 0, 1);
        strength += Mth.clamp(wanted - strength, -0.05F, 0.025F);
        if (strength <= 0 && strengthO <= 0) close();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onGui(RenderGuiEvent.Pre event) { draw(event.getPartialTick()); }

    /** With the HUD hidden (F1) there is no gui event, so it's drawn at the end of the frame instead. */
    @SubscribeEvent
    public static void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) { drawn = false; return; }
        Minecraft mc = Minecraft.getInstance();
        if (!drawn && mc.options.hideGui && mc.screen == null && mc.level != null) draw(event.renderTickTime);
    }

    private static void draw(float partial) {
        float s = Mth.lerp(partial, strengthO, strength);
        if (drawn || s <= 0.001F || failed) return;
        drawn = true;
        Minecraft mc = Minecraft.getInstance();
        RenderTarget main = mc.getMainRenderTarget();
        if (chain == null && !load(mc, main)) return;
        if (main.width != width || main.height != height) resize(main);

        long now = System.nanoTime();
        float frames = Mth.clamp((now - lastFrame) / 1.0e9F * 60.0F, 0.1F, 6.0F);      // in 60ths of a second, so trails look the same at any FPS
        lastFrame = now;
        float distort = mc.options.screenEffectScale().get().floatValue();              // respects the "Distortion Effects" slider
        shader.safeGetUniform("Trip").set((ticks + partial) / 20.0F);
        shader.safeGetUniform("Strength").set(s * s * (3 - 2 * s));
        shader.safeGetUniform("Distort").set(distort);
        shader.safeGetUniform("Trail").set(freshTrail ? 0 : s * distort * (float) Math.pow(0.72, frames));
        freshTrail = false;

        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND), depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        main.setFilterMode(LINEAR);
        chain.process(partial);
        main.setFilterMode(NEAREST);
        main.bindWrite(true);
        RenderSystem.clear(256, Minecraft.ON_OSX);
        RenderSystem.defaultBlendFunc();
        if (blend) RenderSystem.enableBlend(); else RenderSystem.disableBlend();
        if (depth) RenderSystem.enableDepthTest(); else RenderSystem.disableDepthTest();
    }

    private static boolean load(Minecraft mc, RenderTarget main) {
        String effect = ScxrsEverything.MODID + ":high_on_life", copy = effect + "_copy";
        try {
            chain = new PostChain(mc.getTextureManager(), mc.getResourceManager(), main, new ResourceLocation(ScxrsEverything.MODID, "shaders/post/high_on_life.json"));
            RenderTarget swap = chain.getTempTarget("swap"), trail = chain.getTempTarget("trail");
            // screen + last frame -> swap, then swap is kept as the next "last frame" and put back on the screen
            // the copy program has the same "blend" as the HUD shaders on purpose: Minecraft remembers the last one used, and without it the
            // vignette (drawn right after this) covers the whole screen in black
            PostPass trip = chain.addPass(effect, main, swap);
            trip.addAuxAsset("TrailSampler", trail::getColorTextureId, main.width, main.height);
            shader = trip.getEffect();
            chain.addPass(copy, swap, trail);
            chain.addPass(copy, swap, main);
            resize(main);
            return true;
        } catch (IOException | JsonSyntaxException e) {
            LogUtils.getLogger().error("Couldn't load the High On Life shader", e);
            close();
            failed = true;
            return false;
        }
    }

    private static void resize(RenderTarget main) {
        width = main.width;
        height = main.height;
        chain.resize(width, height);
        freshTrail = true;
    }

    private static void close() {
        if (chain != null) chain.close();
        chain = null;
        shader = null;
    }

    /** After F3+T or a resource pack change the shader is loaded again. */
    static void reload() {
        close();
        failed = false;
    }
}
