package com.scxr.everything.event;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.item.CostumeItem;
import com.scxr.everything.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Flight for whoever carries the 37 Sins Sword, and the bunny set's soft landing. */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID)
public class SinsSwordEvents {
    private static final String FLIGHT_TAG = "scxr_sin_flight";

    private static boolean carriesSword(Player player) {
        return player.getInventory().hasAnyMatching(stack -> stack.is(ModItems.THIRTY_SEVEN_SINS_SWORD.get()));
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        CompoundTag data = player.getPersistentData();
        boolean granted = data.getBoolean(FLIGHT_TAG);
        boolean carries = carriesSword(player) || player.containerMenu.getCarried().is(ModItems.THIRTY_SEVEN_SINS_SWORD.get());
        if (carries) {
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
                data.putBoolean(FLIGHT_TAG, true);
            }
        } else if (granted) {
            data.remove(FLIGHT_TAG);
            if (!player.isCreative() && !player.isSpectator()) {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.fallDistance = 0;
                player.onUpdateAbilities();
            }
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && (CostumeItem.hasFullBunny(player) || carriesSword(player))) {
            event.setCanceled(true);
        }
    }
}
