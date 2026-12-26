package com.scxr.everything.client;

import com.scxr.everything.client.model.CostumeModel;
import com.scxr.everything.item.CostumeItem;
import com.scxr.everything.registry.ModArmorMaterials;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

public final class CostumeClient {
    private static CostumeModel bunny;
    private static CostumeModel maid;

    private CostumeClient() {}

    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        @Override
        public @NotNull HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            CostumeModel model;
            if (((CostumeItem) stack.getItem()).getCostume() == ModArmorMaterials.BUNNY) {
                if (bunny == null) bunny = new CostumeModel(Minecraft.getInstance().getEntityModels().bakeLayer(CostumeModel.BUNNY));
                model = bunny;
            } else {
                if (maid == null) maid = new CostumeModel(Minecraft.getInstance().getEntityModels().bakeLayer(CostumeModel.MAID));
                model = maid;
            }
            model.showOnly(slot);
            return model;
        }
    };
}
