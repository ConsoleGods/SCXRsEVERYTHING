package com.scxr.everything.client;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.client.model.CostumeModel;
import com.scxr.everything.client.model.LordScxrModel;
import com.scxr.everything.client.render.SinSigilRenderer;
import com.scxr.everything.client.render.LordScxrRenderer;
import com.scxr.everything.client.render.VoidBatRenderer;
import com.scxr.everything.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LordScxrModel.LAYER, LordScxrModel::createLayer);
        event.registerLayerDefinition(VoidBatRenderer.LAYER, VoidBatRenderer::createLayer);
        event.registerLayerDefinition(CostumeModel.BUNNY, CostumeModel::createBunny);
        event.registerLayerDefinition(CostumeModel.MAID, CostumeModel::createMaid);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.LORD_SCXR.get(), LordScxrRenderer::new);
        event.registerEntityRenderer(ModEntities.VOID_BAT.get(), VoidBatRenderer::new);
        event.registerEntityRenderer(ModEntities.SIN_SIGIL.get(), SinSigilRenderer::new);
    }
}
