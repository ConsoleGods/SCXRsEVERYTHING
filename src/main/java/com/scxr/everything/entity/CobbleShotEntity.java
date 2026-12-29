package com.scxr.everything.entity;

import com.scxr.everything.registry.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkHooks;

/** Flying cobblestone from the Cobble Gen Sword. */
public class CobbleShotEntity extends ThrowableItemProjectile {
    public CobbleShotEntity(EntityType<? extends CobbleShotEntity> type, Level level) { super(type, level); }

    public CobbleShotEntity(Level level, LivingEntity owner) { super(ModEntities.COBBLE_SHOT.get(), owner, level); }

    @Override protected Item getDefaultItem() { return Items.COBBLESTONE; }

    /** All five stones of one shot may hit the same target. */
    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity e = result.getEntity();
        e.invulnerableTime = 0;
        e.hurt(this.damageSources().thrown(this, this.getOwner()), 5.0F);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBBLESTONE.defaultBlockState()), this.getX(), this.getY(), this.getZ(), 10, 0.15, 0.15, 0.15, 0.05);
            this.playSound(SoundEvents.STONE_BREAK, 0.7F, 0.9F);
            this.discard();
        }
    }

    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
