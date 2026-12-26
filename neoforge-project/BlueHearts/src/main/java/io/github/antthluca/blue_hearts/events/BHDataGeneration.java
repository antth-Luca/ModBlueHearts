package io.github.antthluca.blue_hearts.events;

import io.github.antthluca.blue_hearts.BlueHearts;
import io.github.antthluca.blue_hearts.datagen.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = BlueHearts.MODID)
public class BHDataGeneration {
    @SubscribeEvent
    public static void gatherServerData(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        PackOutput out = gen.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        // Block Tags
        BHBlockTagsProvider blockTags = gen.addProvider(true,
            new BHBlockTagsProvider(out, lookup));

        // Item Tags
        gen.addProvider(true,
            new BHItemTagsProvider(out, lookup));

        // Advancements
        gen.addProvider(true,
            new BHAdvancementsProvider(out, lookup));

        // World Generation
        gen.addProvider(true,
            new BHWorldGenProvider(out, lookup));

        // Loot Tables
        gen.addProvider(true,
            new BHLootTableProvider(out));

        // Recipes
        gen.addProvider(true,
            new BHRecipesProvider(out));

        // Curios Slots
        gen.addProvider(true,
            new BHCurioSlotsProvider(out, lookup));
    }

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        PackOutput out = gen.getPackOutput();

        // Models
        gen.addProvider(true, new BHModelsProvider(out));

        // Block States
        gen.addProvider(true, new BHBlockStateProvider(out));

        // Languages
        gen.addProvider(true, new BHLanguageProvider(out));
    }
}
