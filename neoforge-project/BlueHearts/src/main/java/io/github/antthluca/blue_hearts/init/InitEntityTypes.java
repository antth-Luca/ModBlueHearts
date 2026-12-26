package io.github.antthluca.blue_hearts.init;

import io.github.antthluca.blue_hearts.BlueHearts;
import io.github.antthluca.blue_hearts.entities.azaleeper.Azaleeper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class InitEntityTypes {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(BlueHearts.MODID);

    // Types
    public static final DeferredHolder<EntityType<?>, EntityType<Azaleeper>> AZALEEPER = ENTITIES.registerEntityType(
        "azaleeper",
        Azaleeper::new,
        MobCategory.MONSTER,
        builder -> builder
                .sized(Azaleeper.WIDTH, Azaleeper.HEIGHT)
                .eyeHeight(0.25F)
                .clientTrackingRange(8));
}
