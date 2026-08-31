package com.bedrockskeleton.neoforge.mixin;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {

    @Inject(method = "getProjectileAimOffset", at = @At("RETURN"), cancellable = true)
    private void onGetProjectileAimOffset(CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide()) return;

        String entityType = getEntityType(self);
        AccuracyConfig config = BedrockSkeletonCore.getConfig();
        float accuracy = config.getAccuracy(entityType);
        if (accuracy <= 0f) return;

        float base = cir.getReturnValue();
        float mult = accuracy / 2.0f;
        float newOffset = base * (1.0f - mult * 0.9f);
        cir.setReturnValue(Math.max(0.0f, newOffset));
    }

    private static String getEntityType(LivingEntity entity) {
        var key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return key != null ? key.getPath() : "skeleton";
    }
}
