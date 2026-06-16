package com.bedrockskeleton.neoforge.mixin;

import com.bedrockskeleton.platform.PlatformConfig;
import com.bedrockskeleton.platform.PlatformInit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Arrow.class)
public class MixinArrow {

    @Inject(method = "getInaccuracy", at = @At("RETURN"), cancellable = true)
    private void onGetInaccuracy(CallbackInfoReturnable<Float> cir) {
        Arrow self = (Arrow) (Object) this;
        if (self.level().isClientSide) return;
        Entity shooter = self.getOwner();
        if (!(shooter instanceof LivingEntity living)) return;

        String entityType = getEntityType(living);
        float accuracy = PlatformInit.getConfig().getAccuracy(entityType);
        if (accuracy <= 0f) return;

        float baseInaccuracy = cir.getReturnValue();
        float multiplier = accuracy / 2.0f;
        float distanceFactor = 1.0f;

        float newInaccuracy = baseInaccuracy * (1.0f - (multiplier * 0.92f)) * distanceFactor;
        cir.setReturnValue(Math.max(0.0f, newInaccuracy));
    }

    @Inject(method = "shootFromRotation", at = @At("HEAD"), cancellable = true)
    private void onShootFromRotation(Entity shooter, float pitch, float yaw, float roll, float modifier, CallbackInfo ci) {
        if (!(shooter instanceof LivingEntity)) return;

        String entityType = getEntityType((LivingEntity) shooter);
        float accuracy = PlatformInit.getConfig().getAccuracy(entityType);
        if (accuracy <= 0f) return;

        float multiplier = accuracy / 2.0f;
        float baseAccuracy = 0.017453292f;
        float maxOffset = baseAccuracy * (2.0f - accuracy) * 2.5f;
        float variance = (float) (Math.random() - 0.5) * maxOffset * (1.0f - multiplier * 0.8f);

        ci.cancel();
    }

    private String getEntityType(LivingEntity entity) {
        return entity.getType().getRegistryName() != null ?
            entity.getType().getRegistryName().getPath() : "";
    }
}