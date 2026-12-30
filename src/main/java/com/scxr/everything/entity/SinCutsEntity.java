package com.scxr.everything.entity;

import com.scxr.everything.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.Random;
import java.util.UUID;

/** Thirty-Seven Cuts: 37 lines light up across the floor, then every one of them is cut at the same instant. */
public class SinCutsEntity extends Entity {
    public static final int FUSE = 40, BURST = 14, LINES = 37;
    public static final float RADIUS = 17.0F, HALF_WIDTH = 0.5F;
    private static final EntityDataAccessor<Integer> SEED = SynchedEntityData.defineId(SinCutsEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID owner;
    private float[][] lines;

    public SinCutsEntity(EntityType<? extends SinCutsEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public SinCutsEntity(Level level, LivingEntity owner, Vec3 pos) {
        this(ModEntities.SIN_CUTS.get(), level);
        this.owner = owner.getUUID();
        this.setPos(pos);
        this.entityData.set(SEED, this.random.nextInt());
    }

    @Override protected void defineSynchedData() { this.entityData.define(SEED, 0); }

    /** Each line: direction angle, signed distance from the middle, tilt of the blade. The same on server and client. */
    public float[][] lines() {
        if (this.lines == null) {
            Random r = new Random(this.entityData.get(SEED));
            this.lines = new float[LINES][];
            for (int i = 0; i < LINES; i++) this.lines[i] = new float[]{r.nextFloat() * (float) Math.PI, (r.nextFloat() * 2 - 1) * (RADIUS - 2), (r.nextFloat() - 0.5F) * 1.5F};
        }
        return this.lines;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SEED.equals(key)) this.lines = null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tickCount == FUSE) this.cut(level);
        if (this.tickCount > FUSE + BURST) this.discard();
    }

    private void cut(ServerLevel level) {
        LordScxrEntity boss = this.owner != null && level.getEntity(this.owner) instanceof LordScxrEntity b ? b : null;
        AABB box = this.getBoundingBox().inflate(RADIUS, 7, RADIUS);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && !(e instanceof LordScxrEntity) && !(e instanceof ShadowWolfEntity))) {
            double dx = e.getX() - this.getX(), dz = e.getZ() - this.getZ();
            if (dx * dx + dz * dz > RADIUS * RADIUS) continue;
            for (float[] l : this.lines()) {
                if (Math.abs(-Math.sin(l[0]) * dx + Math.cos(l[0]) * dz - l[1]) > HALF_WIDTH) continue;
                e.hurt(boss == null ? this.damageSources().magic() : this.damageSources().mobAttack(boss), e instanceof Player ? 38.0F : 20.0F);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, e.getX(), e.getY() + 1, e.getZ(), 4, 0.4, 0.5, 0.4, 0);
                break;
            }
        }
    }

    @Override public AABB getBoundingBoxForCulling() { return this.getBoundingBox().inflate(RADIUS, 8, RADIUS); }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
