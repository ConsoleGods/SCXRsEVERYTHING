package com.scxr.everything.item;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.client.CostumeClient;
import com.scxr.everything.registry.ModArmorMaterials;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/** Armor with its own 3D model: the Reverse Bunny Outfit (4 pieces) and the Maid Dress. */
public class CostumeItem extends ArmorItem {
    private final ModArmorMaterials costume;

    public CostumeItem(ModArmorMaterials costume, Type type, Properties props) {
        super(costume, type, props);
        this.costume = costume;
    }

    public ModArmorMaterials getCostume() { return this.costume; }

    public static boolean hasFullBunny(Player player) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(player.getItemBySlot(slot).getItem() instanceof CostumeItem c) || c.costume != ModArmorMaterials.BUNNY) return false;
        }
        return true;
    }

    @Override
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        if (level.isClientSide) return;
        if (this.costume == ModArmorMaterials.BUNNY) {
            if (this.getType() == Type.HELMET && player.tickCount % 20 == 0 && hasFullBunny(player)) {
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 2, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 2, true, false, true));
            }
            return;
        }
        if (player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 60, 1, true, false, true));
            if (!player.hasEffect(MobEffects.REGENERATION)) player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false, true));
        }
        // tidies up: dropped items fly to you (sneak to leave them alone)
        if (!player.isShiftKeyDown() && !player.isSpectator()) {
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(8), i -> i.isAlive() && !i.hasPickUpDelay())) {
                Vec3 d = player.position().add(0, 0.6, 0).subtract(item.position());
                if (d.lengthSqr() > 0.6) {
                    item.setDeltaMovement(d.normalize().scale(0.45));
                    item.hasImpulse = true;
                }
            }
        }
    }

    @Nullable
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return ScxrsEverything.MODID + ":textures/models/armor/" + (this.costume == ModArmorMaterials.BUNNY ? "bunny_outfit" : "maid_dress") + ".png";
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(CostumeClient.EXTENSIONS);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String key = this.costume == ModArmorMaterials.BUNNY ? "bunny" : "maid_dress";
        tooltip.add(Component.translatable("tooltip.scxrs_everything." + key + ".1").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.scxrs_everything." + key + ".2").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
