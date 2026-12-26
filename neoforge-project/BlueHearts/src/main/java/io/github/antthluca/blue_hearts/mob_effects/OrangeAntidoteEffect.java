package io.github.antthluca.blue_hearts.mob_effects;

import io.github.antthluca.blue_hearts.handlers.AttachmentsHandler;
import io.github.antthluca.blue_hearts.serializers.custom.BlueBloodData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class OrangeAntidoteEffect extends MobEffect {
    public OrangeAntidoteEffect() {
        super(MobEffectCategory.HARMFUL, 0xe7813d);
    }

    @Override
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            BlueBloodData currentData = AttachmentsHandler.getBlueBlood(player);
            if (currentData.getBlueBlood() == 0) {
                DamageSource magic = player.level().damageSources().magic();
                player.hurt(magic, 19f);  // Damage 9.5 hearts
            } else {
                AttachmentsHandler.setAndSyncBlueBlood(
                    player,
                    currentData
                            .setMaxBlueBlood(0)
                            .setBlueBlood(0)
                );
            }
        }

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration > 0;
    }
}
