package com.scxr.everything.client;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.entity.LordScxrEntity;
import com.scxr.everything.entity.SinCutsEntity;
import com.scxr.everything.entity.SinSigilEntity;
import com.scxr.everything.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Everything the boss fight does to the player's screen: camera shake, flashes, red storm light and the battle theme. */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID, value = Dist.CLIENT)
public final class BossFx {
    private static float shake, flash, flashO, dark, darkO, storm, stormO;
    private static Theme theme;

    private BossFx() {}

    /** 0 = normal, 0.55 = Red Smoke, 1 = Black Storm. */
    public static float storm(float partial) { return Mth.lerp(partial, stormO, storm); }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            shake = flash = flashO = dark = darkO = storm = stormO = 0;
            theme = null;
            return;
        }
        if (mc.isPaused()) return;
        flashO = flash; darkO = dark; stormO = storm;
        shake *= 0.86F;
        flash = Math.max(0, flash - 0.07F);
        float wantDark = 0, wantStorm = 0;

        AABB area = mc.player.getBoundingBox().inflate(64);
        LordScxrEntity boss = null;
        for (Entity e : mc.level.getEntities((Entity) null, area, e -> e instanceof LordScxrEntity || e instanceof SinSigilEntity || e instanceof SinCutsEntity)) {
            if (e instanceof LordScxrEntity b && b.isAwake()) boss = b;
            else if (e instanceof SinSigilEntity s && s.isLightning() && s.tickCount == s.getFuse()) {
                float near = Mth.clamp(1.3F - s.distanceTo(mc.player) / 26, 0, 1);
                shake = Math.min(3.2F, shake + 1.1F * near);
                flash = Math.max(flash, 0.22F * near);
                mc.level.setSkyFlashTime(2);
            } else if (e instanceof SinCutsEntity c) {
                if (c.tickCount < SinCutsEntity.FUSE) wantDark = 0.55F;
                else if (c.tickCount == SinCutsEntity.FUSE) { flash = 0.85F; shake = 3.5F; dark = 0; }
            }
        }
        if (boss != null) {
            int t = boss.tickCount - boss.attackStart, stage = boss.getStage();
            wantStorm = stage >= LordScxrEntity.BLACK_STORM ? 1 : stage == LordScxrEntity.RED_SMOKE ? 0.55F : 0;
            float near = Mth.clamp(1.6F - boss.distanceTo(mc.player) / 34, 0.25F, 1);
            switch (boss.getAttack()) {
                case ASCEND -> { shake = Math.max(shake, t < 44 ? t * 0.02F * near : 0); if (t == 44) { shake = 4.5F * near; flash = 0.8F; } }
                case UNLEASH -> {
                    if (t < 104) { shake = Math.max(shake, t * 0.018F * near); wantDark = Math.min(0.28F, t * 0.008F); }
                    if (t == 104) { shake = 7.5F * near; flash = 1.0F; dark = 0; }
                    if (t > 104 && t < 140) shake = Math.max(shake, 1.6F * near);
                }
                case HORIZON -> { if (t == 82) { shake = 4 * near; flash = 0.35F; } }
                case SMOKE -> wantStorm = Math.max(wantStorm, 0.35F);
                default -> {}
            }
            if (stage >= LordScxrEntity.RED_SMOKE && boss.isAlive() && (theme == null || theme.isStopped() || !mc.getSoundManager().isActive(theme)) && mc.level.getGameTime() % 10 == 0) {
                mc.getMusicManager().stopPlaying();
                theme = new Theme();
                mc.getSoundManager().play(theme);
            }
        }
        if (theme != null) theme.wanted = boss != null && boss.isAlive() && boss.getStage() >= LordScxrEntity.RED_SMOKE ? (boss.getAttack() == LordScxrEntity.Attack.UNLEASH && boss.tickCount - boss.attackStart < 104 ? 0.12F : 1.0F) : 0;
        dark += (wantDark - dark) * 0.18F;
        storm += (wantStorm - storm) * 0.05F;
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        if (shake < 0.02F) return;
        double t = (event.getCamera().getEntity().tickCount + event.getPartialTick()) * 2.6;
        float s = shake * Minecraft.getInstance().options.screenEffectScale().get().floatValue();   // respects the "Distortion Effects" slider
        event.setYaw(event.getYaw() + (float) (Math.sin(t * 1.7) + Math.sin(t * 2.9 + 1)) * 0.45F * s);
        event.setPitch(event.getPitch() + (float) (Math.sin(t * 2.1 + 2) + Math.sin(t * 3.3)) * 0.45F * s);
        event.setRoll(event.getRoll() + (float) Math.sin(t * 1.3 + 4) * 0.5F * s);
    }

    @SubscribeEvent
    public static void onFog(ViewportEvent.ComputeFogColor event) {
        float s = storm((float) event.getPartialTick());
        if (s < 0.01F) return;
        float k = s * 0.8F;
        event.setRed(Mth.lerp(k, event.getRed(), 0.26F));
        event.setGreen(Mth.lerp(k, event.getGreen(), 0.01F));
        event.setBlue(Mth.lerp(k, event.getBlue(), 0.04F));
    }

    @SubscribeEvent
    public static void onGui(RenderGuiEvent.Pre event) {
        GuiGraphics g = event.getGuiGraphics();
        int w = event.getWindow().getGuiScaledWidth(), h = event.getWindow().getGuiScaledHeight();
        float p = event.getPartialTick(), d = Mth.lerp(p, darkO, dark), s = storm(p), f = Mth.lerp(p, flashO, flash);
        if (d > 0.01F) g.fill(0, 0, w, h, (int) (d * 255) << 24);
        if (s > 0.02F) {        // red light creeping in from the edges
            float pulse = 0.75F + 0.25F * Mth.sin((Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime() + p) * 0.12F);
            int c = (int) (s * pulse * 105) << 24 | 0x8A0010, none = 0x8A0010;
            g.fillGradient(0, 0, w, h / 4, c, none);
            g.fillGradient(0, h - h / 4, w, h, none, c);
        }
        if (f > 0.01F) {
            float scale = Minecraft.getInstance().options.hideLightningFlash().get() ? 0.25F : 1.0F;    // respects "Hide Lightning Flashes"
            g.fill(0, 0, w, h, (int) (Math.min(1, f) * scale * 235) << 24 | 0xFFE8EA);
        }
    }

    /** Fades in and out with the fight and loops without a gap. Volume follows the Music slider. */
    private static final class Theme extends AbstractTickableSoundInstance {
        float wanted = 1;

        Theme() {
            super(ModSounds.SCXR_THEME.get(), SoundSource.MUSIC, RandomSource.create());
            this.looping = true;
            this.delay = 0;
            this.volume = 0.02F;
            this.relative = true;
            this.attenuation = SoundInstance.Attenuation.NONE;
        }

        @Override
        public void tick() {
            this.volume = Mth.clamp(this.volume + Mth.clamp(this.wanted - this.volume, -0.03F, 0.06F), 0, 1);
            if (this.wanted <= 0 && this.volume <= 0.01F) this.stop();
        }

        @Override public boolean canStartSilent() { return true; }
    }
}
