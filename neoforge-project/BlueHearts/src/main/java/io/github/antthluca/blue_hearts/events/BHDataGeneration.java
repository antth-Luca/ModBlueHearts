package io.github.antthluca.blue_hearts.events;

import io.github.antthluca.blue_hearts.BlueHearts;
import io.github.antthluca.blue_hearts.datagen.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = BlueHearts.MODID)
public class BHDataGeneration {
    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        event.createProvider(BHBlockTagsProvider::new);
        event.createProvider(BHItemTagsProvider::new);
        event.createProvider(BHEntityTagsProvider::new);
        event.createProvider(BHAdvancementsProvider::new);
        event.createProvider(BHWorldGenProvider::new);
        event.createProvider(BHLootTableProvider::new);
        event.createProvider(BHRecipesProvider.Runner::new);
        event.createProvider(BHCurioSlotsProvider::new);

        event.createProvider(BHLanguageProvider::new);
        event.createProvider(BHModelsProvider::new);
    }
}
