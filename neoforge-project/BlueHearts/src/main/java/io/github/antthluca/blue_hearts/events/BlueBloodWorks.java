package io.github.antthluca.blue_hearts.events;

import io.github.antthluca.blue_hearts.BlueHearts;
import io.github.antthluca.blue_hearts.handlers.AttachmentsHandler;
import io.github.antthluca.blue_hearts.handlers.CombatHandler;
import io.github.antthluca.blue_hearts.handlers.CurioItemsHandler;
import io.github.antthluca.blue_hearts.init.InitItems;
import io.github.antthluca.blue_hearts.items.relics.custom.PetrifiedBlueBlood;
import io.github.antthluca.blue_hearts.serializers.custom.BlueBloodData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;

@EventBusSubscriber(modid = BlueHearts.MODID)
public class BlueBloodWorks {
    @SubscribeEvent
    public static void onPlayerJoinWorld(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide()) {
            if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                AttachmentsHandler.syncBlueBlood(serverPlayer);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerHurted(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        BlueBloodData currentData = AttachmentsHandler.getBlueBlood(player);

        if (!currentData.hasRemaining()) return;

        final float rawDamage = event.getAmount();

        // Petrified Blue Blood
        final float adjustedDamage = CurioItemsHandler.hasCurio(player, InitItems.PETRIFIED_BLUE_BLOOD.get())
                ? CombatHandler.getDamageAfterPureAbsorb(
                rawDamage,
                PetrifiedBlueBlood.ARMOR,
                PetrifiedBlueBlood.TOUGHNESS_ARMOR)
                : rawDamage;

        final float currentBlueBlood = currentData.getBlueBlood();
        final DamageSource source = event.getSource();

        if (adjustedDamage < currentBlueBlood) {
            AttachmentsHandler.setAndSyncBlueBlood(player, currentData.subBlueBlood(adjustedDamage));
            event.setCanceled(true);
        } else {
            AttachmentsHandler.setAndSyncBlueBlood(player, currentData.setBlueBlood(0));

            // Heart of Marblemaroon
            if (CurioItemsHandler.hasCurio(player, InitItems.HEART_MARBLEMAROON.get())) {
                player.hurt(source, Float.MAX_VALUE);
                CurioItemsHandler.removeCurio(player, InitItems.HEART_MARBLEMAROON.get());
                event.setCanceled(true);
                return;
            } else if (adjustedDamage == currentBlueBlood) {
                event.setCanceled(true);
            } else {
                event.setAmount(adjustedDamage - currentBlueBlood);
            }
        }

        // Sound
        SoundEvent hurtSound = source.type().effects().sound();
        if (hurtSound != null) {
            Level level = player.level();
            level.playSound(
                    null,
                    player.getX(), player.getY(), player.getZ(),
                    hurtSound,
                    player.getSoundSource(),
                    1.0F,
                    (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2F + 1.0F
            );
        }
    }

    @SubscribeEvent
    public static void onPlayersWakeUp(SleepFinishedTimeEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            serverLevel.players().forEach(serverPlayer -> {
                BlueBloodData currentData = AttachmentsHandler.getBlueBlood(serverPlayer);

                AttachmentsHandler.setAndSyncBlueBlood(
                    serverPlayer,
                    currentData.setBlueBlood(currentData.getMaxBlueBlood())
                );
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerEffectAdded(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            MobEffectInstance effectIntance = event.getEffectInstance();

            if (effectIntance.getEffect().equals(MobEffects.ABSORPTION)) {
                BlueBloodData currentData = AttachmentsHandler.getBlueBlood(player);
                if (currentData.isMaximum()) return;

                float yellowHearts = (4 * (1 + effectIntance.getAmplifier())) / 2.0F;
                float currentBlueBlood = currentData.getBlueBlood();
                float maxBlueBlood = currentData.getMaxBlueBlood();

                if (currentBlueBlood + yellowHearts > maxBlueBlood) {
                    player.setAbsorptionAmount((yellowHearts - (maxBlueBlood - currentBlueBlood)) / 2);
                    AttachmentsHandler.setAndSyncBlueBlood(
                        player,
                        currentData.setBlueBlood(maxBlueBlood)
                    );
                } else {
                    AttachmentsHandler.setAndSyncBlueBlood(
                        player,
                        currentData.addBlueBlood(yellowHearts)
                    );
                }
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
        }
    }
}
