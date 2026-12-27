package io.github.antthluca.blue_hearts.init;

import io.github.antthluca.blue_hearts.BlueHearts;
import io.github.antthluca.blue_hearts.items.custom.MystBlueGem;
import io.github.antthluca.blue_hearts.items.potions.custom.BlueBloodPotion;
import io.github.antthluca.blue_hearts.items.potions.custom.OrangeAntidotePotion;
import io.github.antthluca.blue_hearts.items.relics.custom.CryingCharm;
import io.github.antthluca.blue_hearts.items.relics.custom.HeartMarblemaroon;
import io.github.antthluca.blue_hearts.items.relics.custom.PetrifiedBlueBlood;
import io.github.antthluca.blue_hearts.items.relics.custom.PetrifiedDice;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class InitItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BlueHearts.MODID);

    // Items
    public static final DeferredItem<Item> VITAL_SAP = ITEMS.registerSimpleItem(
        "vital_sap");

    public static final DeferredItem<Item> BLUE_EYE = ITEMS.registerSimpleItem(
        "blue_eye", (props) -> props.stacksTo(16));

    public static final DeferredItem<Item> MYST_BLUE_GEM = ITEMS.registerItem(
        "myst_blue_gem", MystBlueGem::new);

    // Relics
    public static final DeferredItem<Item> CRYING_CHARM = ITEMS.registerItem(
        "crying_charm", CryingCharm::new);

    public static final DeferredItem<Item> PETRIFIED_BLUE_BLOOD = ITEMS.registerItem(
        "petrified_blue_blood", PetrifiedBlueBlood::new);

    public static final DeferredItem<Item> HEART_MARBLEMAROON = ITEMS.registerItem(
        "heart_marblemaroon", HeartMarblemaroon::new);

    public static final DeferredItem<Item> PETRIFIED_DICE = ITEMS.registerItem(
        "petrified_dice", PetrifiedDice::new);

    // Potions
    public static final DeferredItem<Item> BLUE_BLOOD_POTION = ITEMS.registerItem(
        "blue_blood_potion", BlueBloodPotion::new);

    public static final DeferredItem<Item> ORANGE_ANTIDOTE_POTION = ITEMS.registerItem(
        "orange_antidote_potion", OrangeAntidotePotion::new);

    // Spawn Eggs
    public static final DeferredItem<SpawnEggItem> AZALEEPER_SPAWN_EGG = ITEMS.registerItem(
        "azaleeper_spawn_egg",
        SpawnEggItem::new,
        props -> props.spawnEgg(InitEntityTypes.AZALEEPER.get()));
}
