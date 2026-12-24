package com.omnicrox.gtaa.common.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

/**
 * GT++'s Sick Blaze (gtPlusPlus.core.entity.monster.EntitySickBlaze), called Infected Zealot in GTNH: a blaze that spits toxin
 * balls in bursts of three and drops slimeballs. Its toxin balls hit exactly like a blaze's fireballs, so they are those, drawn
 * as a slimeball.
 */
public class InfectedZealotEntity extends Monster {

    private float heightOffset = 0.5f;
    private int heightOffsetTicks;

    public InfectedZealotEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    /** a blaze's; GTNH's 1.5 is a 1.7 speed that a blaze's flying never used */
    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.MOVEMENT_SPEED, 0.23).add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(4, new SpitGoal(this));
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1, 0));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        if (!onGround() && getDeltaMovement().y < 0) setDeltaMovement(getDeltaMovement().multiply(1, 0.6, 1));
        if (level().isClientSide)
            for (int i = 0; i < 2; i++) level().addParticle(ParticleTypes.CRIT, getRandomX(0.5), getRandomY(), getRandomZ(0.5), 0, 0, 0);
        super.aiStep();
    }

    /** floats up to a target above it, as a blaze does */
    @Override
    protected void customServerAiStep() {
        if (--heightOffsetTicks <= 0) {
            heightOffsetTicks = 100;
            heightOffset = (float) random.triangle(0.5, 6.891);
        }
        LivingEntity target = getTarget();
        if (target != null && target.getEyeY() > getEyeY() + heightOffset && canAttack(target)) {
            var v = getDeltaMovement();
            setDeltaMovement(v.add(0, (0.3 - v.y) * 0.3, 0));
            hasImpulse = true;
        }
        super.customServerAiStep();
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 8;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BLAZE_DEATH;
    }

    /** GTNH's rhythm: 60 ticks to aim, three toxin balls 6 ticks apart, 100 ticks of rest; touch damage under 2 blocks */
    private static final class SpitGoal extends Goal {

        private final InfectedZealotEntity mob;
        private int step, wait;

        SpitGoal(InfectedZealotEntity mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = mob.getTarget();
            return target != null && target.isAlive() && mob.canAttack(target);
        }

        @Override
        public void start() {
            step = 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = mob.getTarget();
            if (target == null) return;
            if (wait > 0) wait--;
            double distance = mob.distanceTo(target);
            boolean sees = mob.getSensing().hasLineOfSight(target);
            if (distance < 2) {
                if (sees && wait == 0) {
                    wait = 20;
                    mob.doHurtTarget(target);
                }
                mob.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1);
            } else if (distance < 30 && sees) {
                if (wait == 0) {
                    step++;
                    wait = step == 1 ? 60 : step <= 4 ? 6 : 100;
                    if (step > 1 && step <= 4) spit(target, distance);
                    if (step > 4) step = 0;
                }
                mob.getLookControl().setLookAt(target, 10, 10);
            } else mob.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1);
        }

        private void spit(LivingEntity target, double distance) {
            double spread = Math.sqrt(distance) * 0.5;
            var random = mob.getRandom();
            var ball = new SmallFireball(mob.level(), mob, random.triangle(target.getX() - mob.getX(), 2.297 * spread),
                    target.getY(0.5) - mob.getY(0.5), random.triangle(target.getZ() - mob.getZ(), 2.297 * spread));
            ball.setItem(new ItemStack(Items.SLIME_BALL));
            ball.setPos(ball.getX(), mob.getY(0.5) + 0.5, ball.getZ());
            mob.level().addFreshEntity(ball);
            if (!mob.isSilent()) mob.level().levelEvent(null, 1018, mob.blockPosition(), 0);
        }
    }
}
