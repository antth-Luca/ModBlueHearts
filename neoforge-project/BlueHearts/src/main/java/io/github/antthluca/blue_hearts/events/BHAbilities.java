package io.github.antthluca.blue_hearts.events;

import io.github.antthluca.blue_hearts.BlueHearts;
import io.github.antthluca.blue_hearts.handlers.AttachmentsHandler;
import io.github.antthluca.blue_hearts.handlers.CombatHandler;
import io.github.antthluca.blue_hearts.handlers.CurioItemsHandler;
import io.github.antthluca.blue_hearts.init.InitItems;
import io.github.antthluca.blue_hearts.items.relics.custom.PetrifiedBlueBlood;
import io.github.antthluca.blue_hearts.items.relics.custom.PetrifiedDice;
import io.github.antthluca.blue_hearts.serializers.custom.BlueBloodData;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;

import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = BlueHearts.MODID)
public class BHAbilities {
    private static final Map<Player, Mark> CRITS = new WeakHashMap<>();
    private static final int DEFAULT_INV_TICKS = 20;

    // Sync blue hearts - server to client
    @SubscribeEvent
    public static void onPlayerJoinWorld(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide()) {
            if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                AttachmentsHandler.syncBlueBlood(serverPlayer);
            }
        }
    }

    // Mark a critical strike for Petrified Dice
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onCritStrike(CriticalHitEvent event) {
        if (event.isCriticalHit() && event.getTarget() instanceof ServerPlayer target) {
            CRITS.put(target, new Mark(event.getEntity().getId(), target.level().getGameTime()));
        }
    }

    // Damage
    @SubscribeEvent
    public static void onPlayerHurted(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        // Petrified Dice
        Mark crit = CRITS.remove(player);

        if (event.getAmount() >= Float.MAX_VALUE) return;  // Marblemaroon and kill command

        final DamageSource source = event.getSource();
        BlueBloodData current = AttachmentsHandler.getBlueBlood(player);
        boolean hasDice = CurioItemsHandler.hasCurio(player, InitItems.PETRIFIED_DICE.get());

        if ((hasDice || current.hasRemaining())
            && player.invulnerableTime > 10
            && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
                event.setCanceled(true);
                return;
        }

        if (source.getEntity() != null && hasDice) {
            Entity direct = source.getDirectEntity();
            boolean isMeleeCrit = crit != null && direct != null
                    && crit.attackerId() == direct.getId()
                    && crit.time() == player.level().getGameTime();
            boolean isArrowCrit = direct instanceof AbstractArrow arrow && arrow.isCritArrow();

            // Double critical damage
            if (isMeleeCrit || isArrowCrit) {
                event.setAmount(event.getAmount() * 2.0F);
                player.level().playSound(
                    null,
                    player.getX(), player.getY(), player.getZ(),
                    SoundEvents.CHAIN_BREAK,
                    player.getSoundSource(),
                    1.0F, 1.0F
                );
            // Dodge
            } else if (player.getRandom().nextFloat() < PetrifiedDice.DODGE_CHANCE) {
                event.setCanceled(true);
                player.invulnerableTime = DEFAULT_INV_TICKS;
                player.level().playSound(
                    null,
                    player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_STEP,
                    player.getSoundSource(),
                    1.0F, 1.0F
                );
                return;
            }
        }
        // END Petrified Dice

        if (!current.hasRemaining()) return;

        final float rawDamage = event.getAmount();

        // Petrified Blue Blood
        final float adjustedDamage = CurioItemsHandler.hasCurio(player, InitItems.PETRIFIED_BLUE_BLOOD.get())
                ? CombatHandler.getDamageAfterPureAbsorb(
                    rawDamage,
                    PetrifiedBlueBlood.ARMOR,
                    PetrifiedBlueBlood.TOUGHNESS_ARMOR
                ) : rawDamage;
        // END Petrified Blue Blood

        final float currentBlueBlood = current.getBlueBlood();

        if (adjustedDamage < currentBlueBlood) {
            AttachmentsHandler.setAndSyncBlueBlood(player, current.subBlueBlood(adjustedDamage));
            event.setCanceled(true);
            player.invulnerableTime = DEFAULT_INV_TICKS;
        } else {
            AttachmentsHandler.setAndSyncBlueBlood(player, current.setBlueBlood(0));

            // Heart of Marblemaroon
            if (CurioItemsHandler.hasCurio(player, InitItems.HEART_MARBLEMAROON.get())) {
                CurioItemsHandler.removeCurio(player, InitItems.HEART_MARBLEMAROON.get());
                player.hurt(source, Float.MAX_VALUE);
                event.setCanceled(true);
                return;
            // END Heart of Marblemaroon
            } else if (adjustedDamage == currentBlueBlood) {
                event.setCanceled(true);
                player.invulnerableTime = DEFAULT_INV_TICKS;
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

    // Restores blue hearts on sleep
    @SubscribeEvent
    public static void onPlayersWakeUp(SleepFinishedTimeEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            serverLevel.players().forEach(serverPlayer -> {
                BlueBloodData current = AttachmentsHandler.getBlueBlood(serverPlayer);

                AttachmentsHandler.setAndSyncBlueBlood(
                    serverPlayer,
                    current.setBlueBlood(current.getMaxBlueBlood())
                );
            });
        }
    }

    // Goodfellow’s Ability
    @SubscribeEvent
    public static void onPlayerAbsorptionAdded(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            MobEffectInstance effectIntance = event.getEffectInstance();

            if (effectIntance.getEffect().equals(MobEffects.ABSORPTION)) {
                BlueBloodData current = AttachmentsHandler.getBlueBlood(player);
                if (current.isMaximum()) return;

                float yellowHearts = (4 * (1 + effectIntance.getAmplifier())) / 2.0F;
                float currentBlueBlood = current.getBlueBlood();
                float maxBlueBlood = current.getMaxBlueBlood();

                if (currentBlueBlood + yellowHearts > maxBlueBlood) {
                    player.setAbsorptionAmount((yellowHearts - (maxBlueBlood - currentBlueBlood)) / 2);
                    AttachmentsHandler.setAndSyncBlueBlood(
                        player,
                        current.setBlueBlood(maxBlueBlood)
                    );
                } else {
                    AttachmentsHandler.setAndSyncBlueBlood(
                        player,
                        current.addBlueBlood(yellowHearts)
                    );
                }
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
        }
    }

    // Not apply some effects with Heart of Marblemaroon
    @SubscribeEvent
    public static void onPlayerEffectAdded(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            if (CurioItemsHandler.hasCurio(player, InitItems.HEART_MARBLEMAROON.get())) {
                Holder<MobEffect> effect = event.getEffectInstance().getEffect();

                if (effect.is(MobEffects.REGENERATION)
                    || effect.is(MobEffects.SATURATION)
                    || effect.is(MobEffects.HUNGER)) {
                        event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
                }
            }
        }
    }

    // Heal with Heart of Marblemaroon
    @SubscribeEvent
    public static void onPlayerHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player player
            && CurioItemsHandler.hasCurio(player, InitItems.HEART_MARBLEMAROON.get())) {
                event.setAmount(0);
        }
    }

    private record Mark(int attackerId, long time) { }
}
