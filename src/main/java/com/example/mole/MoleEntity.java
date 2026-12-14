package com.example.mole;

import java.util.EnumSet;

import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class MoleEntity extends HostileEntity {
    private static final TrackedData<Boolean> BURROWED =
            DataTracker.registerData(MoleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    /** Ticks que el topo se queda en la superficie despues de saltar. */
    public int leapCooldown = 0;

    public MoleEntity(EntityType<? extends MoleEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createMoleAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 14.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(BURROWED, true);
    }

    public boolean isBurrowed() {
        return this.dataTracker.get(BURROWED);
    }

    public void setBurrowed(boolean value) {
        this.dataTracker.set(BURROWED, value);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new LeapGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.1, false) {
            @Override
            public boolean canStart() {
                return !isBurrowed() && super.canStart();
            }

            @Override
            public boolean shouldContinue() {
                return !isBurrowed() && super.shouldContinue();
            }
        });
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.6));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(6, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();

        if (this.getWorld().isClient) {
            // Rastro de tierra para delatar al topo escondido
            if (isBurrowed() && this.age % 5 == 0) {
                BlockState below = this.getWorld().getBlockState(this.getBlockPos().down());
                if (!below.isAir()) {
                    this.getWorld().addParticle(
                            new BlockStateParticleEffect(ParticleTypes.BLOCK, below),
                            this.getX() + (this.random.nextDouble() - 0.5) * 0.6,
                            this.getY() + 0.1,
                            this.getZ() + (this.random.nextDouble() - 0.5) * 0.6,
                            0.0, 0.1, 0.0);
                }
            }
            return;
        }

        if (this.leapCooldown > 0) {
            this.leapCooldown--;
        } else if (!isBurrowed() && this.isOnGround() && canBurrowHere()) {
            setBurrowed(true);
            this.playSound(SoundEvents.BLOCK_GRAVEL_PLACE, 1.0f, 0.8f);
        }
    }

    private boolean canBurrowHere() {
        BlockState below = this.getWorld().getBlockState(this.getBlockPos().down());
        return below.isIn(BlockTags.DIRT) || below.isIn(BlockTags.SAND);
    }

    /** Bajo tierra es inmune a todo (salvo vacio / creativo). */
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (isBurrowed() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        return super.damage(source, amount);
    }

    public void leapAt(LivingEntity target) {
        setBurrowed(false);
        this.leapCooldown = 80;
        this.playSound(SoundEvents.BLOCK_GRAVEL_BREAK, 1.2f, 0.7f);
        Vec3d dir = new Vec3d(target.getX() - this.getX(), 0, target.getZ() - this.getZ()).normalize();
        this.setVelocity(dir.x * 0.8, 0.55, dir.z * 0.8);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("Burrowed", isBurrowed());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Burrowed")) {
            setBurrowed(nbt.getBoolean("Burrowed"));
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_RABBIT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_RABBIT_DEATH;
    }

    /** Se acerca escondido y, estando cerca, salta sobre el jugador. */
    static class LeapGoal extends Goal {
        private final MoleEntity mole;
        private int leapTicks = 0;
        private int repath = 0;

        LeapGoal(MoleEntity mole) {
            this.mole = mole;
            this.setControls(EnumSet.of(Control.MOVE, Control.JUMP));
        }

        @Override
        public boolean canStart() {
            LivingEntity t = mole.getTarget();
            return t != null && t.isAlive() && mole.isBurrowed();
        }

        @Override
        public boolean shouldContinue() {
            if (leapTicks > 0) return true;
            LivingEntity t = mole.getTarget();
            return t != null && t.isAlive() && mole.isBurrowed();
        }

        @Override
        public void stop() {
            leapTicks = 0;
            mole.getNavigation().stop();
        }

        @Override
        public boolean shouldRunEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = mole.getTarget();
            if (t == null) {
                leapTicks = 0;
                return;
            }

            if (leapTicks > 0) {
                leapTicks--;
                if (mole.getBoundingBox().expand(0.4).intersects(t.getBoundingBox())) {
                    mole.tryAttack(t);
                    leapTicks = 0;
                }
                return;
            }

            mole.getLookControl().lookAt(t, 30.0f, 30.0f);
            double distSq = mole.squaredDistanceTo(t);
            if (distSq <= 16.0 && mole.isOnGround() && mole.canSee(t)) {
                mole.leapAt(t);
                leapTicks = 25;
            } else if (--repath <= 0) {
                repath = 10;
                mole.getNavigation().startMovingTo(t, 1.0);
            }
        }
    }
}
