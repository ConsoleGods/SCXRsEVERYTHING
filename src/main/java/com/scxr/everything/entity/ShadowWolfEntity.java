package com.scxr.everything.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** A black wolf made of smoke. Lord Scxr calls them to hunt the player; they fade when he falls or after a while. */
public class ShadowWolfEntity extends Monster {
    private static final int LIFETIME = 20 * 40;

    @Nullable
    private UUID master;
    private int age;

    public ShadowWolfEntity(EntityType<? extends ShadowWolfEntity> type, Level level) {
        super(type, level);
        this.xpReward = 3;
        this.setMaxUpStep(1.2F);
    }

    public ShadowWolfEntity master(LordScxrEntity boss) {
        this.master = boss.getUUID();
        return this;
    }

    public boolean serves(Entity boss) { return boss.getUUID().equals(this.master); }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.MOVEMENT_SPEED, 0.38)
                .add(Attributes.FOLLOW_RANGE, 48).add(Attributes.ARMOR, 4);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.48F));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, true));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            // it is smoke: it leaves some behind wherever it runs
            for (int i = 0; i < 2; i++) {
                this.level().addParticle(this.random.nextInt(3) == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE,
                        this.getRandomX(0.7), this.getY() + this.random.nextDouble() * 1.1, this.getRandomZ(0.7), 0, 0.02, 0);
            }
        } else if (++this.age > LIFETIME || (this.age % 10 == 0 && this.masterGone())) {
            this.fade();
        }
    }

    private boolean masterGone() {
        if (this.master == null) return false;      // spawned with an egg
        return !(((ServerLevel) this.level()).getEntity(this.master) instanceof LordScxrEntity boss) || !boss.isAlive() || !boss.isAwake();
    }

    public void fade() {
        if (this.level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.6, this.getZ(), 24, 0.5, 0.4, 0.5, 0.03);
        this.discard();
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!super.doHurtTarget(target)) return false;
        if (target instanceof LivingEntity living) living.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), this);
        this.playSound(SoundEvents.WOLF_GROWL, 1.4F, 0.6F);
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof LordScxrEntity || source.getEntity() instanceof ShadowWolfEntity) return false;
        return super.hurt(source, amount);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("WolfAge", this.age);
        if (this.master != null) tag.putUUID("Master", this.master);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.age = tag.getInt("WolfAge");
        if (tag.hasUUID("Master")) this.master = tag.getUUID("Master");
    }

    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.WOLF_GROWL; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.WOLF_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WOLF_DEATH; }
    @Override public float getVoicePitch() { return 0.55F; }
    @Override public int getAmbientSoundInterval() { return 60; }
}
