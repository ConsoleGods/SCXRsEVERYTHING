package com.scxr.everything.item;

import com.scxr.everything.entity.CobbleShotEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.ForgeTier;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A cobblestone generator with a handle. Makes cobblestone while held, burns and slows on hit,
 * and right-click fires a spread of cobblestone.
 */
public class CobbleGenSwordItem extends SwordItem {
    public static final Tier TIER = new ForgeTier(3, 1800, 8.0F, 3.0F, 14, BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(Items.OBSIDIAN));
    private static final String PAUSED = "GenPaused";
    /** Stops filling the inventory at four stacks. */
    private static final int COBBLE_CAP = 256;

    public CobbleGenSwordItem(Properties props) { super(TIER, 6, -2.2F, props); }

    private static boolean isPaused(ItemStack stack) { return stack.hasTag() && stack.getTag().getBoolean(PAUSED); }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!selected || !(level instanceof ServerLevel sl) || !(entity instanceof Player player) || player.tickCount % 20 != 0 || isPaused(stack)) return;
        if (player.getInventory().countItem(Items.COBBLESTONE) >= COBBLE_CAP) return;
        if (player.getInventory().add(new ItemStack(Items.COBBLESTONE))) {
            sl.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.1, player.getZ(), 3, 0.3, 0.2, 0.3, 0.01);
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        // lava side burns, water side slows; water also really hurts whatever hates it
        target.setSecondsOnFire(6);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), attacker);
        if (target.isSensitiveToWater()) {
            target.invulnerableTime = 0;
            target.hurt(target.damageSources().indirectMagic(attacker, attacker), 10.0F);
        }
        if (target.level() instanceof ServerLevel sl) {
            double y = target.getY() + target.getBbHeight() * 0.5;
            sl.sendParticles(ParticleTypes.LAVA, target.getX(), y, target.getZ(), 6, 0.2, 0.3, 0.2, 0);
            sl.sendParticles(ParticleTypes.SPLASH, target.getX(), y, target.getZ(), 20, 0.3, 0.4, 0.3, 0.1);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBBLESTONE.defaultBlockState()), target.getX(), y, target.getZ(), 14, 0.3, 0.4, 0.3, 0.1);
            sl.playSound(null, target.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS, 0.5F, 1.2F);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                boolean paused = !isPaused(stack);
                stack.getOrCreateTag().putBoolean(PAUSED, paused);
                player.displayClientMessage(Component.translatable("message.scxrs_everything.cobble_gen." + (paused ? "off" : "on")).withStyle(paused ? ChatFormatting.RED : ChatFormatting.GREEN), true);
                level.playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.6F, paused ? 0.5F : 0.8F);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!level.isClientSide) {
            for (int i = -2; i <= 2; i++) {
                CobbleShotEntity shot = new CobbleShotEntity(level, player);
                shot.shootFromRotation(player, player.getXRot() - (2 - Math.abs(i)), player.getYRot() + i * 7, 0, 2.0F, 0.5F);
                level.addFreshEntity(shot);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS, 0.6F, 0.7F);
            level.playSound(null, player.blockPosition(), SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 1.2F, 0.7F);
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        player.getCooldowns().addCooldown(this, 14);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Making cobblestone or toggling must not replay the equip animation. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        for (int i = 1; i <= 4; i++) tooltip.add(Component.translatable("tooltip.scxrs_everything.cobble_gen_sword." + i).withStyle(i == 2 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
    }
}
