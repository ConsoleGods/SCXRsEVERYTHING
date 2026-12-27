package com.scxr.everything.entity;

import com.scxr.everything.registry.ModDamageTypes;
import com.scxr.everything.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lord Scxr, the 37th sin. Sleeps on the altar of the Sin Cathedral until a player comes close.
 * Every one-hit-kill attack has a clear warning and can be dodged.
 */
public class LordScxrEntity extends Monster {
    public enum Attack {
        NONE(0), AWAKEN(60), SLASH(26), GRASP(64), EXECUTE(58), BATS(44), BLACKOUT(38), HORIZON(104);

        public final int duration;
        Attack(int duration) { this.duration = duration; }
    }

    private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(LordScxrEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> AWAKE = SynchedEntityData.defineId(LordScxrEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ENRAGED = SynchedEntityData.defineId(LordScxrEntity.class, EntityDataSerializers.BOOLEAN);

    /** Item from the user's KubeJS pack; used for drops when that pack is installed. */
    private static final ResourceLocation KUBEJS_ESSENCE = new ResourceLocation("kubejs", "uselessness_essence");
    private static final float MAX_HIT = 80.0F;
    private static final double WAKE_RANGE = 16.0;
    private static final double LEASH = 64.0;
    /** He only gives up (heals and sleeps) after nobody has been near him for this long: 5 minutes. */
    private static final int GIVE_UP_TICKS = 20 * 60 * 5;
    private static final int DEATH_TICKS = 70;
    private static final ParticleOptions RED = new DustParticleOptions(new Vector3f(0.95F, 0.05F, 0.12F), 1.6F);
    private static final ParticleOptions VIOLET = new DustParticleOptions(new Vector3f(0.55F, 0.12F, 0.95F), 1.5F);

    private final ServerBossEvent bossBar = (ServerBossEvent) new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_12)
            .setDarkenScreen(true);

    /** Client: tick at which the current animation started. */
    public int attackStart;
    private int attackTick;
    private int cooldown = 40;
    /** World time when somebody was last around to fight him. Saved, so it also counts while the arena is unloaded. */
    private long lastFight = -1;
    private Attack last = Attack.NONE;
    @Nullable
    private BlockPos home;
    private Vec3 dashDir = Vec3.ZERO;
    private final Set<Integer> dashHit = new HashSet<>();

    public LordScxrEntity(EntityType<? extends LordScxrEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1500;
        this.setPersistenceRequired();
        this.setMaxUpStep(1.5F);
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.THIRTY_SEVEN_SINS_SWORD.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F); // the sword is dropped with the rest of the loot instead
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0)
                .add(Attributes.ARMOR, 16.0)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.ATTACK_DAMAGE, 22.0)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ATTACK, 0);
        this.entityData.define(AWAKE, false);
        this.entityData.define(ENRAGED, false);
    }

    public Attack getAttack() { return Attack.values()[Mth.clamp(this.entityData.get(ATTACK), 0, Attack.values().length - 1)]; }
    public boolean isAwake() { return this.entityData.get(AWAKE); }
    public boolean isEnraged() { return this.entityData.get(ENRAGED); }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ATTACK.equals(key)) this.attackStart = this.tickCount;
    }

    private void startAttack(Attack attack) {
        // force a change even when the same attack repeats, so clients restart the animation
        this.entityData.set(ATTACK, attack.ordinal(), true);
        this.attackTick = 0;
        this.dashHit.clear();
        if (attack != Attack.NONE) this.last = attack;
        this.getNavigation().stop();
    }

    // ------------------------------------------------------------------ AI

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) this.level();
        if (this.home == null) this.home = this.blockPosition();

        if (!this.isAwake()) {
            this.getNavigation().stop();
            if (this.tickCount % 10 == 0 && level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), WAKE_RANGE, LordScxrEntity::isPrey) != null) this.awaken();
            return;
        }

        this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        this.pickTarget(level);
        LivingEntity target = this.getTarget();
        if (target == null) {
            if (this.getAttack() != Attack.NONE && this.getAttack() != Attack.AWAKEN) this.startAttack(Attack.NONE);
            if (this.lastFight < 0) this.lastFight = level.getGameTime();
            if (level.getGameTime() - this.lastFight > GIVE_UP_TICKS) this.fallAsleep(level);
            if (this.getAttack() == Attack.NONE) return;
        } else {
            this.lastFight = level.getGameTime();
        }

        Attack attack = this.getAttack();
        if (attack != Attack.NONE) {
            this.attackTick++;
            this.tickAttack(level, attack, this.attackTick, target);
            if (this.attackTick >= attack.duration) {
                this.startAttack(Attack.NONE);
                this.cooldown = (this.isEnraged() ? 10 : 24) + this.random.nextInt(this.isEnraged() ? 10 : 20);
            }
            return;
        }

        if (!this.isEnraged() && this.getHealth() < this.getMaxHealth() * 0.5F) {
            this.enrage(level);
            return;
        }

        this.getLookControl().setLookAt(target, 60, 60);
        double dist = this.distanceTo(target);
        if (dist > 3.0) this.getNavigation().moveTo(target, this.isEnraged() ? 1.3 : 1.05);
        else this.getNavigation().stop();
        if (--this.cooldown <= 0) this.startAttack(this.chooseAttack(target, dist));
    }

    private static boolean isPrey(Entity e) {
        return e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator();
    }

    private void pickTarget(ServerLevel level) {
        LivingEntity t = this.getTarget();
        boolean bad = t == null || !t.isAlive() || t.distanceToSqr(this) > LEASH * LEASH || (t instanceof Player && !isPrey(t)) || t.level() != level;
        if (!bad) return;
        Player next = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), LEASH, LordScxrEntity::isPrey);
        // Creative players can't be hurt, but once the fight has started he still fights them.
        if (next == null) next = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), LEASH, e -> e instanceof Player p && p.isAlive() && !p.isSpectator());
        this.setTarget(next);
    }

    private Attack chooseAttack(LivingEntity target, double dist) {
        List<Attack> pool = new ArrayList<>();
        boolean near = dist < 6.0 && Math.abs(target.getY() - this.getY()) < 3.5;
        if (near) { add(pool, Attack.SLASH, 5); add(pool, Attack.GRASP, 2); add(pool, Attack.EXECUTE, 1); }
        else { add(pool, Attack.BLACKOUT, 4); add(pool, Attack.EXECUTE, 3); add(pool, Attack.GRASP, 3); }
        add(pool, Attack.BATS, near ? 1 : 3);
        if (this.isEnraged()) add(pool, Attack.HORIZON, 2);
        if (this.last != Attack.SLASH) pool.removeIf(a -> a == this.last);
        return pool.get(this.random.nextInt(pool.size()));
    }

    private static void add(List<Attack> pool, Attack a, int weight) {
        for (int i = 0; i < weight; i++) pool.add(a);
    }

    private void awaken() {
        this.entityData.set(AWAKE, true);
        this.lastFight = this.level().getGameTime();
        this.startAttack(Attack.AWAKEN);
        ServerLevel level = (ServerLevel) this.level();
        for (ServerPlayer p : level.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
            this.bossBar.addPlayer(p);
            p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
            p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("title.scxrs_everything.lord_scxr.subtitle").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC)));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("title.scxrs_everything.lord_scxr").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)));
        }
        this.sound(SoundEvents.WITHER_SPAWN, 2.0F, 0.6F);
    }

    /** Nobody left to fight: go home, heal and sleep, so a lost fight can be retried from the start. */
    private void fallAsleep(ServerLevel level) {
        this.setHealth(this.getMaxHealth());
        this.entityData.set(ENRAGED, false);
        this.entityData.set(AWAKE, false);
        this.startAttack(Attack.NONE);
        this.bossBar.removeAllPlayers();
        this.bossBar.setColor(BossEvent.BossBarColor.PURPLE);
        if (this.home != null) {
            this.smoke(level);
            this.teleportTo(this.home.getX() + 0.5, this.home.getY(), this.home.getZ() + 0.5);
        }
    }

    private void enrage(ServerLevel level) {
        this.entityData.set(ENRAGED, true);
        this.bossBar.setColor(BossEvent.BossBarColor.RED);
        this.sound(SoundEvents.ENDER_DRAGON_GROWL, 3.0F, 0.6F);
        level.players().stream().filter(p -> p.distanceToSqr(this) < LEASH * LEASH)
                .forEach(p -> p.displayClientMessage(Component.translatable("message.scxrs_everything.lord_scxr.enrage").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true));
        this.startAttack(Attack.HORIZON);
    }

    // ------------------------------------------------------------------ attacks

    private void tickAttack(ServerLevel level, Attack attack, int t, @Nullable LivingEntity target) {
        switch (attack) {
            case AWAKEN -> {
                if (target != null && t > 14) this.face(target, 12);
                if (t % 3 == 0) level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.5, this.getZ(), 12, 1.2, 1.6, 1.2, 0.04);
                if (t == 40) {
                    this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.5F, 0.5F);
                    this.shove(level, 9, 1.4);
                }
            }
            case SLASH -> {
                if (target != null && t < 7) this.face(target, 40);
                if (t == 5 || t == 14) this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.55F);
                if (t == 8) this.slash(level, 5.0, 22.0F);
                if (t == 12 && target != null) this.lunge(target, 0.9);
                if (t == 17) this.slash(level, 5.5, 28.0F);
            }
            case GRASP -> {
                if (target != null && t < 20) this.face(target, 30);
                if (t == 4 && target != null) {
                    this.sound(SoundEvents.EVOKER_PREPARE_ATTACK, 2.0F, 0.6F);
                    this.sigil(level, target.position(), 3.6F, 42).following(target, 14);
                    if (this.isEnraged()) {
                        for (int i = 0; i < 4; i++) {
                            double a = this.random.nextDouble() * Math.PI * 2, r = 5 + this.random.nextDouble() * 4;
                            this.sigil(level, target.position().add(Math.cos(a) * r, 0, Math.sin(a) * r), 3.0F, 46 + i * 3);
                        }
                    }
                }
                if (t % 4 == 0) level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getEyeY(), this.getZ(), 8, 0.6, 0.4, 0.6, 0.05);
            }
            case EXECUTE -> this.tickExecute(level, t, target);
            case BATS -> {
                if (target != null) this.face(target, 25);
                int every = this.isEnraged() ? 2 : 4;
                if (t >= 10 && t <= 34 && t % every == 0) {
                    double a = this.random.nextDouble() * Math.PI * 2;
                    Vec3 dir = new Vec3(Math.cos(a), 0.55 + this.random.nextDouble() * 0.5, Math.sin(a));
                    level.addFreshEntity(new VoidBatEntity(level, this, target, this.position().add(0, 2.6, 0).add(dir.scale(1.2)), dir));
                    this.sound(SoundEvents.BAT_TAKEOFF, 1.4F, 0.6F);
                }
            }
            case BLACKOUT -> {
                if (t == 1) {
                    for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(28), LordScxrEntity::isPrey)) {
                        p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 70, 0));
                    }
                    this.sound(SoundEvents.WARDEN_HEARTBEAT, 3.0F, 0.6F);
                }
                if (t == 12 && target != null) {
                    this.smoke(level);
                    this.teleportBehind(level, target);
                    this.smoke(level);
                    this.sound(SoundEvents.ENDERMAN_TELEPORT, 1.6F, 0.4F);
                }
                if (t > 12 && t < 22 && target != null) this.face(target, 30);
                if (t == 22) this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.5F);
                if (t == 25) this.slash(level, 5.0, 30.0F);
            }
            case HORIZON -> this.tickHorizon(level, t);
            default -> {}
        }
    }

    /** Execution Dash: a red line shows the path, then he crosses it in an instant. Touching him is death. */
    private void tickExecute(ServerLevel level, int t, @Nullable LivingEntity target) {
        if (t == 1) this.sound(SoundEvents.WITHER_AMBIENT, 2.0F, 0.5F);
        if (t <= 20 && target != null) {
            this.face(target, 60);
            Vec3 d = target.position().subtract(this.position());
            d = new Vec3(d.x, 0, d.z);
            this.dashDir = d.lengthSqr() < 1.0E-4 ? this.getForward().multiply(1, 0, 1).normalize() : d.normalize();
        }
        if (t <= 32 && t % 2 == 0) {
            Vec3 side = new Vec3(-this.dashDir.z, 0, this.dashDir.x);
            for (double s = 1; s <= 18; s += 0.75) {
                Vec3 p = SinSigilEntity.groundBelow(this, this.position().add(this.dashDir.scale(s)).add(0, 1, 0));
                for (int k = -1; k <= 1; k += 2) {
                    level.sendParticles(t > 20 ? RED : VIOLET, p.x + side.x * 1.7 * k, p.y + 0.15, p.z + side.z * 1.7 * k, 1, 0, 0, 0, 0);
                }
            }
        }
        if (t == 21) this.sound(SoundEvents.TRIDENT_THUNDER, 1.5F, 1.6F);
        if (t >= 33 && t <= 38) {
            Vec3 from = this.position();
            this.move(MoverType.SELF, this.dashDir.scale(3.0).add(0, -0.4, 0));
            this.hurtMarked = true;
            AABB swept = this.getBoundingBox().minmax(this.getDimensions(this.getPose()).makeBoundingBox(from)).inflate(0.9, 0.3, 0.9);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, swept, this::isFoe)) {
                if (this.dashHit.add(e.getId())) this.execute(level, e);
            }
            level.sendParticles(RED, this.getX(), this.getY() + 1.6, this.getZ(), 26, 0.7, 1.2, 0.7, 0);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() + 1.6, this.getZ(), 3, 0.8, 0.8, 0.8, 0);
        }
        if (t == 33) this.sound(SoundEvents.TRIDENT_RIPTIDE_3, 2.0F, 0.6F);
    }

    /** Event Horizon: drags everyone in, then collapses. Being within 7 blocks at the end is death. */
    private void tickHorizon(ServerLevel level, int t) {
        if (t == 1) this.sound(SoundEvents.END_PORTAL_SPAWN, 2.0F, 0.5F);
        Vec3 c = this.position().add(0, 1.8, 0);
        if (t > 10 && t < 80) {
            if (t % 2 == 0) {
                for (int i = 0; i < 26; i++) {
                    double a = i / 26.0 * Math.PI * 2 + t * 0.05;
                    level.sendParticles(t > 55 ? RED : VIOLET, this.getX() + Math.cos(a) * 7, this.getY() + 0.2, this.getZ() + Math.sin(a) * 7, 1, 0, 0, 0, 0);
                }
            }
            if (t % 12 == 0) this.sound(SoundEvents.WARDEN_HEARTBEAT, 3.0F, 0.5F + t / 100.0F);
        }
        if (t == 82) {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(13), this::isFoe)) {
                double d = e.distanceTo(this);
                if (d <= 7.0) this.execute(level, e);
                else if (d <= 13.0) e.hurt(this.damageSources().indirectMagic(this, this), 14.0F);
            }
            this.shove(level, 14, 2.0);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 3, 2, 1, 2, 0);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, c.x, c.y, c.z, 300, 3, 2, 3, 0.6);
            this.sound(SoundEvents.GENERIC_EXPLODE, 4.0F, 0.5F);
            this.sound(SoundEvents.WARDEN_SONIC_BOOM, 3.0F, 0.5F);
        }
    }

    private boolean isFoe(LivingEntity e) {
        return e != this && e.isAlive() && !(e instanceof LordScxrEntity) && !(e instanceof Player p && (p.isCreative() || p.isSpectator()));
    }

    private void execute(ServerLevel level, LivingEntity e) {
        e.hurt(ModDamageTypes.source(level, ModDamageTypes.EXECUTION, this, this), ModDamageTypes.EXECUTION_DAMAGE);
        level.sendParticles(RED, e.getX(), e.getY() + 1, e.getZ(), 40, 0.4, 0.7, 0.4, 0);
        level.playSound(null, e.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, this.getSoundSource(), 2.0F, 0.5F);
    }

    private void slash(ServerLevel level, double reach, float damage) {
        Vec3 fwd = Vec3.directionFromRotation(0, this.getYRot());
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach, 1.5, reach), this::isFoe)) {
            Vec3 d = e.position().subtract(this.position());
            Vec3 flat = new Vec3(d.x, 0, d.z);
            if (flat.length() > reach + e.getBbWidth() / 2 || (flat.lengthSqr() > 1.5 && flat.normalize().dot(fwd) < 0.1)) continue;
            if (e.hurt(this.damageSources().mobAttack(this), this.isEnraged() ? damage * 1.3F : damage)) {
                e.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                e.knockback(0.9, -d.x, -d.z);
            }
        }
        for (int i = -3; i <= 3; i++) {
            Vec3 p = this.position().add(Vec3.directionFromRotation(0, this.getYRot() + i * 22).scale(3.0));
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, this.getY() + 1.8, p.z, 1, 0, 0, 0, 0);
            level.sendParticles(RED, p.x, this.getY() + 1.7, p.z, 4, 0.3, 0.3, 0.3, 0);
        }
    }

    private SinSigilEntity sigil(ServerLevel level, Vec3 pos, float radius, int fuse) {
        SinSigilEntity s = new SinSigilEntity(level, this, SinSigilEntity.groundBelow(this, pos), radius, fuse);
        level.addFreshEntity(s);
        return s;
    }

    private void shove(ServerLevel level, double radius, double power) {
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(radius), LordScxrEntity::isPrey)) {
            Vec3 d = p.position().subtract(this.position()).normalize();
            p.push(d.x * power, 0.45, d.z * power);
            p.hurtMarked = true;
        }
    }

    private void lunge(LivingEntity target, double power) {
        Vec3 d = target.position().subtract(this.position()).multiply(1, 0, 1);
        if (d.lengthSqr() > 4) this.setDeltaMovement(this.getDeltaMovement().add(d.normalize().scale(power)));
    }

    private void face(LivingEntity target, float maxTurn) {
        double dx = target.getX() - this.getX(), dz = target.getZ() - this.getZ();
        float want = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float yaw = Mth.approachDegrees(this.getYRot(), want, maxTurn);
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.getLookControl().setLookAt(target, 60, 60);
    }

    private void teleportBehind(ServerLevel level, LivingEntity target) {
        Vec3 back = Vec3.directionFromRotation(0, target.getYRot()).scale(-3.0);
        for (int turn = 0; turn < 8; turn++) {
            Vec3 at = target.position().add(back.yRot((float) (turn * Math.PI / 4)));
            for (double dy = 0; dy <= 2; dy++) {
                Vec3 p = SinSigilEntity.groundBelow(this, at.add(0, dy, 0));
                if (level.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(p.add(0, 0.02, 0)))) {
                    this.teleportTo(p.x, p.y, p.z);
                    this.face(target, 360);
                    return;
                }
            }
        }
    }

    private void smoke(ServerLevel level) {
        level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.8, this.getZ(), 40, 0.6, 1.2, 0.6, 0.03);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.8, this.getZ(), 40, 0.6, 1.2, 0.6, 0.1);
    }

    private void sound(SoundEvent s, float volume, float pitch) {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), s, this.getSoundSource(), volume, pitch);
    }

    /** The Event Horizon pull runs on each player's own client, so movement stays smooth and you can run out of it. */
    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide || this.getAttack() != Attack.HORIZON) return;
        int t = this.tickCount - this.attackStart;
        if (t <= 10 || t >= 80) return;
        for (Player p : this.level().players()) {
            if (!p.isLocalPlayer() || !isPrey(p) || p.distanceToSqr(this) > 22 * 22) continue;
            Vec3 pull = this.position().subtract(p.position()).multiply(1, 0, 1);
            if (pull.lengthSqr() > 2.0) p.setDeltaMovement(p.getDeltaMovement().add(pull.normalize().scale(p.onGround() ? 0.055 : 0.022)));
        }
    }

    // ------------------------------------------------------------------ damage, death, drops

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide) return false;
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (source.getEntity() == this || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING)
                    || source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL) || source.is(DamageTypeTags.IS_FREEZING)) return false;
            if (!this.isAwake()) {
                if (source.getEntity() instanceof LivingEntity) this.awaken();
                return false;
            }
            if (this.getAttack() == Attack.AWAKEN) return false;
            amount = Math.min(amount, MAX_HIT);
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.level() instanceof ServerLevel level) {
            this.bossBar.setProgress(0);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.8, this.getZ(), 20, 0.8, 1.3, 0.8, 0.15);
            if (this.deathTime % 10 == 0) {
                level.sendParticles(ParticleTypes.SCULK_SOUL, this.getX(), this.getY() + 1.8, this.getZ(), 12, 0.6, 1.2, 0.6, 0.06);
                this.sound(SoundEvents.WARDEN_HEARTBEAT, 3.0F, 1.4F - this.deathTime * 0.012F);
            }
            if (this.deathTime >= DEATH_TICKS && !this.isRemoved()) {
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.5, this.getZ(), 2, 0.5, 0.5, 0.5, 0);
                this.sound(SoundEvents.END_PORTAL_SPAWN, 3.0F, 0.7F);
                this.remove(RemovalReason.KILLED);
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.sound(SoundEvents.WITHER_DEATH, 3.0F, 0.6F);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        Item essence = ForgeRegistries.ITEMS.containsKey(KUBEJS_ESSENCE) ? ForgeRegistries.ITEMS.getValue(KUBEJS_ESSENCE) : ModItems.USELESSNESS_ESSENCE.get();
        this.drop(new ItemStack(essence, 5 + this.random.nextInt(5) + looting));
        for (ItemLike item : List.of(ModItems.THIRTY_SEVEN_SINS_SWORD.get(), ModItems.BUNNY_EARS.get(), ModItems.BUNNY_TOP.get(), ModItems.BUNNY_TIGHTS.get(),
                ModItems.BUNNY_HEELS.get(), ModItems.STAR_FIGHTER_PILLOW.get(), ModItems.MAID_DRESS.get())) {
            this.drop(new ItemStack(item));
        }
    }

    private void drop(ItemStack stack) {
        ItemEntity e = this.spawnAtLocation(stack, 1.5F);
        if (e != null) {
            e.setExtendedLifetime();
            e.setGlowingTag(true);
            e.setInvulnerable(true);
        }
    }

    // ------------------------------------------------------------------ boss bar, saving, misc

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (this.isAwake()) this.bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossBar.setName(this.getDisplayName());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Awake", this.isAwake());
        tag.putBoolean("Enraged", this.isEnraged());
        tag.putLong("LastFight", this.lastFight);
        if (this.home != null) tag.put("Home", NbtUtils.writeBlockPos(this.home));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(AWAKE, tag.getBoolean("Awake"));
        this.entityData.set(ENRAGED, tag.getBoolean("Enraged"));
        this.lastFight = tag.contains("LastFight") ? tag.getLong("LastFight") : -1;
        if (this.isEnraged()) this.bossBar.setColor(BossEvent.BossBarColor.RED);
        if (tag.contains("Home")) this.home = NbtUtils.readBlockPos(tag.getCompound("Home"));
        if (this.hasCustomName()) this.bossBar.setName(this.getDisplayName());
    }

    @Override public void checkDespawn() {}
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean canChangeDimensions() { return false; }
    @Override public boolean canBeLeashed(Player p) { return false; }
    @Override protected boolean canRide(Entity e) { return false; }
    @Override public boolean canBeAffected(MobEffectInstance effect) { return effect.getEffect().isBeneficial(); }
    @Override protected float getStandingEyeHeight(Pose pose, EntityDimensions size) { return 3.2F; }
    @Override public AABB getBoundingBoxForCulling() { return this.getBoundingBox().inflate(5); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.WITHER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WARDEN_DEATH; }
    @Nullable @Override protected SoundEvent getAmbientSound() { return this.isAwake() ? SoundEvents.WARDEN_AMBIENT : SoundEvents.BAT_AMBIENT; }
    @Override public float getVoicePitch() { return 0.55F; }
    @Override protected float getSoundVolume() { return 1.6F; }
}
