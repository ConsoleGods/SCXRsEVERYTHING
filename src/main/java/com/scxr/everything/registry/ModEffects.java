package com.scxr.everything.registry;

import com.scxr.everything.ScxrsEverything;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ScxrsEverything.MODID);

    /** Does nothing by itself: the rainbow trip on the player's screen is drawn by HighOnLifeFx. */
    public static final RegistryObject<MobEffect> HIGH_ON_LIFE = EFFECTS.register("high_on_life", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xFF5AD8) {});

    /** One minute, starting over with every puff. No potion swirls, only the icon. */
    public static MobEffectInstance highOnLife() { return new MobEffectInstance(HIGH_ON_LIFE.get(), 1200, 0, false, false, true); }
}
