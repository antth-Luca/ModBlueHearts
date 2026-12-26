package io.github.antthluca.blue_hearts.mob_effects;

import io.github.antthluca.blue_hearts.handlers.AttachmentsHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class BlueBloodEffect extends MobEffect {
    public BlueBloodEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x5a82e2);
    }

    @Override
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            AttachmentsHandler.setAndSyncBlueBlood(
                player,
                AttachmentsHandler.getBlueBlood(player)
                        .addMaxBlueBlood(amplifier + 1)
                        .addBlueBlood(amplifier + 1)
            );
        }

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration > 0;
    }
}
