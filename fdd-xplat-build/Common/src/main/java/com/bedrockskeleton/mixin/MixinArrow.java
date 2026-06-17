package com.bedrockskeleton.mixin;

import com.bedrockskeleton.Common;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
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
        float accuracy = Common.getConfig().getAccuracy(entityType);
        if (accuracy <= 0f) return;

        float baseInaccuracy = cir.getReturnValue();
        float multiplier = accuracy / 2.0f;
        float newInaccuracy = baseInaccuracy * (1.0f - multiplier * 0.92f);
        cir.setReturnValue(Math.max(0.0f, newInaccuracy));
    }

    private static String getEntityType(LivingEntity entity) {
        var key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return key != null ? key.getPath() : "";
    }
}