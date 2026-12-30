package com.scxr.everything.client;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.registry.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

public final class BubblerClient {
    private BubblerClient() {}

    /** Other players see it held up to the mouth while you draw. */
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        @Nullable
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            return entity.isUsingItem() && entity.getUsedItemHand() == hand ? HumanoidModel.ArmPose.TOOT_HORN : null;
        }
    };

    /** Switches to the lit model (glowing bowl, bubbling water) while in use. */
    static void registerProperty() {
        for (net.minecraft.world.item.Item item : new net.minecraft.world.item.Item[]{ModItems.VOID_BUBBLER.get(), ModItems.BLOOD_BUBBLER.get()}) ItemProperties.register(item, new ResourceLocation(ScxrsEverything.MODID, "lit"),
                (stack, level, entity, seed) -> (entity instanceof com.scxr.everything.entity.LordScxrEntity ? com.scxr.everything.client.render.LordScxrRenderer.bubblerLit : entity != null && entity.isUsingItem() && entity.getUseItem() == stack) ? 1.0F : 0.0F);
    }
}
