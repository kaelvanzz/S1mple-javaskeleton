package com.bedrockskeleton.neoforge.mixin;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Skeleton.class)
public abstract class MixinSkeleton {

    @Unique
    private int bedrockSkeleton$attackTick = 0;

    @Inject(method = "performRangedAttack", at = @At("HEAD"), cancellable = true)
    private void onPerformRangedAttack(LivingEntity target, float pullProgress, CallbackInfo ci) {
        Skeleton self = (Skeleton) (Object) this;
        if (self.level().isClientSide()) return;

        String entityType = getEntityType(self);
        AccuracyConfig config = BedrockSkeletonCore.getConfig();
        float accuracy = config.getAccuracy(entityType);
        if (accuracy <= 0f) return;

        Level level = self.level();
        Vec3 shooterPos = self.getEyePosition();
        Vec3 targetEyePos = target.getEyePosition();

        Vec3 targetVel = getTargetVelocity(target);
        if (targetVel == null || targetVel.equals(Vec3.ZERO)) {
            targetVel = target.getDeltaMovement();
        }

        double dist = shooterPos.distanceTo(targetEyePos);
        if (dist < 0.1) return;

        float arrowSpeed = 3.0f * pullProgress;
        if (arrowSpeed < 0.1f) arrowSpeed = 3.0f;

        Vec3 predicted = predictTargetPosition(targetEyePos, targetVel, shooterPos, arrowSpeed, accuracy, config);

        Vec3 direction = predicted.subtract(shooterPos);
        double len = direction.length();
        if (len < 0.001) return;
        direction = direction.normalize();

        double horiz = Math.hypot(direction.x, direction.z);
        if (horiz < 0.001) return;

        double flightTime = horiz / arrowSpeed;
        if (flightTime <= 0) flightTime = dist / arrowSpeed;

        double naturalDrop = 0.5 * BedrockSkeletonCore.ARROW_GRAVITY * flightTime * flightTime;
        double heightDiff = predicted.y - shooterPos.y;
        double totalDrop = heightDiff + naturalDrop;

        direction = new Vec3(direction.x, direction.y + totalDrop / (dist > 0 ? dist : 1), direction.z).normalize();

        double vx = direction.x * arrowSpeed;
        double vy = direction.y * arrowSpeed;
        double vz = direction.z * arrowSpeed;

        double targetPitch = Math.asin(Math.max(-1, Math.min(1, -direction.y))) * (180 / Math.PI);
        double targetYaw = Math.atan2(direction.x, direction.z) * (180 / Math.PI);

        float currentPitch = self.getXRot();
        float currentYaw = self.getYHeadRot();

        float newPitch = (float) (-targetPitch * 0.5 * accuracy + currentPitch * (1 - 0.5 * accuracy));
        float newYaw = (float) (currentYaw + (targetYaw - currentYaw) * 0.5 * accuracy);

        self.setXRot(Math.max(0f, Math.min(360f, newPitch)));
        self.setYHeadRot(Math.max(0f, Math.min(360f, newYaw)));
        self.setYRot(newYaw);

        spawnArrowWithVelocity(level, shooterPos, direction, arrowSpeed, self, target);

        if (config.showDebugMessages && level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIT,
                    shooterPos.x, shooterPos.y, shooterPos.z,
                    3, 0.1, 0.1, 0.1, 0.01);
        }

        ci.cancel();
    }

    @Unique
    private Vec3 predictTargetPosition(Vec3 targetPos, Vec3 targetVel,
                                       Vec3 shooterPos, float arrowSpeed,
                                       float accuracy, AccuracyConfig config) {
        if (!config.enableLeadPrediction || accuracy < 0.1f) return targetPos;

        double dx = targetPos.x - shooterPos.x;
        double dz = targetPos.z - shooterPos.z;
        double horizDist = Math.hypot(dx, dz);
        if (horizDist < 0.1) return targetPos;

        double flightTime = horizDist / arrowSpeed;
        flightTime = Math.max(0.1, Math.min(flightTime, 15.0));

        double leadScale = accuracy * config.predictionStrength;
        if (leadScale > 2.5f) leadScale = 2.5f;

        double predictedX = targetPos.x + targetVel.x * flightTime * leadScale;
        double predictedY = targetPos.y + targetVel.y * flightTime * leadScale;
        double predictedZ = targetPos.z + targetVel.z * flightTime * leadScale;

        if (targetVel.y > 0.15) {
            double jumpTime = 2.0 * targetVel.y / 0.08;
            if (jumpTime > 0 && jumpTime < flightTime * 2.0) {
                double extraHeight = 0.5 * jumpTime * targetVel.y;
                predictedY += extraHeight * Math.min(leadScale, 1.5);
            }
        }

        return new Vec3(predictedX, predictedY, predictedZ);
    }

    @Unique
    private void spawnArrowWithVelocity(Level level, Vec3 pos, Vec3 direction,
                                        float speed, Skeleton shooter, LivingEntity target) {
        Arrow arrow = new Arrow(net.minecraft.world.entity.EntityType.ARROW, level);
        arrow.setOwner(shooter);
        arrow.setPos(pos.x, pos.y, pos.z);
        arrow.setDeltaMovement(direction.scale(speed));
        arrow.setBaseDamage(2.0);
        level.addFreshEntity(arrow);
    }

    @Unique
    private static Vec3 getTargetVelocity(LivingEntity target) {
        return target.getDeltaMovement();
    }

    private static String getEntityType(Skeleton skeleton) {
        var key = BuiltInRegistries.ENTITY_TYPE.getKey(skeleton.getType());
        return key != null ? key.getPath() : "skeleton";
    }
}
