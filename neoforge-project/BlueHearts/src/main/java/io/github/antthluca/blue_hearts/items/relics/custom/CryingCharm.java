package io.github.antthluca.blue_hearts.items.relics.custom;

import io.github.antthluca.blue_hearts.handlers.AttachmentsHandler;
import io.github.antthluca.blue_hearts.handlers.CurioItemsHandler;
import io.github.antthluca.blue_hearts.handlers.ItemTooltipHandler;
import io.github.antthluca.blue_hearts.init.InitItems;
import io.github.antthluca.blue_hearts.serializers.custom.BlueBloodData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.function.Consumer;

public class CryingCharm extends Item implements ICurioItem {
    public CryingCharm(Properties props) {
        super(props
                .stacksTo(1)
                .rarity(Rarity.RARE));
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        super.appendHoverText(itemStack, ctx, display, builder, flag);
        ItemTooltipHandler.addLoreAndEffects(InitItems.CRYING_CHARM.get().getDescriptionId(), 1, builder);
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (slotContext.entity() instanceof Player player) {
            // Game global time
            long gameTime = player.level().getGameTime();

            // 30 sec (600 ticks)
            if (gameTime % 600 == 0) {
                BlueBloodData current = AttachmentsHandler.getBlueBlood(player);

                if (current.getMaxBlueBlood() <= 0) return;  // Not "Max Blue Blood" => not effect

                if (current.isMaximum()) return;  // Already maximum

                // Add 0.5 Blue Blood
                AttachmentsHandler.setAndSyncBlueBlood(
                    player,
                    current.addBlueBlood(0.5F)
                );
            }
        }
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        return ICurioItem.super.canEquip(context, stack)
                && !CurioItemsHandler.hasCurio(context.entity(), InitItems.CRYING_CHARM.get());
    }
}
