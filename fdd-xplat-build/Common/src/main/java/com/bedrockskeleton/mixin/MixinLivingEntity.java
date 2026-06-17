package com.bedrockskeleton.mixin;

import com.bedrockskeleton.Common;
import com.bedrockskeleton.platform.PlatformConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class MixinLivingEntity {

    private static final float ARROW_SPEED = 3.0f;

    @Inject(method = "getProjectileAimOffset", at = @At("RETURN"), cancellable = true)
    private void onGetProjectileAimOffset(CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide) return;
        float accuracy = Common.getConfig().getAccuracy(getEntityType(self));
        if (accuracy <= 0f) return;

        float baseOffset = cir.getReturnValue();
        float newOffset = baseOffset * (1.0f - (accuracy / 2.0f) * 0.9f);
        cir.setReturnValue(Math.max(0.0f, newOffset));
    }

    @Inject(method = "performRangedAttack", at = @At("HEAD"), cancellable = true)
    private void onPerformRangedAttack(LivingEntity target, float pullProgress, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide) return;

        PlatformConfig config = Common.getConfig();
        float accuracy = config.getAccuracy(getEntityType(self));
        if (accuracy <= 0f) return;

        float multiplier = accuracy / 2.0f;
        float leadStrength = config.predictionStrength * multiplier;

        Vec3 targetPos = predictTargetPosition(self, target, accuracy, config);
        double shooterEyeY = self.getY() + self.getEyeHeight();

        double dx = targetPos.x - self.getX();
        double dy = targetPos.y - shooterEyeY;
        double dz = targetPos.z - self.getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (dist > 0.1) {
            double targetYaw = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
            double horizontalDist = Math.sqrt(dx * dx + dz * dz);
            double targetPitch = Math.toDegrees(Math.atan2(dy, horizontalDist));

            float yawDiff = normalizeAngle((float) (targetYaw - self.getYRot()));
            float pitchDiff = (float) (targetPitch + self.getXRot());

            self.setYRot(self.getYRot() + yawDiff * leadStrength);
            self.setXRot(self.getXRot() + pitchDiff * leadStrength);
            self.yRotO = self.getYRot();
            self.xRotO = self.getXRot();
        }
    }

    private Vec3 predictTargetPosition(LivingEntity shooter, LivingEntity target, float accuracy, PlatformConfig config) {
        if (!config.enableLeadPrediction || accuracy < 0.5f) {
            return target.position().add(0, target.getEyeHeight() * 0.5, 0);
        }

        Vec3 targetVel = target.getDeltaMovement();
        double targetEyeY = target.getY() + target.getEyeHeight();

        double dx = target.getX() - shooter.getX();
        double dz = target.getZ() - shooter.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        double timeToHit = distance / ARROW_SPEED;

        double leadFactor = (accuracy / 2.0f) * config.predictionStrength * 0.5 * 10.0;

        return new Vec3(
            target.getX() + targetVel.x * timeToHit * leadFactor,
            targetEyeY + targetVel.y * timeToHit * leadFactor,
            target.getZ() + targetVel.z * timeToHit * leadFactor
        );
    }

    private static String getEntityType(LivingEntity entity) {
        var key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return key != null ? key.getPath() : "";
    }

    private static float normalizeAngle(float angle) {
        angle %= 360.0f;
        if (angle > 180.0f) angle -= 360.0f;
        else if (angle < -180.0f) angle += 360.0f;
        return angle;
    }
}