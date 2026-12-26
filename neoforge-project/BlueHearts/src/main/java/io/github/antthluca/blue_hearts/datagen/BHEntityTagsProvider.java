package io.github.antthluca.blue_hearts.datagen;

import io.github.antthluca.blue_hearts.BlueHearts;
import io.github.antthluca.blue_hearts.tags.BHTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.world.entity.EntityType;

import java.util.concurrent.CompletableFuture;

public class BHEntityTagsProvider extends EntityTypeTagsProvider {
    public BHEntityTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, BlueHearts.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(BHTags.AZALEEPER_IGNORES)
                .add(EntityType.CREEPER);
    }
}
