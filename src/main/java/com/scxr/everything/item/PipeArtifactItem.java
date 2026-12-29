package com.scxr.everything.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Like a Totem of Undying, but it works from anywhere in the inventory. The effect itself is in PipeArtifactEvents. */
public class PipeArtifactItem extends Item {
    public PipeArtifactItem(Properties props) { super(props); }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        for (int i = 1; i <= 3; i++) tooltip.add(Component.translatable("tooltip.scxrs_everything.pipe_artifact." + i).withStyle(i == 1 ? ChatFormatting.GOLD : ChatFormatting.AQUA));
    }
}
