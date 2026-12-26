package io.github.antthluca.blue_hearts.mob_effects;

import io.github.antthluca.blue_hearts.init.InitMobEffects;
import io.github.antthluca.blue_hearts.init.InitItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class CryingCharmEffect extends MobEffect {
    public CryingCharmEffect() {
        super(MobEffectCategory.HARMFUL, 0xFF0055);
    }

    @Override
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            if (player.getHealth() > 1.0F) {
                DamageSource source = player.level().damageSources().magic();
                player.hurt(source, 1.0F);
            } else {
                for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                    ItemStack stack = player.getInventory().getItem(i);

                    if (stack.getItem() == InitItems.MYST_BLUE_GEM.get()) {
                        player.getInventory().setItem(i, new ItemStack(InitItems.CRYING_CHARM.get()));
                        break;
                    }
                }

                // Remove effect
                player.removeEffect(InitMobEffects.CRYING_CHARM.get());
            }
        }

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return true; }
}
