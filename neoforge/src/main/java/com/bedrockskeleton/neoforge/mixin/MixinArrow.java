package com.bedrockskeleton.neoforge.mixin;

import com.bedrockskeleton.platform.PlatformConfig;
import com.bedrockskeleton.platform.PlatformInit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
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
        String entityType = living.getType().getRegistryName() != null ? living.getType().getRegistryName().getPath() : "";
        float accuracy = PlatformInit.getConfig().getAccuracy(entityType);
        if (accuracy <= 0f) return;
        float baseInaccuracy = cir.getReturnValue();
        float multiplier = accuracy / 2.0f;
        cir.setReturnValue(Math.max(0.0f, baseInaccuracy * (1.0f - (multiplier * 0.95f))));
    }

    @Inject(method = "shootFromRotation", at = @At("HEAD"), cancellable = true)
    private void onShootFromRotation(Entity shooter, float pitch, float yaw, float roll, float modifier, CallbackInfo ci) {
        String entityType = shooter.getType().getRegistryName() != null ? shooter.getType().getRegistryName().getPath() : "";
        float accuracy = PlatformInit.getConfig().getAccuracy(entityType);
        if (accuracy <= 0f) return;
        float multiplier = accuracy / 2.0f;
        float maxOffset = 0.017453292f * (2.0f - accuracy) * 3.0f;
        float variance = (float) (Math.random() - 0.5) * maxOffset;
        ci.cancel();
    }
}