package com.scxr.everything.item;

import com.scxr.everything.registry.ModDamageTypes;
import com.scxr.everything.entity.LordScxrEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.Comparator;
import java.util.List;

/**
 * 37 Sins Sword: infinite damage on hit, flight while carried (see SinsSwordEvents),
 * and right-click cuts down up to 37 hostile mobs at once.
 */
public class SinsSwordItem extends SwordItem {
    private static final int MAX_CUTS = 37;
    private static final double CUT_RANGE = 24.0;
    private static final DustParticleOptions CRIMSON = new DustParticleOptions(new Vector3f(1.0F, 0.08F, 0.2F), 1.4F);

    public SinsSwordItem(Tier tier, int damage, float speed, Properties props) {
        super(tier, damage, speed, props);
    }

    /** Runs before the normal attack, so invulnerable mobs (a charging Wither, a closed shulker...) die too. */
    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        Entity real = entity instanceof PartEntity<?> part ? part.getParent() : entity;
        if (!(real instanceof LivingEntity target) || target instanceof ArmorStand) return false;
        if (target instanceof Player other && (other.isCreative() || other.isSpectator() || !player.canHarmPlayer(other))) return true;
        if (player.level() instanceof ServerLevel level) {
            erase(level, player, target);
            level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2F, 0.6F);
            level.playSound(null, target.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 0.4F, 1.8F);
        }
        return true;
    }

    /** Infinite damage. */
    public static void erase(ServerLevel level, Player player, LivingEntity target) {
        DamageSource source = ModDamageTypes.source(level, ModDamageTypes.SIN, player, player);
        target.invulnerableTime = 0;
        target.setLastHurtByPlayer(player);
        target.hurt(source, Float.MAX_VALUE);
        // Anything that capped or cancelled the hit still dies. The dragon has its own death sequence, players keep theirs.
        if (target.isAlive() && !(target instanceof EnderDragon) && !(target instanceof Player) && !(target instanceof LordScxrEntity)) {
            target.setHealth(0.0F);
            target.die(source);
        }
        double w = target.getBbWidth() * 0.5, h = target.getBbHeight() * 0.5;
        level.sendParticles(CRIMSON, target.getX(), target.getY() + h, target.getZ(), 30, w, h * 0.7, w, 0);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + h, target.getZ(), 2, w, h * 0.4, w, 0);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel sl) {
            List<LivingEntity> foes = sl.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(CUT_RANGE),
                    e -> e instanceof Enemy && e.isAlive() && e.distanceToSqr(player) < CUT_RANGE * CUT_RANGE);
            foes.sort(Comparator.comparingDouble(e -> e.distanceToSqr(player)));
            for (LivingEntity e : foes.subList(0, Math.min(MAX_CUTS, foes.size()))) erase(sl, player, e);
            for (int i = 0; i < MAX_CUTS; i++) {
                double a = i * Math.PI * 2 / MAX_CUTS;
                Vec3 p = player.position().add(Math.cos(a) * 3.2, 1.0 + Math.sin(a * 3) * 0.5, Math.sin(a) * 3.2);
                sl.sendParticles(CRIMSON, p.x, p.y, p.z, 2, 0.1, 0.1, 0.1, 0);
                if (i % 4 == 0) sl.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
            sl.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_2, SoundSource.PLAYERS, 1.0F, 0.6F);
        }
        player.swing(hand);
        player.getCooldowns().addCooldown(this, 40);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override public boolean isDamageable(ItemStack stack) { return false; }
    @Override public boolean canBeDepleted() { return false; }

    @Override
    public Component getName(ItemStack stack) {
        return SinTextUtil.shimmer(Component.translatable(this.getDescriptionId(stack)).getString());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.scxrs_everything.sins_sword.1").withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.scxrs_everything.sins_sword.2").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.scxrs_everything.sins_sword.3").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
