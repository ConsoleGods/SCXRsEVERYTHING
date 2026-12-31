package com.scxr.everything.registry;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.entity.SinSigilEntity;
import com.scxr.everything.entity.LordScxrEntity;
import com.scxr.everything.entity.VoidBatEntity;
import com.scxr.everything.entity.ShadowWolfEntity;
import com.scxr.everything.entity.SinCutsEntity;
import com.scxr.everything.entity.PipeCrewEntity;
import com.scxr.everything.entity.CobbleShotEntity;
import com.scxr.everything.doe.DoeEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ScxrsEverything.MODID);

    /** Lord Scxr, the 37th sin: boss of the Sin Cathedral. */
    public static final RegistryObject<EntityType<LordScxrEntity>> LORD_SCXR = ENTITIES.register("lord_scxr", () ->
            EntityType.Builder.of(LordScxrEntity::new, MobCategory.MONSTER).sized(1.2F, 3.7F).fireImmune()
                    .clientTrackingRange(12).updateInterval(1).build("lord_scxr"));

    public static final RegistryObject<EntityType<VoidBatEntity>> VOID_BAT = ENTITIES.register("void_bat", () ->
            EntityType.Builder.<VoidBatEntity>of(VoidBatEntity::new, MobCategory.MISC).sized(0.7F, 0.5F).fireImmune()
                    .clientTrackingRange(8).updateInterval(1).build("void_bat"));

    public static final RegistryObject<EntityType<SinSigilEntity>> SIN_SIGIL = ENTITIES.register("sin_sigil", () ->
            EntityType.Builder.<SinSigilEntity>of(SinSigilEntity::new, MobCategory.MISC).sized(1.0F, 0.2F).fireImmune()
                    .clientTrackingRange(8).updateInterval(20).build("sin_sigil"));

    public static final RegistryObject<EntityType<ShadowWolfEntity>> SHADOW_WOLF = ENTITIES.register("shadow_wolf", () ->
            EntityType.Builder.of(ShadowWolfEntity::new, MobCategory.MONSTER).sized(0.9F, 1.15F).fireImmune().clientTrackingRange(10).updateInterval(2).build("shadow_wolf"));

    public static final RegistryObject<EntityType<SinCutsEntity>> SIN_CUTS = ENTITIES.register("sin_cuts", () ->
            EntityType.Builder.<SinCutsEntity>of(SinCutsEntity::new, MobCategory.MISC).sized(1.0F, 0.2F).fireImmune()
                    .clientTrackingRange(8).updateInterval(20).build("sin_cuts"));

    public static final RegistryObject<EntityType<PipeCrewEntity>> CAPTAIN_47 = ENTITIES.register("captain_47", () ->
            EntityType.Builder.of(PipeCrewEntity::new, MobCategory.MONSTER).sized(0.75F, 2.35F).clientTrackingRange(10).build("captain_47"));

    public static final RegistryObject<EntityType<PipeCrewEntity>> PIPE_DECKHAND = ENTITIES.register("pipe_deckhand", () ->
            EntityType.Builder.of(PipeCrewEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).clientTrackingRange(8).build("pipe_deckhand"));

    public static final RegistryObject<EntityType<CobbleShotEntity>> COBBLE_SHOT = ENTITIES.register("cobble_shot", () ->
            EntityType.Builder.<CobbleShotEntity>of(CobbleShotEntity::new, MobCategory.MISC).sized(0.35F, 0.35F)
                    .clientTrackingRange(4).updateInterval(5).build("cobble_shot"));

    /** Doe, the dealer. One per village. */
    public static final RegistryObject<EntityType<DoeEntity>> DOE = ENTITIES.register("doe", () ->
            EntityType.Builder.<DoeEntity>of(DoeEntity::new, MobCategory.MISC).sized(0.6F, 1.95F).fireImmune().clientTrackingRange(10).build("doe"));

    @SubscribeEvent
    public static void spawnRules(SpawnPlacementRegisterEvent event) {
        for (EntityType<PipeCrewEntity> type : java.util.List.of(CAPTAIN_47.get(), PIPE_DECKHAND.get())) {
            event.register(type, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
    }

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(LORD_SCXR.get(), LordScxrEntity.createAttributes().build());
        event.put(SHADOW_WOLF.get(), ShadowWolfEntity.createAttributes().build());
        event.put(CAPTAIN_47.get(), PipeCrewEntity.captain().build());
        event.put(DOE.get(), DoeEntity.createAttributes().build());
        event.put(PIPE_DECKHAND.get(), PipeCrewEntity.deckhand().build());
    }
}
