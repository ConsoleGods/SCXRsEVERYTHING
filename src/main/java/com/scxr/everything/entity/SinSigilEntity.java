package com.scxr.everything.entity;

import com.scxr.everything.registry.ModDamageTypes;
import com.scxr.everything.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * A rune circle on the ground. It fills up as a warning and then erupts: anything still standing in it is executed.
 */
public class SinSigilEntity extends Entity {
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(SinSigilEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> FUSE = SynchedEntityData.defineId(SinSigilEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LIGHTNING = SynchedEntityData.defineId(SinSigilEntity.class, EntityDataSerializers.BOOLEAN);
    /** How long the pillar stays visible after the eruption. */
    public static final int BURST_TICKS = 12;

    @Nullable
    private UUID owner;
    @Nullable
    private Entity follow;
    private int followTicks;
    private float damage;

    public SinSigilEntity(EntityType<? extends SinSigilEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public SinSigilEntity(Level level, LivingEntity owner, Vec3 pos, float radius, int fuse) {
        this(ModEntities.SIN_SIGIL.get(), level);
        this.owner = owner.getUUID();
        this.setPos(pos);
        this.entityData.set(RADIUS, radius);
        this.entityData.set(FUSE, fuse);
    }

    /** Calls down red lightning instead of executing: it hurts a lot, but it is survivable. 0 damage = just for show. */
    public SinSigilEntity lightning(float damage) {
        this.entityData.set(LIGHTNING, true);
        this.damage = damage;
        return this;
    }

    public boolean isLightning() { return this.entityData.get(LIGHTNING); }

    /** Track the target for the first few ticks, then lock in place. */
    public SinSigilEntity following(Entity target, int ticks) {
        this.follow = target;
        this.followTicks = ticks;
        return this;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(RADIUS, 3.5F);
        this.entityData.define(FUSE, 40);
        this.entityData.define(LIGHTNING, false);
    }

    public float getRadius() { return this.entityData.get(RADIUS); }
    public int getFuse() { return this.entityData.get(FUSE); }

    @Override
    public void tick() {
        super.tick();
        int fuse = this.getFuse();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tickCount >= fuse + BURST_TICKS) {
            this.discard();
            return;
        }
        if (this.follow != null && this.tickCount <= this.followTicks && this.follow.isAlive()) {
            Vec3 ground = groundBelow(this, this.follow.position());
            this.teleportTo(ground.x, ground.y, ground.z);
        }
        if (!this.isLightning() && this.tickCount < fuse && this.tickCount % 8 == 0) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.HOSTILE, 1.6F, 0.6F + 1.2F * this.tickCount / fuse);
        }
        if (this.tickCount == fuse) this.erupt(level);
    }

    private void erupt(ServerLevel level) {
        float r = this.getRadius();
        Entity boss = this.owner == null ? null : level.getEntity(this.owner);
        if (this.isLightning()) {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(this.getX() - r, this.getY() - 1.5, this.getZ() - r, this.getX() + r, this.getY() + 6, this.getZ() + r),
                    e -> this.damage > 0 && e.isAlive() && !(e instanceof LordScxrEntity) && !(e instanceof ShadowWolfEntity))) {
                double dx = e.getX() - this.getX(), dz = e.getZ() - this.getZ();
                if (dx * dx + dz * dz <= r * r) e.hurt(this.damageSources().indirectMagic(this, boss), this.damage);
            }
            level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.3, this.getZ(), 14, r * 0.4, 0.2, r * 0.4, 0.06);
            level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.3, this.getZ(), 5, r * 0.3, 0.1, r * 0.3, 0);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 5.0F, 0.75F + this.random.nextFloat() * 0.3F);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 2.0F, 0.6F + this.random.nextFloat() * 0.3F);
            return;
        }
        AABB box = new AABB(this.getX() - r, this.getY() - 1.5, this.getZ() - r, this.getX() + r, this.getY() + 9, this.getZ() + r);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && !(e instanceof LordScxrEntity) && !(e instanceof ShadowWolfEntity))) {
            double dx = e.getX() - this.getX(), dz = e.getZ() - this.getZ();
            if (dx * dx + dz * dz <= r * r) {
                e.hurt(ModDamageTypes.source(level, ModDamageTypes.EXECUTION, this, boss), ModDamageTypes.EXECUTION_DAMAGE);
            }
        }
        for (int i = 0; i < 12; i++) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + i * 0.7, this.getZ(), 14, r * 0.4, 0.3, r * 0.4, 0.08);
        }
        level.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY() + 1, this.getZ(), 1, 0, 0, 0, 0);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.6F, 0.7F);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.4F, 0.6F);
    }

    /** The top of the first solid block below (at most 12 blocks down), so circles lie on the floor. */
    public static Vec3 groundBelow(Entity viewer, Vec3 pos) {
        var hit = viewer.level().clip(new net.minecraft.world.level.ClipContext(pos.add(0, 0.6, 0), pos.add(0, -12, 0),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, viewer));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? pos : hit.getLocation();
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        float r = this.getRadius();
        return this.getBoundingBox().inflate(r + (this.isLightning() ? 6 : 0), this.isLightning() ? 48 : 12, r + (this.isLightning() ? 6 : 0));
    }

    @Override
    public boolean shouldBeSaved() { return false; }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
