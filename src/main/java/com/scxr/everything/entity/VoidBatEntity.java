package com.scxr.everything.entity;

import com.scxr.everything.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

/** A homing shadow bat. It turns slowly, so it can be side-stepped, and any hit swats it out of the air. */
public class VoidBatEntity extends Projectile {
    private static final double SPEED = 0.62;
    private static final double TURN = 0.11;
    private static final int LIFETIME = 140;

    @Nullable
    private Entity target;

    public VoidBatEntity(EntityType<? extends VoidBatEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public VoidBatEntity(Level level, LivingEntity owner, @Nullable Entity target, Vec3 pos, Vec3 direction) {
        this(ModEntities.VOID_BAT.get(), level);
        this.setOwner(owner);
        this.target = target;
        this.setPos(pos);
        this.setDeltaMovement(direction.normalize().scale(SPEED));
        ProjectileUtil.rotateTowardsMovement(this, 1.0F);
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (this.tickCount > LIFETIME) {
                this.poof();
                return;
            }
            if (this.target != null && this.target.isAlive() && this.tickCount > 6) {
                Vec3 want = this.target.getEyePosition().subtract(this.position()).normalize().scale(SPEED);
                this.setDeltaMovement(this.getDeltaMovement().lerp(want, TURN).normalize().scale(SPEED));
                this.hasImpulse = true;
            }
            HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hit.getType() != HitResult.Type.MISS) {
                this.onHit(hit);
                if (this.isRemoved()) return;
            }
        } else if (this.random.nextInt(2) == 0) {
            this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.25, this.getZ(), 0, 0, 0);
        }
        Vec3 v = this.getDeltaMovement();
        this.setPos(this.getX() + v.x, this.getY() + v.y, this.getZ() + v.z);
        ProjectileUtil.rotateTowardsMovement(this, 0.4F);
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && !(e instanceof LordScxrEntity) && !(e instanceof VoidBatEntity) && e != this.getOwner();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (result.getEntity() instanceof LivingEntity living) {
            LivingEntity owner = this.getOwner() instanceof LivingEntity l ? l : null;
            if (living.hurt(this.damageSources().mobProjectile(this, owner), 11.0F)) {
                living.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1));
                living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
            }
        }
        this.poof();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        this.poof();
    }

    private void poof() {
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.2, this.getZ(), 8, 0.2, 0.2, 0.2, 0.02);
            sl.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 0.2, this.getZ(), 10, 0.2, 0.2, 0.2, 0.05);
        }
        this.playSound(SoundEvents.BAT_DEATH, 0.7F, 0.6F);
        this.discard();
    }

    @Override
    public boolean isPickable() { return true; }

    @Override
    public float getPickRadius() { return 0.3F; }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) return false;
        if (!this.level().isClientSide && !this.isRemoved() && !(source.getEntity() instanceof LordScxrEntity)) this.poof();
        return true;
    }

    @Override
    public boolean shouldBeSaved() { return false; }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
