package com.bedrockskeleton.mixin.client;

import com.bedrockskeleton.BedrockSkeletonCore;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class MixinClientLivingEntity {

    @Inject(method = "aiStep", at = @At("AFTER_MOVEMENT"))
    private void afterAiStep(CallbackInfo ci) {
        if (!BedrockSkeletonCore.getConfig().showDebugMessages) return;
    }
}