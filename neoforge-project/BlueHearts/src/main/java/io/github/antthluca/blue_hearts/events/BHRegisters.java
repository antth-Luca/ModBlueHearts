package io.github.antthluca.blue_hearts.events;

import io.github.antthluca.blue_hearts.BlueHearts;
import io.github.antthluca.blue_hearts.entities.azaleeper.Azaleeper;
import io.github.antthluca.blue_hearts.entities.azaleeper.AzaleeperModel;
import io.github.antthluca.blue_hearts.entities.azaleeper.AzaleeperRenderer;
import io.github.antthluca.blue_hearts.init.InitEntityTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

public class BHRegisters {
    @EventBusSubscriber(modid = BlueHearts.MODID)
    public static class CommonRegisters {
        @SubscribeEvent
        public static void onRegisterEntityAttributes(EntityAttributeCreationEvent event) {
            event.put(InitEntityTypes.AZALEEPER.get(), Azaleeper.createAttributes().build());
        }
    }

    @EventBusSubscriber(modid = BlueHearts.MODID, value = Dist.CLIENT)
    public static class ClientRegisters {
        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(InitEntityTypes.AZALEEPER.get(), AzaleeperRenderer::new);
        }

        @SubscribeEvent
        public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(AzaleeperRenderer.LAYER_LOCATION, AzaleeperModel::createBodyLayer);
        }
    }
}
