package io.github.antthluca.blue_hearts.entities.azaleeper;

import io.github.antthluca.blue_hearts.tags.BHTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Azaleeper extends Monster {
    public static final float WIDTH = 0.7F;
    public static final float HEIGHT = 1.375F;


    private static final EntityDataAccessor<Boolean> FALLING =
            SynchedEntityData.defineId(Azaleeper.class, EntityDataSerializers.BOOLEAN);
    private static final byte WARN_EVENT = 100;
    public static final int WARN_DURATION = 20;
    public static final int FLIP_DURATION = 6;
    private static final int MAX_DROP = 24;  // Column vision
    private static final int MAX_SNAP = 10;  // Spawn place search
    private static final float EXPLOSION_RADIUS = 3.0F;

    private int warnCooldown = 200;
    private int warnTicks;
    private int fallTicks;

    public Azaleeper(EntityType<? extends Azaleeper> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FALLING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F, 1.0F));
    }

    @Override
    public int getMaxHeadXRot() {
        return 90;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.warnTicks > 0) {
            this.warnTicks--;
        }
        if (isFalling()) {
            this.fallTicks++;
        }

        if (this.level().isClientSide() || !this.isAlive()) {
            return;
        }

        if (isFalling()) {
            if (this.onGround() && this.fallTicks > 1) {
                explode();
            }
            return;
        }

        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);

        if (!hasCeiling() || (this.tickCount % 2 == 0 && hasPreyBelow())) {
            drop();
            return;
        }

        if (--this.warnCooldown <= 0) {
            this.warnCooldown = 200 + this.random.nextInt(400); // 10 a 30 segundos
            this.playSound(SoundEvents.CREEPER_PRIMED, 1.0F, 0.5F);
            this.level().broadcastEntityEvent(this, WARN_EVENT);
        }
    }

    private void drop() {
        this.entityData.set(FALLING, true);
        this.setNoGravity(false);
        this.playSound(SoundEvents.CREEPER_PRIMED, 1.0F, 0.5F);
    }

    private void explode() {
        this.dead = true;
        this.level().explode(
            this,
            this.getX(), this.getY(), this.getZ(),
            EXPLOSION_RADIUS,
            Level.ExplosionInteraction.MOB
        );
        this.discard();
    }

    private boolean hasCeiling() {
        BlockPos above = BlockPos.containing(this.getX(), this.getY() + this.getBbHeight() + 0.05, this.getZ());
        return isCeiling(this.level(), above);
    }

    private static boolean isCeiling(LevelReader level, BlockPos pos) {
        return Block.isFaceFull(level.getBlockState(pos).getCollisionShape(level, pos), Direction.DOWN);
    }

    private boolean hasPreyBelow() {
        BlockPos start = this.blockPosition();
        int floor = start.getY() - MAX_DROP;
        for (int i = 1; i <= MAX_DROP; i++) {
            BlockPos pos = start.below(i);
            if (!this.level().getBlockState(pos).getCollisionShape(this.level(), pos).isEmpty()) {
                floor = pos.getY() + 1;
                break;
            }
        }
        if (floor >= this.getY()) {
            return false;
        }

        AABB box = this.getBoundingBox();
        AABB column = new AABB(box.minX, floor, box.minZ, box.maxX, box.minY, box.maxZ);
        return !this.level().getEntitiesOfClass(LivingEntity.class, column, this::isPrey).isEmpty();
    }

    private boolean isPrey(LivingEntity target) {
        if (target == this || !target.isAlive() || target.is(BHTags.AZALEEPER_IGNORES)) {
            return false;
        }
        if (target instanceof Player player) {
            return !player.isCreative() && !player.isSpectator();
        }
        return target instanceof Mob;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData data) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data);
        BlockPos ceiling = findCeiling(level, this.blockPosition());
        if (ceiling != null) {
            this.setPos(this.getX(), ceiling.getY() - HEIGHT, this.getZ());
            this.setNoGravity(true);
        }
        return result;
    }

    private static BlockPos findCeiling(LevelReader level, BlockPos start) {
        for (int i = 0; i <= MAX_SNAP; i++) {
            BlockPos pos = start.above(i);
            if (isCeiling(level, pos)) {
                return pos;
            }
        }
        return null;
    }

    public static boolean checkSpawnRules(EntityType<Azaleeper> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return findCeiling(level, pos) != null;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) { }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void die(DamageSource source) {
        this.setNoGravity(false);
        super.die(source);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == WARN_EVENT) {
            this.warnTicks = WARN_DURATION;
        } else {
            super.handleEntityEvent(id);
        }
    }

    public boolean isFalling() {
        return this.entityData.get(FALLING);
    }

    public int getWarnTicks() {
        return this.warnTicks;
    }

    public int getFallTicks() {
        return this.fallTicks;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Falling", isFalling());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(FALLING, input.getBooleanOr("Falling", false));
    }
}
