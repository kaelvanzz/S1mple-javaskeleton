package com.bedrockskeleton.neoforge.mixin;

import com.bedrockskeleton.platform.PlatformConfig;
import com.bedrockskeleton.platform.PlatformInit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {

    private static final float ARROW_SPEED = 3.0f;
    private static final float GRAVITY = 0.05f;

    @Inject(method = "getProjectileAimOffset", at = @At("RETURN"), cancellable = true)
    private void onGetProjectileAimOffset(CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide) return;
        String entityType = getEntityType(self);
        float accuracy = PlatformInit.getConfig().getAccuracy(entityType);
        if (accuracy <= 0f) return;

        float baseOffset = cir.getReturnValue();
        float multiplier = accuracy / 2.0f;
        float newOffset = baseOffset * (1.0f - (multiplier * 0.9f));
        cir.setReturnValue(Math.max(0.0f, newOffset));
    }

    @Inject(method = "performRangedAttack", at = @At("HEAD"), cancellable = true)
    private void onPerformRangedAttack(LivingEntity target, float pullProgress, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide) return;
        String entityType = getEntityType(self);
        float accuracy = PlatformInit.getConfig().getAccuracy(entityType);
        if (accuracy <= 0f) return;

        PlatformConfig config = PlatformInit.getConfig();
        float multiplier = accuracy / 2.0f;

        Vec3 shooterPos = self.position().add(0, self.getEyeHeight() * 0.5, 0);
        Vec3 targetPos = predictTargetPosition(self, target, accuracy);

        double dx = targetPos.x - shooterPos.x;
        double dy = targetPos.y - shooterPos.y;
        double dz = targetPos.z - shooterPos.z;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (dist > 0.1) {
            double targetYaw = Math.toDegrees(Math.atan2(dz, dx)) - 90;
            double horizontalDist = Math.sqrt(dx * dx + dz * dz);
            double targetPitch = Math.toDegrees(Math.atan2(dy, horizontalDist));

            float currentYaw = self.getYRot();
            float currentPitch = self.getXRot();

            float yawDiff = normalizeAngle((float) (targetYaw - currentYaw));
            float pitchDiff = (float) (targetPitch - (-currentPitch));

            float leadStrength = config.predictionStrength * multiplier;

            self.setYRot(self.getYRot() + yawDiff * leadStrength);
            self.setXRot(self.getXRot() + pitchDiff * leadStrength);

            self.yRotO = self.getYRot();
            self.xRotO = self.getXRot();
        }
    }

    private Vec3 predictTargetPosition(LivingEntity shooter, LivingEntity target, float accuracy) {
        Vec3 targetPos = target.position().add(0, target.getEyeHeight() * 0.5, 0);
        Vec3 targetVel = target.getDeltaMovement();

        if (!PlatformInit.getConfig().enableLeadPrediction || accuracy < 0.5f) {
            return targetPos;
        }

        Vec3 shooterPos = shooter.position().add(0, shooter.getEyeHeight() * 0.5, 0);
        double dx = targetPos.x - shooterPos.x;
        double dz = targetPos.z - shooterPos.z;
        double distance = Math.sqrt(dx * dx + dz * dz);

        double timeToHit = distance / ARROW_SPEED;

        double leadStrength = (accuracy / 2.0f) * PlatformInit.getConfig().predictionStrength * 0.5;

        double predictedX = targetPos.x + targetVel.x * timeToHit * leadStrength * 10;
        double predictedY = targetPos.y + targetVel.y * timeToHit * leadStrength * 10;
        double predictedZ = targetPos.z + targetVel.z * timeToHit * leadStrength * 10;

        return new Vec3(predictedX, predictedY, predictedZ);
    }

    private String getEntityType(LivingEntity entity) {
        return entity.getType().getRegistryName() != null ?
            entity.getType().getRegistryName().getPath() : "";
    }

    private float normalizeAngle(float angle) {
        while (angle > 180) angle -= 360;
        while (angle < -180) angle += 360;
        return angle;
    }
}