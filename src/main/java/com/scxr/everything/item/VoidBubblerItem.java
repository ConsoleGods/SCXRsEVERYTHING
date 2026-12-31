package com.scxr.everything.item;

import com.scxr.everything.client.BubblerClient;
import com.scxr.everything.registry.ModEffects;
import com.scxr.everything.registry.ModItems;
import com.scxr.everything.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * Void Bubbler: a glass water pipe that burns Shockite Crystals or Uselessness Essence. Hold right-click to draw,
 * then you blow out a cloud of void smoke (see BubblerEvents). Too many puffs in a row make you cough.
 */
public class VoidBubblerItem extends Item {
    public static final String EXHALE = "scxr_bubbler_exhale";
    /** Which smoke comes out: void, useless or blood. */
    public static final String SMOKE_KIND = "scxr_bubbler_kind";
    public static final int KIND_VOID = 0, KIND_USELESS = 1, KIND_BLOOD = 2;
    /** World time until which mobs ignore the player. */
    public static final String IGNORED_UNTIL = "scxr_bubbler_ignored_until";
    public static final int EXHALE_TICKS = 34;
    private static final ResourceLocation KUBEJS_ESSENCE = new ResourceLocation("kubejs", "uselessness_essence");
    private static final String PUFFS = "scxr_bubbler_puffs", LAST = "scxr_bubbler_last";
    private static final int DRAW_TICKS = 44;

    public VoidBubblerItem(Properties props) { super(props); }

    @Override public int getUseDuration(ItemStack stack) { return DRAW_TICKS; }
    /** Not DRINK: that one adds the gulping sound and the potion wobble. The smoking pose is in BubblerClient. */
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.NONE; }

    /** Uselessness Essence: the mod's own, or the one from the user's KubeJS pack. */
    private static boolean isEssence(ItemStack stack) {
        return stack.is(ModItems.USELESSNESS_ESSENCE.get()) || KUBEJS_ESSENCE.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()));
    }

    private static boolean isFuel(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(ModItems.SHOCKITE_CRYSTAL.get()) || isEssence(stack));
    }

    /** Whatever is in the other hand goes first, then the first fuel in the inventory. */
    private static ItemStack findFuel(Player player) {
        if (isFuel(player.getOffhandItem())) return player.getOffhandItem();
        if (isFuel(player.getMainHandItem())) return player.getMainHandItem();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (isFuel(s)) return s;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.getAbilities().instabuild && findFuel(player).isEmpty()) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.scxrs_everything.void_bubbler.empty").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (player.isUnderWater()) return InteractionResultHolder.fail(stack);
        player.startUsingItem(hand);
        level.playSound(null, player.blockPosition(), ModSounds.BUBBLER_LIGHT.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        // the body turns with the head, so the pipe stays at the mouth in third person
        user.yBodyRot = Mth.rotLerp(0.5F, user.yBodyRot, user.getYHeadRot());
        if (!(level instanceof ServerLevel sl)) return;
        // short overlapping pieces instead of one long sound, so it stops when you let go. Gets louder and higher as the chamber fills
        int drawn = DRAW_TICKS - remaining;
        if (drawn >= 5 && (drawn - 5) % 10 == 0) sl.playSound(null, user.blockPosition(), ModSounds.BUBBLER_DRAW.get(), SoundSource.PLAYERS, 0.7F + drawn * 0.008F, 0.92F + drawn * 0.005F);
        if (remaining % 3 == 0) {
            Vec3 p = user.getEyePosition().add(user.getLookAngle().scale(0.75)).add(0, -0.35, 0);
            sl.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 1, 0.04, 0.02, 0.04, 0.004);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!(level instanceof ServerLevel sl) || !(user instanceof Player player)) return stack;
        ItemStack fuel = findFuel(player);
        boolean useless = isEssence(fuel);
        if (!player.getAbilities().instabuild) {
            if (fuel.isEmpty()) return stack;
            fuel.shrink(1);
        }
        CompoundTag data = player.getPersistentData();
        long now = level.getGameTime();
        int puffs = now - data.getLong(LAST) < 1200 ? data.getInt(PUFFS) + 1 : 1;
        data.putLong(LAST, now);
        data.putInt(PUFFS, puffs);
        data.putInt(EXHALE, EXHALE_TICKS);
        data.putInt(SMOKE_KIND, useless ? KIND_USELESS : KIND_VOID);
        player.addEffect(ModEffects.highOnLife());
        if (puffs > 3) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 1));
            player.displayClientMessage(Component.translatable("message.scxrs_everything.void_bubbler.cough").withStyle(ChatFormatting.LIGHT_PURPLE), true);
            sl.playSound(null, player.blockPosition(), SoundEvents.PANDA_SNEEZE, SoundSource.PLAYERS, 1.0F, 0.6F);
        } else if (useless) {
            // completely useless: nothing hurts you, and you hurt nothing
            data.putLong(IGNORED_UNTIL, now + 400);
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 400, 4));
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 400, 9));
            player.displayClientMessage(Component.translatable("message.scxrs_everything.void_bubbler.useless").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), true);
        } else {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 900, 0));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 900, 2));
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 900, 0));
        }
        player.getCooldowns().addCooldown(this, EXHALE_TICKS + 6);
        return stack;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) { consumer.accept(BubblerClient.EXTENSIONS); }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        for (int i = 1; i <= 5; i++) tooltip.add(Component.translatable("tooltip.scxrs_everything.void_bubbler." + i).withStyle(i == 5 ? ChatFormatting.DARK_GRAY : i == 4 ? ChatFormatting.GRAY : ChatFormatting.LIGHT_PURPLE));
    }
}
