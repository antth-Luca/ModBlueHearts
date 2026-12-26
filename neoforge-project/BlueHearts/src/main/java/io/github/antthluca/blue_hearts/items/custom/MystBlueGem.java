package io.github.antthluca.blue_hearts.items.custom;

import io.github.antthluca.blue_hearts.handlers.ItemTooltipHandler;
import io.github.antthluca.blue_hearts.init.InitItems;
import io.github.antthluca.blue_hearts.init.InitMobEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class MystBlueGem extends Item {
    public MystBlueGem(Properties props) {
        super(props
                .stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        super.appendHoverText(itemStack, ctx, display, builder, flag);
        ItemTooltipHandler.addLore(InitItems.MYST_BLUE_GEM.get().getDescriptionId(), builder);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            player.addEffect(new MobEffectInstance(InitMobEffects.CRYING_CHARM, -1, 0));
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (!ctx.getLevel().isClientSide()) {
            ctx.getPlayer().addEffect(new MobEffectInstance(InitMobEffects.CRYING_CHARM, -1, 0));
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }
}
