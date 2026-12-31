package com.scxr.everything.doe;

import com.scxr.everything.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Doe. One of him turns up in every village, always with a deal. */
public class DoeEntity extends PathfinderMob {
    public static final int YELL_TIME = 50;
    /** After a deal falls through he needs a moment before he shows his goods again. */
    public static final int SULK_TIME = 20 * 20;
    private static final EntityDataAccessor<Integer> YELL = SynchedEntityData.defineId(DoeEntity.class, EntityDataSerializers.INT);

    private final Map<UUID, DoeTalk> talks = new HashMap<>();
    private long sulkUntil;
    private DoeDeals deals;

    public DoeEntity(EntityType<? extends DoeEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        ((GroundPathNavigation) this.getNavigation()).setCanOpenDoors(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 37).add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(YELL, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(2, new MoveTowardsRestrictionGoal(this, 0.6));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8, 0.05F));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.5));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    public void settle(BlockPos home) { this.restrictTo(home, 22); }
    public int getYell() { return this.entityData.get(YELL); }
    public boolean isSulking() { return this.level().getGameTime() < this.sulkUntil; }

    public DoeDeals deals() {
        long day = this.level().getDayTime() / 24000L;
        if (this.deals == null || this.deals.day() != day) this.deals = DoeDeals.forDay(this.getUUID(), day);
        return this.deals;
    }

    // ---- talking ----

    @Override
    protected @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || player.isSecondaryUseActive()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer sp) {
            DoeTalk talk = new DoeTalk(this, sp);
            this.talks.put(sp.getUUID(), talk);
            this.playSound(SoundEvents.VILLAGER_AMBIENT, 1, 0.8F);
            talk.greet();
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    /** An answer that came back from the dialogue screen. */
    public void answer(ServerPlayer player, int step, int option) {
        DoeTalk talk = this.talks.get(player.getUUID());
        if (talk != null && this.isAlive() && player.isAlive() && player.distanceToSqr(this) < 100) talk.choose(step, option);
    }

    public void endTalk(ServerPlayer player) { this.talks.remove(player.getUUID()); }

    /** The deal failed. Everyone nearby gets to hear about it. */
    public void yell() {
        if (!(this.level() instanceof ServerLevel level)) return;
        this.entityData.set(YELL, YELL_TIME);
        this.sulkUntil = level.getGameTime() + SULK_TIME;
        this.playSound(ModSounds.DOE_YELL.get(), 2.0F, 1.0F);
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getY() + 1.9, this.getZ(), 7, 0.4, 0.3, 0.4, 0);
        Component line = Component.literal("<").append(this.getName()).append("> ").append(Component.translatable("doe.scxrs_everything.yell").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(this) < 32 * 32) p.sendSystemMessage(line);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        int yell = this.getYell();
        if (yell > 0) this.entityData.set(YELL, yell - 1);
        if (this.tickCount % 10 == 0) {
            this.talks.entrySet().removeIf(t -> {
                Player p = this.level().getPlayerByUUID(t.getKey());
                return p == null || !p.isAlive() || p.distanceToSqr(this) > 100;
            });
        }
        if (!this.talks.isEmpty()) {     // stand still and face whoever he is talking to
            this.getNavigation().stop();
            Player p = this.level().getPlayerByUUID(this.talks.keySet().iterator().next());
            if (p != null) this.getLookControl().setLookAt(p, 30, 30);
        }
    }

    // ---- he is always there: nothing in survival can kill, move or tow him away ----

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.isCreativePlayer()) return super.hurt(source, amount);
        if (!this.level().isClientSide && source.getEntity() instanceof Player && this.getYell() == 0) this.yell();
        return false;
    }

    @Override public boolean canBeLeashed(@NotNull Player player) { return false; }
    @Override public boolean startRiding(@NotNull Entity vehicle, boolean force) { return false; }
    @Override public boolean canChangeDimensions() { return false; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override protected void doPush(@NotNull Entity e) {}
    @Override public boolean shouldShowName() { return true; }
    @Override protected int decreaseAirSupply(int air) { return air; }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.hasRestriction()) tag.put("Home", NbtUtils.writeBlockPos(this.getRestrictCenter()));
        tag.putLong("SulkUntil", this.sulkUntil);
        if (this.deals != null) tag.put("Deals", this.deals.save());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Home")) this.settle(NbtUtils.readBlockPos(tag.getCompound("Home")));
        this.sulkUntil = tag.getLong("SulkUntil");
        if (tag.contains("Deals")) this.deals = DoeDeals.load(this.getUUID(), tag.getCompound("Deals"));
    }

}
