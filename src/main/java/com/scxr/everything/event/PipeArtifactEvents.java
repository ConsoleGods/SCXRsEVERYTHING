package com.scxr.everything.event;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.pipeslop.PipeSlopNetwork;
import com.scxr.everything.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Artifact of the 37th Pipe: cancels one death, then nothing can hurt you for 3.7 seconds. */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID)
public class PipeArtifactEvents {
    private static final String SAFE_UNTIL = "scxr_pipe_safe_until";
    private static final int SAFE_TICKS = 74;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDeath(LivingDeathEvent event) {
        // same rule as the vanilla totem: it does not stop the void or /kill
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        ItemStack used = takeArtifact(player.getInventory());
        if (used.isEmpty()) return;
        event.setCanceled(true);

        player.setHealth(player.getMaxHealth());
        player.removeAllEffects();
        player.clearFire();
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 740, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 740, 4));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 740, 0));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 370, 1));
        ServerLevel level = player.serverLevel();
        player.getPersistentData().putLong(SAFE_UNTIL, level.getGameTime() + SAFE_TICKS);

        // the pipe bursts: steam throws everything back
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(7), e -> e != player && e.isAlive() && !(e instanceof Player))) {
            Vec3 d = e.position().subtract(player.position());
            e.hurt(level.damageSources().indirectMagic(player, player), 37.0F);
            e.knockback(2.2, -d.x, -d.z);
        }
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1, player.getZ(), 80, 0.6, 0.9, 0.6, 0.5);
        level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.6, player.getZ(), 90, 0.4, 0.4, 0.4, 0.45);
        level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 0.8F);
        level.playSound(null, player.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS, 1.2F, 0.5F);
        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.5F, 0.6F);
        PipeSlopNetwork.showActivation(player, used);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttack(LivingAttackEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && player.level().getGameTime() < player.getPersistentData().getLong(SAFE_UNTIL)) {
            event.setCanceled(true);
        }
    }

    private static ItemStack takeArtifact(Inventory inv) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(ModItems.PIPE_ARTIFACT.get())) return stack.split(1);
        }
        return ItemStack.EMPTY;
    }
}
