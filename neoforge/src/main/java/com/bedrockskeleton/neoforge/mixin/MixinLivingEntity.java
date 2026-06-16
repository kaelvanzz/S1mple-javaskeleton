package com.bedrockskeleton.neoforge.mixin;

import com.bedrockskeleton.platform.PlatformInit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class MixinLivingEntity {

    @Inject(method = "getProjectileAimOffset", at = @At("RETURN"), cancellable = true)
    private void onGetProjectileAimOffset(CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide) return;
        String entityType = self.getType().getRegistryName() != null ? self.getType().getRegistryName().getPath() : "";
        float accuracy = PlatformInit.getConfig().getAccuracy(entityType);
        if (accuracy <= 0f) return;
        float baseOffset = cir.getReturnValue();
        float multiplier = accuracy / 2.0f;
        cir.setReturnValue(Math.max(0.0f, baseOffset * (1.0f - (multiplier * 0.95f))));
    }

    @Inject(method = "performRangedAttack", at = @At("HEAD"), cancellable = true)
    private void onPerformRangedAttack(LivingEntity target, float pullProgress, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide) return;
        String entityType = self.getType().getRegistryName() != null ? self.getType().getRegistryName().getPath() : "";
        float accuracy = PlatformInit.getConfig().getAccuracy(entityType);
        if (accuracy <= 0f) return;
        float multiplier = accuracy / 2.0f;
        Vec3 pos = self.position();
        Vec3 targetPos = target.position().add(0, target.getEyeHeight() * 0.5, 0);
        double dx = targetPos.x - pos.x, dy = targetPos.y - pos.y, dz = targetPos.z - pos.z;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist > 0.1) {
            double aimYaw = Math.atan2(dz, dx);
            double aimPitch = Math.atan2(dy, dist);
            float yawDiff = (float) (aimYaw - Math.toRadians(self.getYRot()));
            float pitchDiff = (float) (aimPitch - Math.toRadians(-self.getXRot()));
            self.setYRot(self.getYRot() + yawDiff * multiplier);
            self.setXRot(self.getXRot() + pitchDiff * multiplier);
        }
    }
}