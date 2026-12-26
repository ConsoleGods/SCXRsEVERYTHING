package com.scxr.everything.registry;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.entity.SinSigilEntity;
import com.scxr.everything.entity.LordScxrEntity;
import com.scxr.everything.entity.VoidBatEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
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

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(LORD_SCXR.get(), LordScxrEntity.createAttributes().build());
    }
}
