package io.github.antthluca.blue_hearts.datagen;

import io.github.antthluca.blue_hearts.BlueHearts;
import io.github.antthluca.blue_hearts.blocks.custom.VitalBushBlock;
import io.github.antthluca.blue_hearts.init.InitBlocks;
import io.github.antthluca.blue_hearts.init.InitFoods;
import io.github.antthluca.blue_hearts.init.InitItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;

public class BHModelsProvider extends ModelProvider {
    public BHModelsProvider(PackOutput output) {
        super(output, BlueHearts.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        // Block States and Block Models
        blockModels.createCrossBlock(
            InitBlocks.VITAL_BUSH.get(),
            BlockModelGenerators.PlantType.NOT_TINTED,
            VitalBushBlock.AGE,
            0, 1, 2, 3
        );

        // Item Models
        itemModels.generateFlatItem(InitItems.VITAL_SAP.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(InitItems.BLUE_EYE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(InitItems.MYST_BLUE_GEM.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(InitItems.CRYING_CHARM.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(InitItems.PETRIFIED_BLUE_BLOOD.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(InitItems.HEART_MARBLEMAROON.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(InitItems.PETRIFIED_DICE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(InitItems.BLUE_BLOOD_POTION.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(InitItems.ORANGE_ANTIDOTE_POTION.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(InitItems.AZALEEPER_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(InitFoods.LAZULI_APPLE.get(), ModelTemplates.FLAT_ITEM);
        // Vital Fruit is already treated as a BlockItem
    }
}
