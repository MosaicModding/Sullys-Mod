package com.mosaicmodding.sullysmod.content.piranha;

import com.mosaicmodding.sullysmod.core.config.SMCommonConfig;
import com.mosaicmodding.sullysmod.registry.SMItems;
import com.mosaicmodding.sullysmod.registry.SMTags;
import com.mosaicmodding.sullysmod.registry.sound.SMSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.AbstractSchoolingFish;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public class PiranhaEntity extends AbstractSchoolingFish implements NeutralMob {
    private static final int UNSEEN_BOAT_MEMORY_TICKS = 60;
    // Only entities below this health fraction will be targeted.
    private static final float BLEEDING_HEALTH_RATIO = 0.75F;
    private static final double ATTACK_LEAP_RANGE_RATIO = 0.75D;
    private static final int ATTACK_LEAP_PATH_STEPS = 6;
    private static final int ATTACK_LEAP_PATH_HEIGHT = 3;
    private static final double MAX_WATER_LEAP_HORIZONTAL_RANGE = 6.0D;
    private static final double MAX_WATER_LEAP_HORIZONTAL_SPEED = 1.0D;
    private static final double WATER_LEAP_VERTICAL_GRAVITY = 0.08D;
    private static final double WATER_LEAP_HORIZONTAL_DRAG = 0.91D;
    private static final int WATER_SEARCH_INTERVAL_TICKS = 20;

    private static final EntityDataAccessor<Integer> DATA_REMAINING_ANGER_TIME = SynchedEntityData.defineId(PiranhaEntity.class, EntityDataSerializers.INT);
    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(5, 10);
    private static final EntityDataAccessor<Boolean> HAS_BOAT_TARGET = SynchedEntityData.defineId(PiranhaEntity.class, EntityDataSerializers.BOOLEAN);
    // This checks the vanilla flopping condition before AbstractFish so we can better set the flopping renderer
    private static final EntityDataAccessor<Boolean> IS_FLOPPING = SynchedEntityData.defineId(PiranhaEntity.class, EntityDataSerializers.BOOLEAN);
    // This just checks if the piranha is intentionally jumping and not flopping. (Mostly used for rotating the fish)
    private static final EntityDataAccessor<Boolean> IS_LEAPING = SynchedEntityData.defineId(PiranhaEntity.class, EntityDataSerializers.BOOLEAN);

    public final AnimationState swimState = new AnimationState();
    public final AnimationState angrySwimState = new AnimationState();
    @Nullable
    private UUID persistentAngerTarget;
    @Nullable
    private Boat boatTarget;
    @Nullable
    private BlockPos waterEscapeTarget;
    private long nextAttackLeapGameTime;
    private int ticksUntilWaterSearch;
    private boolean hasUsedWaterLeap;

    public PiranhaEntity(EntityType<? extends PiranhaEntity> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractFish.createAttributes()
                .add(Attributes.ATTACK_DAMAGE, 2)
                .add(Attributes.MAX_HEALTH, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.70)
                .add(Attributes.FOLLOW_RANGE, 18);
    }

    @Override
    protected void registerGoals() {
        //NOTE: Never call the super method! We don't want the panic goal in AbstractFish
        this.goalSelector.addGoal(1, new PiranhaLeapFromLandGoal(this));
        this.goalSelector.addGoal(1, new PiranhaLeapOutOfWaterGoal(this));
        this.goalSelector.addGoal(0, new PiranhaAttackGoal(this));
        this.goalSelector.addGoal(0, new PiranhaAttackBoatGoal(this));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 8.0F, 1.6D, 1.4D, EntitySelector.NO_SPECTATORS::test));
        this.goalSelector.addGoal(4, new PiranhaSwimGoal(this));
        this.goalSelector.addGoal(5, new FollowFlockLeaderGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                LivingEntity attacker = PiranhaEntity.this.getLastHurtByMob();
                return attacker != null
                        && !PiranhaEntity.this.isExcludedTarget(attacker)
                        && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                LivingEntity attacker = PiranhaEntity.this.getLastHurtByMob();
                return attacker != null
                        && !PiranhaEntity.this.isExcludedTarget(attacker)
                        && super.canContinueToUse();
            }
        });
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true, this::piranhaAngryAtPlayer));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, true, this::isPiranhaAngry));
        this.targetSelector.addGoal(2, new PiranhaTargetBoatGoal(this));
        this.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal<>(this, false));
    }

    public int getMaxSchoolSize() {
        return 4;
    }

    public boolean isPiranhaAngry(LivingEntity target) {
        return !isExcludedTarget(target) && (isAngryAt(target)
                || wasHurtBy(target)
                || isBleeding(target)
                || target.isBaby()
                || target.getType().is(SMTags.Entities.PIRANHA_ALWAYS_ATTACKS));
    }

    public boolean piranhaAngryAtPlayer(LivingEntity target) {
        boolean isSurvivalPlayer = target instanceof Player player && !player.getAbilities().instabuild;
        return !isExcludedTarget(target)
                && (isAngryAt(target) || wasHurtBy(target) || (isSurvivalPlayer && isBleeding(target)));
    }

    private boolean isExcludedTarget(LivingEntity target) {
        return target instanceof PiranhaEntity
                || target.getType().is(SMTags.Entities.IS_LIVING_INORGANIC)
                || target.hasCustomName()
                || (target instanceof Bucketable bucketable && bucketable.fromBucket());
    }

    private boolean wasHurtBy(LivingEntity target) {
        LivingEntity lastHurtByMob = this.getLastHurtByMob();
        return lastHurtByMob != null && lastHurtByMob.is(target);
    }

    private boolean isAllowedTarget(LivingEntity target) {
        return target instanceof Player ? piranhaAngryAtPlayer(target) : isPiranhaAngry(target);
    }

    private boolean isBleeding(LivingEntity target) {
        return target.getHealth() < target.getMaxHealth() * BLEEDING_HEALTH_RATIO;
    }

    private boolean isOutsideFollowRange(Entity target) {
        double followRange = this.getAttributeValue(Attributes.FOLLOW_RANGE);
        return this.distanceToSqr(target) > followRange * followRange;
    }

    private boolean shouldForgetTarget(LivingEntity target) {
        if (isExcludedTarget(target) || isOutsideFollowRange(target)) {
            return true;
        }

        boolean hasOtherTargetReason = isAngryAt(target) || wasHurtBy(target);
        if (!(target instanceof Player)) {
            hasOtherTargetReason |= target.isBaby() || target.getType().is(SMTags.Entities.PIRANHA_ALWAYS_ATTACKS);
        }

        return target.getHealth() > target.getMaxHealth() * BLEEDING_HEALTH_RATIO && !hasOtherTargetReason;
    }

    private void updateLivingTarget() {
        LivingEntity target = super.getTarget();
        if (target != null && shouldForgetTarget(target)) {
            if (isAngryAt(target)) {
                this.stopBeingAngry();
            }
            this.setTarget(null);
        }
    }

    private boolean isNearAttackLeapRange(LivingEntity target) {
        double followRange = this.getAttributeValue(Attributes.FOLLOW_RANGE);
        double leapRange = followRange * ATTACK_LEAP_RANGE_RATIO;
        double distanceToTargetSqr = this.distanceToSqr(target);
        return distanceToTargetSqr >= leapRange * leapRange
                && distanceToTargetSqr <= followRange * followRange;
    }

    private boolean canLeapToWater(BlockPos water) {
        double xDistance = water.getX() + 0.5D - this.getX();
        double zDistance = water.getZ() + 0.5D - this.getZ();
        return xDistance * xDistance + zDistance * zDistance <= MAX_WATER_LEAP_HORIZONTAL_RANGE * MAX_WATER_LEAP_HORIZONTAL_RANGE;
    }

    private boolean canStartAttackLeap(@Nullable LivingEntity target) {
        return target != null
                && target.isAlive()
                && isAllowedTarget(target)
                && isNearAttackLeapRange(target)
                && this.level().getGameTime() >= this.nextAttackLeapGameTime
                && target.getMotionDirection() == target.getDirection()
                && isLeapPathClear(this, target);
    }

    private boolean canContinueAttackLeap(@Nullable LivingEntity target) {
        if (target == null || !target.isAlive() || !isAllowedTarget(target)) {
            return false;
        }

        double verticalMovement = this.getDeltaMovement().y;
        return verticalMovement * verticalMovement >= 0.05D
                || Math.abs(this.getXRot()) >= 15.0F
                || !this.onGround();
    }

    private static boolean isLeapPathClear(PiranhaEntity piranha, LivingEntity target) {
        double xDistance = target.getX() - piranha.getX();
        double zDistance = target.getZ() - piranha.getZ();

        for (int step = 0; step < ATTACK_LEAP_PATH_STEPS; step++) {
            double progress = (double)step / ATTACK_LEAP_PATH_STEPS;
            double x = piranha.getX() + xDistance * progress;
            double z = piranha.getZ() + zDistance * progress;

            for (int height = 1; height <= ATTACK_LEAP_PATH_HEIGHT; height++) {
                if (!piranha.level().getBlockState(BlockPos.containing(x, piranha.getY() + height, z)).canBeReplaced()) {
                    return false;
                }
            }
        }

        return true;
    }

    //TODO consider if we should still separate the leap speed values
    private void startAttackLeap(double closeRangeVerticalSpeed, double normalVerticalSpeed) {
        this.setJumping(true);
        this.setFlopping(false);
        this.setLeaping(true);
        this.setOnGround(false);
        this.startAttackLeapCooldown();

        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }

        double verticalSpeed = this.distanceTo(target) < 5.0D ? closeRangeVerticalSpeed : normalVerticalSpeed;
        this.getLookControl().setLookAt(target, 60.0F, 30.0F);
        Vec3 targetDirection = new Vec3(
                target.getX() - this.getX(),
                target.getY() - this.getY(),
                target.getZ() - this.getZ()
        ).normalize();
        this.setDeltaMovement(this.getDeltaMovement().add(targetDirection.x, verticalSpeed, targetDirection.z));
    }

    private void tickAttackLeap() {
        LivingEntity target = this.getTarget();
        if (target != null) {
            this.getLookControl().setLookAt(target, 60.0F, 30.0F);
            if (this.distanceTo(target) <= 2.0F) {
                this.doHurtTarget(target);
            }
        } else if (this.getXRot() > 0.0F && this.onGround() && this.getDeltaMovement().y != 0.0D) {
            this.setXRot(60.0F);
            this.setTarget(null);
        }
    }

    private void startAttackLeapCooldown() {
        this.nextAttackLeapGameTime = this.level().getGameTime() + (SMCommonConfig.PIRANHA_ATTACK_LEAP_COOLDOWN.get() * 20L);
    }

    private float getYawTowards(double targetX, double targetZ) {
        return (float)(Math.toDegrees(Math.atan2(targetZ - this.getZ(), targetX - this.getX())) - 90.0D);
    }

    //Assures that the fish is facing the target or the jumping direction
    private void updateFacing() {
        Entity target = this.boatTarget == null ? super.getTarget() : this.boatTarget;
        if (this.isLeaping()) {
            Vec3 movement = this.getDeltaMovement();
            float bodyYaw = this.getYRot();
            if (movement.horizontalDistanceSqr() > 1.0E-6D) {
                bodyYaw = (float)(Math.toDegrees(Math.atan2(movement.z, movement.x)) - 90.0D);
                bodyYaw = Mth.rotLerp(0.65F, this.getYRot(), bodyYaw);
                this.setYRot(bodyYaw);
                this.setYBodyRot(bodyYaw);
            }

            float headYaw = target == null ? bodyYaw : this.getYawTowards(target.getX(), target.getZ());
            this.setYHeadRot(Mth.rotLerp(0.8F, this.getYHeadRot(), headYaw));
            if (movement.lengthSqr() > 1.0E-6D) {
                double horizontalDistance = movement.horizontalDistance();
                double directionRatio = Mth.clamp(horizontalDistance / movement.length(), 0.0D, 1.0D);
                float pitch = (float)(Math.signum(-movement.y) * Math.acos(directionRatio) * (180.0D / Math.PI));
                this.setXRot(pitch);
            }
        } else if (target != null) {
            float targetYaw = this.getYawTowards(target.getX(), target.getZ());
            float bodyYaw = Mth.rotLerp(0.65F, this.getYRot(), targetYaw);
            this.setYRot(bodyYaw);
            this.setYBodyRot(bodyYaw);
            this.setYHeadRot(Mth.rotLerp(0.8F, this.getYHeadRot(), targetYaw));
        }

        if (!this.isLeaping() && this.onGround() && !this.isInWater()) {
            this.setXRot(Mth.rotLerp(0.2F, this.getXRot(), 0.0F));
        }
    }

    public static boolean checkPiranhaSpawnRules(EntityType<? extends WaterAnimal> entityType, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return WaterAnimal.checkSurfaceWaterAnimalSpawnRules(entityType, level, spawnType, pos, random);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_REMAINING_ANGER_TIME, 0);
        builder.define(HAS_BOAT_TARGET, false);
        builder.define(IS_FLOPPING, false);
        builder.define(IS_LEAPING, false);
    }

    public boolean isFlopping() {
        return this.getEntityData().get(IS_FLOPPING);
    }

    private void setFlopping(boolean flopping) {
        this.getEntityData().set(IS_FLOPPING, flopping);
    }

    public boolean isLeaping() {
        return this.getEntityData().get(IS_LEAPING);
    }

    private void setLeaping(boolean leaping) {
        this.getEntityData().set(IS_LEAPING, leaping);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.addPersistentAngerSaveData(tag);
        tag.putBoolean("hasBoatTarget", this.hasBoatTarget());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.readPersistentAngerSaveData(this.level(), tag);
        this.setHasBoatTarget(tag.getBoolean("hasBoatTarget"));
    }

    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            boolean angryFlag = this.getRemainingPersistentAngerTime() > 0 || this.hasBoatTarget();
            this.swimState.animateWhen(this.isInWater() && !angryFlag, this.tickCount);
            this.angrySwimState.animateWhen(this.isInWater() && angryFlag, this.tickCount);
        }
    }

    @Nullable
    public BlockPos findWater() {
        BlockPos origin = this.blockPosition();
        BlockPos closestWater = null;
        double closestDistanceSqr = Double.MAX_VALUE;

        for (int xOffset = -20; xOffset <= 20; xOffset++) {
            for (int zOffset = -20; zOffset <= 20; zOffset++) {
                for (int yOffset = 0; yOffset >= -5; yOffset--) {
                    BlockPos candidate = origin.offset(xOffset, yOffset, zOffset);
                    FluidState candidateFluid = this.level().getFluidState(candidate);
                    if (!candidateFluid.is(Fluids.WATER)
                            || this.level().getFluidState(candidate.above()).is(Fluids.WATER)) {
                        continue;
                    }

                    double xDistance = candidate.getX() + 0.5D - this.getX();
                    double yDistance = candidate.getY() + 0.5D - this.getY();
                    double zDistance = candidate.getZ() + 0.5D - this.getZ();
                    double distanceSqr = xDistance * xDistance + yDistance * yDistance + zDistance * zDistance;
                    if (distanceSqr < closestDistanceSqr) {
                        closestDistanceSqr = distanceSqr;
                        closestWater = candidate;
                    }
                }
            }
        }

        return closestWater;
    }

    // This was copied from somewhere but idr where
    public void leapTowardsWater(BlockPos blockPos) {
        double targetX = blockPos.getX() + 0.5D;
        double targetY = blockPos.getY() + 0.5D;
        double targetZ = blockPos.getZ() + 0.5D;
        this.getLookControl().setLookAt(targetX, targetY, targetZ);

        double xDistance = targetX - this.getX();
        double yDistance = targetY - this.getY();
        double zDistance = targetZ - this.getZ();
        double horizontalDistance = Math.sqrt(xDistance * xDistance + zDistance * zDistance);
        if (horizontalDistance > 1.0E-4D) {
            double verticalSpeed = Mth.clamp(0.32D + horizontalDistance * 0.03D, 0.32D, 0.5D);
            double discriminant = verticalSpeed * verticalSpeed - 2.0D * WATER_LEAP_VERTICAL_GRAVITY * yDistance;
            double flightTicks = (verticalSpeed + Math.sqrt(Math.max(discriminant, 0.0D))) / WATER_LEAP_VERTICAL_GRAVITY;
            double horizontalTravelFactor = (1.0D - Math.pow(WATER_LEAP_HORIZONTAL_DRAG, flightTicks)) / (1.0D - WATER_LEAP_HORIZONTAL_DRAG);
            double horizontalSpeed = Mth.clamp(horizontalDistance / horizontalTravelFactor, 0.0D, MAX_WATER_LEAP_HORIZONTAL_SPEED);
            this.setDeltaMovement(xDistance / horizontalDistance * horizontalSpeed, verticalSpeed, zDistance / horizontalDistance * horizontalSpeed);
        } else {
            this.setDeltaMovement(this.getDeltaMovement().x, 0.18D, this.getDeltaMovement().z);
        }
        this.setOnGround(false);
        this.setFlopping(false);
        this.setLeaping(true);
        this.hasUsedWaterLeap = true;
        this.playSound(this.getFlopSound(), this.getSoundVolume(), this.getVoicePitch());
    }

    @Override
    public void aiStep() {
        boolean onLand = !this.isInWater() && this.onGround() && this.verticalCollision;
        boolean needsWater = this.getHealth() < (this.getMaxHealth() / 2) || this.getAirSupply() < (this.getMaxAirSupply() / 2);
        if (this.isInWater()) {
            this.waterEscapeTarget = null;
            this.ticksUntilWaterSearch = 0;
            this.hasUsedWaterLeap = false;
            this.setLeaping(false);
        } else if (this.waterEscapeTarget != null && !this.level().getFluidState(this.waterEscapeTarget).is(Fluids.WATER)) {
            this.waterEscapeTarget = null;
        }
        if (this.onGround()) {
            this.setLeaping(false);
        }

        if (!this.hasUsedWaterLeap && onLand && needsWater && this.waterEscapeTarget == null && this.ticksUntilWaterSearch == 0) {
            this.waterEscapeTarget = this.findWater();
            this.ticksUntilWaterSearch = WATER_SEARCH_INTERVAL_TICKS;
        }
        if (this.ticksUntilWaterSearch > 0) {
            this.ticksUntilWaterSearch--;
        }
        BlockPos water = !this.hasUsedWaterLeap && onLand && needsWater && this.waterEscapeTarget != null && this.canLeapToWater(this.waterEscapeTarget)
                ? this.waterEscapeTarget
                : null;

        if (!this.level().isClientSide) {
            this.updateLivingTarget();
            if (this.isInWater() || water != null) {
                this.setFlopping(false);
            } else if (onLand) {
                this.setFlopping(true);
            }
        }
        if (water != null) {
            this.leapTowardsWater(water);
        }

        super.aiStep();
        this.updateFacing();

        if (!this.level().isClientSide()) {
            this.updatePersistentAnger((ServerLevel)this.level(), true);
            this.setHasBoatTarget(this.getBoatTarget() != null);
        }
    }

    @Override
    protected SoundEvent getFlopSound() {
        return SMSoundEvents.PIRANHA_FLOP.get();
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SMSoundEvents.PIRANHA_HURT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SMSoundEvents.PIRANHA_DEATH.get();
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(SMItems.PIRANHA_BUCKET.get());
    }

    public int getRemainingPersistentAngerTime() {
        return this.entityData.get(DATA_REMAINING_ANGER_TIME);
    }

    public void setRemainingPersistentAngerTime(int angerTime) {
        this.entityData.set(DATA_REMAINING_ANGER_TIME, angerTime);
    }

    public boolean hasBoatTarget() {
        return this.entityData.get(HAS_BOAT_TARGET);
    }

    public void setHasBoatTarget(boolean hasBoatTarget) {
        this.entityData.set(HAS_BOAT_TARGET, hasBoatTarget);
    }

    @Nullable
    public UUID getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }

    public void setPersistentAngerTarget(@Nullable UUID targetId) {
        this.persistentAngerTarget = targetId;
    }

    public void startPersistentAngerTimer() {
        this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
    }

    @Nullable
    @Override
    public LivingEntity getTarget() {
        return this.boatTarget == null ? super.getTarget() : null;
    }

    @Nullable
    public Boat getBoatTarget() {
        return this.boatTarget;
    }

    public void setBoatTarget(@Nullable Boat boatTarget) {
        this.boatTarget = boatTarget;
    }

    static class PiranhaSwimGoal extends RandomSwimmingGoal {
        private final PiranhaEntity piranha;

        public PiranhaSwimGoal(PiranhaEntity piranha) {
            super(piranha, 1.0D, 40);
            this.piranha = piranha;
        }

        @Override
        public boolean canUse() {
            return this.piranha.canRandomSwim() && super.canUse();
        }
    }

    static class PiranhaAttackGoal extends MeleeAttackGoal {
        private final PiranhaEntity piranha;

        PiranhaAttackGoal(PiranhaEntity piranha) {
            super(piranha, 1.5F, true);
            this.piranha = piranha;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.piranha.getTarget();
            return target != null
                    && this.piranha.isAllowedTarget(target)
                    && super.canUse()
                    && this.piranha.isInWater()
                    && target.isInWater();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.piranha.getTarget();
            return target != null
                    && this.piranha.isAllowedTarget(target)
                    && super.canContinueToUse()
                    && this.piranha.isInWater()
                    && target.isInWater();
        }
    }

    static class PiranhaTargetBoatGoal extends Goal {
        private final PiranhaEntity piranha;
        private final int targetScanIntervalTicks;
        @Nullable
        private Boat boatTarget;
        private int unseenLineOfSightTicks;

        public PiranhaTargetBoatGoal(PiranhaEntity piranha) {
            this.piranha = piranha;
            this.targetScanIntervalTicks = reducedTickDelay(10);
            this.setFlags(EnumSet.of(Goal.Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (this.piranha.getTarget() != null
                    && this.targetScanIntervalTicks > 0
                    && this.piranha.getRandom().nextInt(this.targetScanIntervalTicks) != 0) {
                return false;
            }
            this.findTarget();
            return this.boatTarget != null;
        }

        @Override
        public boolean canContinueToUse() {
            Boat boat = this.piranha.getBoatTarget();
            if (boat == null) {
                boat = this.boatTarget;
            }
            if (boat == null || boat.isRemoved() || boat.isInvulnerable() || !boat.isInWater()) {
                return false;
            }

            double followDistance = this.getFollowDistance();
            if (this.piranha.distanceToSqr(boat) > followDistance * followDistance) {
                return false;
            }
            if (this.piranha.getSensing().hasLineOfSight(boat)) {
                this.unseenLineOfSightTicks = 0;
            } else if (++this.unseenLineOfSightTicks > reducedTickDelay(UNSEEN_BOAT_MEMORY_TICKS)) {
                return false;
            }

            this.piranha.setBoatTarget(boat);
            return true;
        }

        private AABB getTargetSearchArea(double searchDistance) {
            return this.piranha.getBoundingBox().inflate(searchDistance, 4.0D, searchDistance);
        }

        private void findTarget() {
            List<Boat> nearbyBoats = this.piranha.level().getEntitiesOfClass(
                    Boat.class,
                    this.getTargetSearchArea(this.getFollowDistance()),
                    boat -> true
            );
            this.boatTarget = this.getNearestBoat(
                    nearbyBoats,
                    this.piranha.getX(),
                    this.piranha.getEyeY(),
                    this.piranha.getZ()
            );
        }

        @Nullable
        private Boat getNearestBoat(List<Boat> boats, double originX, double originY, double originZ) {
            double nearestDistanceSqr = Double.MAX_VALUE;
            Boat nearestBoat = null;

            for (Boat boat : boats) {
                double distanceSqr = boat.distanceToSqr(originX, originY, originZ);
                if (boat.isInWater() && distanceSqr < nearestDistanceSqr) {
                    nearestDistanceSqr = distanceSqr;
                    nearestBoat = boat;
                }
            }

            return nearestBoat;
        }

        protected double getFollowDistance() {
            return this.piranha.getAttributeValue(Attributes.FOLLOW_RANGE);
        }

        @Override
        public void start() {
            this.piranha.setBoatTarget(this.boatTarget);
            this.unseenLineOfSightTicks = 0;
        }

        @Override
        public void stop() {
            this.piranha.setBoatTarget(null);
            this.boatTarget = null;
        }
    }

    static class PiranhaAttackBoatGoal extends Goal {
        private final PiranhaEntity piranha;
        private final double speedModifier;
        private Path path;
        private double lastPathTargetX;
        private double lastPathTargetY;
        private double lastPathTargetZ;
        private boolean hasRecordedPathTarget;
        private int ticksUntilNextPathRecalculation;
        private int ticksUntilNextAttack;
        private long lastCanUseCheckGameTime;

        public PiranhaAttackBoatGoal(PiranhaEntity piranha) {
            this.piranha = piranha;
            this.speedModifier = 1.5F;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            long gameTime = this.piranha.level().getGameTime();
            Boat boatTarget = this.piranha.getBoatTarget();
            if (gameTime - this.lastCanUseCheckGameTime < 20L) return false;
            this.lastCanUseCheckGameTime = gameTime;

            if (boatTarget == null || !boatTarget.isAlive() || !boatTarget.isInWater()) return false;
            this.path = this.piranha.getNavigation().createPath(boatTarget, 0);
            if (this.path != null) {
                return true;
            } else {
                return this.getAttackReachSqr(boatTarget) >= this.piranha.distanceToSqr(boatTarget.getX(), boatTarget.getY(), boatTarget.getZ());
            }
        }

        @Override
        public boolean canContinueToUse() {
            Boat boat = this.piranha.getBoatTarget();
            if (boat == null || !boat.isAlive()) return false;

            return this.piranha.isWithinRestriction(boat.blockPosition());
        }

        @Override
        public void start() {
            if (this.path != null) {
                this.piranha.getNavigation().moveTo(this.path, this.speedModifier);
            }
            this.piranha.setAggressive(true);
            this.ticksUntilNextPathRecalculation = 0;
            this.ticksUntilNextAttack = 0;
        }

        @Override
        public void stop() {
            this.piranha.setTarget(null);
            this.piranha.setAggressive(false);
            this.piranha.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Boat boatTarget = this.piranha.getBoatTarget();
            if (boatTarget != null) {
                this.piranha.getLookControl().setLookAt(boatTarget, 30.0F, 30.0F);
                double distanceToBoatSqr = this.piranha.distanceToSqr(boatTarget.position());
                this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);
                if (this.shouldRecalculatePath(boatTarget)) {
                    this.lastPathTargetX = boatTarget.getX();
                    this.lastPathTargetY = boatTarget.getY();
                    this.lastPathTargetZ = boatTarget.getZ();
                    this.hasRecordedPathTarget = true;
                    this.ticksUntilNextPathRecalculation = 4 + this.piranha.getRandom().nextInt(7);
                    if (distanceToBoatSqr > 1024.0D) {
                        this.ticksUntilNextPathRecalculation += 10;
                    } else if (distanceToBoatSqr > 256.0D) {
                        this.ticksUntilNextPathRecalculation += 5;
                    }

                    if (!this.piranha.getNavigation().moveTo(boatTarget, this.speedModifier)) {
                        this.ticksUntilNextPathRecalculation += 15;
                    }

                    this.ticksUntilNextPathRecalculation = this.adjustedTickDelay(this.ticksUntilNextPathRecalculation);
                }

                this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);
                this.checkAndPerformAttack(boatTarget, distanceToBoatSqr);
            }
        }

        private boolean shouldRecalculatePath(Boat boat) {
            return this.piranha.getSensing().hasLineOfSight(boat)
                    && this.ticksUntilNextPathRecalculation <= 0
                    && (!this.hasRecordedPathTarget
                    || boat.distanceToSqr(this.lastPathTargetX, this.lastPathTargetY, this.lastPathTargetZ) >= 1.0D
                    || this.piranha.getRandom().nextFloat() < 0.05F);
        }

        private void checkAndPerformAttack(Boat enemyBoat, double distanceToEnemySqr) {
            if (distanceToEnemySqr <= this.getAttackReachSqr(enemyBoat) && this.ticksUntilNextAttack <= 0) {
                this.resetAttackCooldown();
                float damage = (float)this.piranha.getAttributeValue(Attributes.ATTACK_DAMAGE);
                enemyBoat.hurt(this.piranha.damageSources().mobAttack(this.piranha), damage * 1.3F);
            }
        }

        private void resetAttackCooldown() {
            this.ticksUntilNextAttack = this.adjustedTickDelay(20);
        }

        private double getAttackReachSqr(Boat targetBoat) {
            return this.piranha.getBbWidth() * 2.0F * this.piranha.getBbWidth() * 2.0F + targetBoat.getBbWidth();
        }
    }

    static class PiranhaLeapFromLandGoal extends JumpGoal {
        private final PiranhaEntity piranha;

        PiranhaLeapFromLandGoal(PiranhaEntity piranha) {
            this.piranha = piranha;
        }

        @Override
        public boolean canUse() {
            if (this.piranha.getRandom().nextInt(4) != 0
                    || this.piranha.getHealth() < this.piranha.getMaxHealth() / 2
                    || this.piranha.getAirSupply() < this.piranha.getMaxAirSupply() / 2
                    || this.piranha.getBlockStateOn().getFluidState().is(Fluids.WATER)
                    || this.piranha.getBlockStateOn().isAir()) {
                return false;
            }

            return this.piranha.canStartAttackLeap(this.piranha.getTarget());
        }

        @Override
        public boolean canContinueToUse() {
            return this.piranha.canContinueAttackLeap(this.piranha.getTarget())
                    && !this.piranha.getBlockStateOn().getFluidState().is(Fluids.WATER)
                    && !this.piranha.getBlockStateOn().isAir();
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }

        @Override
        public void start() {
            this.piranha.startAttackLeap(0.2D, 0.3D);
        }

        @Override
        public void stop() {
            this.piranha.setJumping(false);
        }

        @Override
        public void tick() {
            this.piranha.tickAttackLeap();
        }
    }

    static class PiranhaLeapOutOfWaterGoal extends JumpGoal {
        private final PiranhaEntity piranha;

        PiranhaLeapOutOfWaterGoal(PiranhaEntity piranha) {
            this.piranha = piranha;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.piranha.getTarget();
            return this.piranha.level().getFluidState(this.piranha.getOnPos().above()).is(Fluids.WATER)
                    && this.piranha.isInWater()
                    && target != null
                    && !target.isInWater()
                    && this.piranha.canStartAttackLeap(target);
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.piranha.getTarget();
            return this.piranha.canContinueAttackLeap(target) && this.piranha.isInWater() && !target.isInWater();
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }

        @Override
        public void start() {
            this.piranha.startAttackLeap(0.4D, 0.5D);
            this.piranha.getNavigation().stop();
        }

        @Override
        public void stop() {
            this.piranha.setJumping(false);
        }

        @Override
        public void tick() {
            this.piranha.tickAttackLeap();
        }
    }
}