package io.github.antthluca.blue_hearts.datagen;

import io.github.antthluca.blue_hearts.BlueHearts;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import top.theillusivec4.curios.api.CuriosDataProvider;
import top.theillusivec4.curios.api.CuriosSlotTypes;

import java.util.concurrent.CompletableFuture;

public class BHCurioSlotsProvider extends CuriosDataProvider {
    public BHCurioSlotsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(BlueHearts.MODID, output, registries);
    }

    @Override
    public void generate(HolderLookup.Provider provider) {
        this.createEntities("charm_slot")
                .addPlayer()
                .addPresetSlots(CuriosSlotTypes.Preset.CHARM);
    }
}
