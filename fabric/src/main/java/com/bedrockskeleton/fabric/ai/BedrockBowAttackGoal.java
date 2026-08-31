package com.bedrockskeleton.fabric.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Items;

import java.util.EnumSet;

/**
 * Bedrock-style ranged goal for skeletons.
 *
 * <p>Difference from vanilla {@code RangedBowAttackGoal}: no circle-strafing.
 * The skeleton keeps line of sight and either holds its ground (when the target
 * is already within range and visible) or walks straight toward it, then shoots
 * with the same bow-charge cadence as vanilla. The actual arrow spread is still
 * controlled by {@code MixinSkeleton} (the accuracy toggle), so this goal only
 * changes the <em>movement / aiming</em> behaviour.</p>
 *
 * <p>Installed at a higher priority than the vanilla bow goal, so it claims the
 * MOVE/LOOK control flags and the vanilla strafing goal is suppressed without
 * ever being removed (toggling off simply drops this goal and vanilla resumes).</p>
 */
public class BedrockBowAttackGoal extends Goal {
    private final AbstractSkeleton mob;
    private final double speedModifier;
    private final int attackIntervalMin;
    private final float attackRadiusSqr;

    private int attackTime = -1;
    private int seeTime;

    public BedrockBowAttackGoal(AbstractSkeleton mob, double speedModifier, int attackIntervalMin, float attackRadius) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.attackIntervalMin = attackIntervalMin;
        this.attackRadiusSqr = attackRadius * attackRadius;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private boolean isHoldingBow() {
        return this.mob.isHolding(Items.BOW);
    }

    @Override
    public boolean canUse() {
        return this.mob.getTarget() != null && this.isHoldingBow();
    }

    @Override
    public boolean canContinueToUse() {
        return (this.canUse() || !this.mob.getNavigation().isDone()) && this.isHoldingBow();
    }

    @Override
    public void start() {
        super.start();
        this.mob.setAggressive(true);
    }

    @Override
    public void stop() {
        super.stop();
        this.mob.setAggressive(false);
        this.seeTime = 0;
        this.attackTime = -1;
        this.mob.stopUsingItem();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }

        double distSqr = this.mob.distanceToSqr(target);
        boolean canSee = this.mob.getSensing().hasLineOfSight(target);
        boolean hadSee = this.seeTime > 0;
        if (canSee != hadSee) {
            this.seeTime = 0;
        }
        if (canSee) {
            this.seeTime++;
        } else {
            this.seeTime--;
        }

        // Bedrock-style movement: stand and shoot once in range + visible, otherwise walk
        // straight toward the target. No strafing / circling.
        boolean inRange = distSqr <= (double) this.attackRadiusSqr && this.seeTime >= 20;
        if (inRange) {
            this.mob.getNavigation().stop();
        } else {
            this.mob.getNavigation().moveTo(target, this.speedModifier);
        }

        // Keep the head locked on the target for a steady shot.
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);

        if (this.mob.isUsingItem()) {
            if (!canSee && this.seeTime < -60) {
                this.mob.stopUsingItem();
            } else if (canSee) {
                int ticksUsing = this.mob.getTicksUsingItem();
                if (ticksUsing >= 20) {
                    this.mob.stopUsingItem();
                    this.mob.performRangedAttack(target, BowItem.getPowerForTime(ticksUsing));
                    this.attackTime = this.attackIntervalMin;
                }
            }
        } else if (--this.attackTime <= 0 && this.seeTime >= -60) {
            this.mob.startUsingItem(ProjectileUtil.getWeaponHoldingHand(this.mob, Items.BOW));
        }
    }
}
