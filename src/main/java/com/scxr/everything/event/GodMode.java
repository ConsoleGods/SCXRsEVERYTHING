package com.scxr.everything.event;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.scxr.everything.ScxrsEverything;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** /scxrity x2026 x12 x30 GodMode 1|0: can't be hurt or killed by anything, even in survival. */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID)
public class GodMode {
    private static final String TAG = "scxr_god_mode";

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("scxrity").requires(GodMode::mayUse)
                .then(Commands.literal("x2026").then(Commands.literal("x12").then(Commands.literal("x30").then(Commands.literal("GodMode")
                        .then(Commands.argument("on", IntegerArgumentType.integer(0, 1)).executes(ctx -> set(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "on") == 1))))))));
    }

    /** Your own single-player world always works, even with cheats off. On a server it takes operator rights. */
    private static boolean mayUse(CommandSourceStack source) {
        return source.hasPermission(2) || (source.getEntity() instanceof ServerPlayer p && source.getServer().isSingleplayerOwner(p.getGameProfile()));
    }

    private static int set(CommandSourceStack source, boolean on) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        // this sub-tag is copied when a player respawns and is saved with the player
        CompoundTag kept = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        kept.putBoolean(TAG, on);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        if (on) player.setHealth(player.getMaxHealth());
        source.sendSuccess(() -> Component.translatable("message.scxrs_everything.god_mode." + (on ? "on" : "off")).withStyle(on ? ChatFormatting.GOLD : ChatFormatting.GRAY), false);
        return 1;
    }

    public static boolean isOn(Entity e) { return e instanceof ServerPlayer p && p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(TAG); }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttack(LivingAttackEvent event) {
        if (isOn(event.getEntity())) event.setCanceled(true);
    }

    /** Second safety net for anything that sets health to zero directly. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!isOn(event.getEntity())) return;
        event.setCanceled(true);
        event.getEntity().setHealth(event.getEntity().getMaxHealth());
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !isOn(event.player)) return;
        ServerPlayer player = (ServerPlayer) event.player;
        if (player.isOnFire()) player.clearFire();
        // without this an immortal player would fall through the void forever
        if (player.getY() < player.level().getMinBuildHeight() - 24) {
            ServerLevel overworld = player.server.overworld();
            BlockPos spawn = overworld.getSharedSpawnPos();
            player.teleportTo(overworld, spawn.getX() + 0.5, spawn.getY() + 1, spawn.getZ() + 0.5, player.getYRot(), 0);
            player.fallDistance = 0;
        }
    }
}
