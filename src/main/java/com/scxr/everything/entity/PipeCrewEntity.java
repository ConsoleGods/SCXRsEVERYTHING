package com.scxr.everything.entity;

import com.scxr.everything.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Captain 47 and his deckhands. The captain shows up with a crew and vents steam from his pipe arm. */
public class PipeCrewEntity extends Monster {
    private static final EntityDataAccessor<Boolean> VENTING = SynchedEntityData.defineId(PipeCrewEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int WINDUP = 24;
    private static final double BURST_RADIUS = 5.0;

    private int ventCooldown = 80;
    private int ventTick;

    public PipeCrewEntity(EntityType<? extends PipeCrewEntity> type, Level level) {
        super(type, level);
        this.xpReward = this.isCaptain() ? 37 : 8;
    }

    public boolean isCaptain() { return this.getType() == ModEntities.CAPTAIN_47.get(); }
    public boolean isVenting() { return this.entityData.get(VENTING); }

    public static AttributeSupplier.Builder deckhand() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 28).add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 28).add(Attributes.ARMOR, 6);
    }

    public static AttributeSupplier.Builder captain() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 94).add(Attributes.ATTACK_DAMAGE, 10).add(Attributes.MOVEMENT_SPEED, 0.29)
                .add(Attributes.FOLLOW_RANGE, 36).add(Attributes.ARMOR, 10).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.ATTACK_KNOCKBACK, 1.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VENTING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, PipeCrewEntity.class).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, tag);
        // the crew has to be added through the accessor, never the full level: this also runs during chunk generation
        if (this.isCaptain() && reason != MobSpawnType.COMMAND) {
            int crew = 2 + this.random.nextInt(2);
            for (int i = 0; i < crew; i++) {
                PipeCrewEntity mate = ModEntities.PIPE_DECKHAND.get().create(level.getLevel());
                if (mate == null) continue;
                double a = this.random.nextDouble() * Math.PI * 2;
                mate.moveTo(this.getX() + Math.cos(a) * 1.5, this.getY(), this.getZ() + Math.sin(a) * 1.5, this.random.nextFloat() * 360, 0);
                if (!level.noCollision(mate)) mate.moveTo(this.getX(), this.getY(), this.getZ(), this.random.nextFloat() * 360, 0);
                mate.finalizeSpawn(level, difficulty, MobSpawnType.REINFORCEMENT, null, null);
                level.addFreshEntity(mate);
            }
        }
        return result;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!this.isCaptain()) return;
        ServerLevel level = (ServerLevel) this.level();
        if (this.isVenting()) {
            this.getNavigation().stop();
            this.ventTick++;
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 2.4, this.getZ(), 3, 0.25, 0.15, 0.25, 0.02);
            if (this.ventTick % 3 == 0) {
                for (int i = 0; i < 20; i++) {   // ring on the ground shows how far the steam reaches
                    double a = i * Math.PI * 2 / 20;
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX() + Math.cos(a) * BURST_RADIUS, this.getY() + 0.1, this.getZ() + Math.sin(a) * BURST_RADIUS, 1, 0, 0, 0, 0);
                }
            }
            if (this.ventTick >= WINDUP) this.burst(level);
            return;
        }
        LivingEntity target = this.getTarget();
        if (--this.ventCooldown <= 0 && target != null && this.distanceTo(target) < 4.5) {
            this.ventTick = 0;
            this.entityData.set(VENTING, true);
            this.playSound(SoundEvents.CREEPER_PRIMED, 1.6F, 0.5F);
        }
    }

    private void burst(ServerLevel level) {
        this.entityData.set(VENTING, false);
        this.ventCooldown = 140 + this.random.nextInt(60);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(BURST_RADIUS))) {
            if (e == this || e.distanceTo(this) > BURST_RADIUS + 0.5) continue;
            if (e instanceof PipeCrewEntity mate) {      // the crew loves it
                mate.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 1));
                mate.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 160, 0));
            } else if (e.hurt(this.damageSources().mobAttack(this), 13.0F)) {
                Vec3 d = e.position().subtract(this.position());
                e.knockback(1.3, -d.x, -d.z);
                e.push(0, 0.35, 0);
                e.hurtMarked = true;
            }
        }
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1, this.getZ(), 120, 0.5, 0.4, 0.5, 0.4);
        this.playSound(SoundEvents.LAVA_EXTINGUISH, 2.0F, 0.5F);
        this.playSound(SoundEvents.GENERIC_EXPLODE, 0.9F, 1.5F);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.DROWNED_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.IRON_GOLEM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.IRON_GOLEM_DEATH; }
    @Override public float getVoicePitch() { return this.isCaptain() ? 0.75F : 1.35F; }
}
