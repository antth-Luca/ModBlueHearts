package io.github.antthluca.blue_hearts.items.relics.custom;

import io.github.antthluca.blue_hearts.handlers.AttachmentsHandler;
import io.github.antthluca.blue_hearts.handlers.CurioItemsHandler;
import io.github.antthluca.blue_hearts.handlers.ItemTooltipHandler;
import io.github.antthluca.blue_hearts.init.InitItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.function.Consumer;

public class HeartMarblemaroon extends Item implements ICurioItem {
    public static final int CONVERSION_HEARTS = 10;

    public HeartMarblemaroon(Properties props) {
        super(props
                .stacksTo(1)
                .rarity(Rarity.EPIC));
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        super.appendHoverText(itemStack, ctx, display, builder, flag);
        ItemTooltipHandler.addLoreAndEffects(InitItems.HEART_MARBLEMAROON.get().getDescriptionId(), 1, builder);
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (slotContext.entity() instanceof Player player) {
            FoodData food = player.getFoodData();
            food.setFoodLevel(20);
            food.setSaturation(0);
        }
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        if (!ICurioItem.super.canEquip(context, stack)) return false;
        if (CurioItemsHandler.hasCurio(context.entity(), InitItems.HEART_MARBLEMAROON.get())) return false;
        if (!(context.entity() instanceof Player player)) return false;

        return AttachmentsHandler.getBlueBlood(player).getMaxBlueBlood() > 0;
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        ICurioItem.super.onEquip(slotContext, prevStack, stack);

        if (slotContext.entity() instanceof Player player) {
            AttachmentsHandler.setAndSyncBlueBlood(
                player,
                AttachmentsHandler.getBlueBlood(player)
                        .addMaxBlueBlood(CONVERSION_HEARTS, player)
                        .addBlueBlood(CONVERSION_HEARTS)
            );
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        ICurioItem.super.onUnequip(slotContext, newStack, stack);

        if (slotContext.entity() instanceof Player player) {
            AttachmentsHandler.setAndSyncBlueBlood(
                player,
                AttachmentsHandler.getBlueBlood(player)
                        .subMaxBlueBlood(CONVERSION_HEARTS)
                        .subBlueBlood(CONVERSION_HEARTS)
            );
        }
    }
}
