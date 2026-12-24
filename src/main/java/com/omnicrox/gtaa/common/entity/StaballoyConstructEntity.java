package com.omnicrox.gtaa.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;

/**
 * GT++'s Staballoy Construct (gtPlusPlus.core.entity.monster.EntityStaballoyConstruct): an iron golem with 500 health that no
 * fire, water or blow moves. Like an iron golem it hunts monsters and leaves players alone until one hits it; nobody builds or
 * owns it, and it despawns. GTNH's speed of 0.5 is twice an iron golem's.
 */
public class StaballoyConstructEntity extends IronGolem {

    public StaballoyConstructEntity(EntityType<? extends IronGolem> type, Level level) {
        super(type, level);
        xpReward = 250;
    }

    public static AttributeSupplier.Builder attributes() {
        return IronGolem.createAttributes().add(Attributes.MAX_HEALTH, 500).add(Attributes.MOVEMENT_SPEED, 0.5);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Creeper.class, 5, false, false, null)); // iron golems spare creepers
    }

    @Override
    public boolean canAttackType(EntityType<?> type) {
        return type != getType();
    }

    @Override
    public boolean isPlayerCreated() {
        return false;
    }

    @Override
    public void setPlayerCreated(boolean playerCreated) {}

    @Override
    public boolean removeWhenFarAway(double distance) {
        return true;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void knockback(double strength, double x, double z) {}
}
