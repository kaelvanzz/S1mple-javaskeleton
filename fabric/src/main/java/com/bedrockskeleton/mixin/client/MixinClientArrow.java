package com.bedrockskeleton.mixin.client;

import com.bedrockskeleton.BedrockSkeletonCore;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.projectile.Arrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Arrow.class)
public class MixinClientArrow {

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        if (!BedrockSkeletonCore.getConfig().showDebugMessages) return;

        Arrow self = (Arrow) (Object) this;
        if (!(self.level() instanceof ClientLevel)) return;

        ClientLevel level = (ClientLevel) self.level();
        LocalPlayer player = level.getLocalPlayer();
        if (player == null) return;

        String entityType = self.getType().getRegistryName() != null ?
            self.getType().getRegistryName().getPath() : "";

        float accuracy = BedrockSkeletonCore.getConfig().getAccuracy(entityType);
        if (accuracy > 0f) {
            double dist = player.position().distanceTo(self.position());
            if (dist < 5.0) {
            }
        }
    }
}