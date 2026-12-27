package io.github.antthluca.blue_hearts.datagen;

import io.github.antthluca.blue_hearts.blocks.custom.VitalBushBlock;
import io.github.antthluca.blue_hearts.init.InitBlocks;
import io.github.antthluca.blue_hearts.init.InitEntityTypes;
import io.github.antthluca.blue_hearts.init.InitFoods;
import net.minecraft.advancements.criterion.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class BHLootTableProvider extends LootTableProvider {
    public BHLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Set.of(), List.of(
            new SubProviderEntry(BHBlockLoot::new, LootContextParamSets.BLOCK),
            new SubProviderEntry(BHEntityLoot::new, LootContextParamSets.ENTITY)
        ), registries);
    }

    public static final class BHBlockLoot extends BlockLootSubProvider {
        public BHBlockLoot(HolderLookup.Provider registries) {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
        }

        @Override
        protected void generate() {
            this.add(InitBlocks.VITAL_BUSH.get(), block -> LootTable.lootTable().withPool(
                LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(InitFoods.VITAL_FRUIT.get())
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(VitalBushBlock.AGE, 3))))));
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return InitBlocks.BLOCKS.getEntries().stream()
                    .map(entry -> (Block) entry.value())
                    .toList();
        }
    }

    public static final class BHEntityLoot extends EntityLootSubProvider {
        public BHEntityLoot(HolderLookup.Provider registries) {
            super(FeatureFlags.REGISTRY.allFlags(), registries);
        }

        @Override
        public void generate() {
            add(InitEntityTypes.AZALEEPER.get(), LootTable.lootTable().withPool(
                LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.GUNPOWDER)
                                .apply(SetItemCountFunction.setCount(
                                    UniformGenerator.between(0.0F, 2.0F)
                                ))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                    this.registries,
                                    UniformGenerator.between(0.0F, 1.0F)
                                )))));
        }

        @Override
        protected Stream<EntityType<?>> getKnownEntityTypes() {
            return InitEntityTypes.ENTITIES.getEntries().stream()
                    .map(entry -> (EntityType<?>) entry.value());
        }
    }
}
