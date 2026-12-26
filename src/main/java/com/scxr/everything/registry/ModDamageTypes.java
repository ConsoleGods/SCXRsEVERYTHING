package com.scxr.everything.registry;

import com.scxr.everything.ScxrsEverything;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class ModDamageTypes {
    /** Lord Scxr's one-hit-kill attacks. Ignores armor, shields and enchantments; a Totem of Undying still works. */
    public static final ResourceKey<DamageType> EXECUTION = key("execution");
    /** The 37 Sins Sword: ignores everything. */
    public static final ResourceKey<DamageType> SIN = key("sin");

    /** More than any player can survive without a totem. */
    public static final float EXECUTION_DAMAGE = 100000.0F;

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(ScxrsEverything.MODID, name));
    }

    public static DamageSource source(Level level, ResourceKey<DamageType> type, @Nullable Entity direct, @Nullable Entity cause) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type), direct, cause);
    }
}
