package com.scxr.everything.client;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.item.SinTextUtil;
import com.scxr.everything.registry.ModItems;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Shows the sword's attack damage as infinity. */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID, value = Dist.CLIENT)
public final class SinsTooltip {
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (!event.getItemStack().is(ModItems.THIRTY_SEVEN_SINS_SWORD.get())) return;
        String damage = I18n.get("attribute.name.generic.attack_damage");
        List<Component> lines = event.getToolTip();
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).getString().trim().endsWith(damage)) lines.set(i, Component.literal(" ").append(SinTextUtil.shimmer("\u221E " + damage)));
        }
    }
}
