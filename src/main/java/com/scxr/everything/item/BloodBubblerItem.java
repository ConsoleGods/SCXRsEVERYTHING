package com.scxr.everything.item;

import com.scxr.everything.registry.ModEffects;
import com.scxr.everything.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Lord Scxr's own bubbler. Never needs fuel, heals fully and breathes burning red smoke, but takes a minute to refill. */
public class BloodBubblerItem extends VoidBubblerItem {
    public BloodBubblerItem(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        level.playSound(null, player.blockPosition(), ModSounds.BUBBLER_LIGHT.get(), SoundSource.PLAYERS, 0.8F, 0.8F);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!(level instanceof ServerLevel) || !(user instanceof Player player)) return stack;
        player.getPersistentData().putInt(EXHALE, EXHALE_TICKS);
        player.getPersistentData().putInt(SMOKE_KIND, KIND_BLOOD);
        player.setHealth(player.getMaxHealth());
        player.addEffect(ModEffects.highOnLife());
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 2));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600, 0));
        player.getCooldowns().addCooldown(this, 1200);
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        for (int i = 1; i <= 3; i++) tooltip.add(Component.translatable("tooltip.scxrs_everything.blood_bubbler." + i).withStyle(i == 3 ? ChatFormatting.DARK_GRAY : ChatFormatting.RED));
    }
}
