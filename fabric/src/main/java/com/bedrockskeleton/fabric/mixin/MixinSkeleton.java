package com.bedrockskeleton.fabric.mixin;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/**
 * Rewrites the skeleton's arrow launch when the Bedrock toggle is on.
 *
 * <p>Vanilla aims a straight line at the target's <em>current</em> position (plus a
 * fixed gravity arc) and relies on {@code inaccuracy} for spread. That means it
 * cannot hit a moving target. Here we intercept every argument of
 * {@code Projectile.spawnProjectileUsingShoot(...)} inside {@code performRangedAttack}
 * and replace the launch direction (args 3/4/5) with a lead-predicted,
 * gravity-compensated aim from the shared {@link BedrockSkeletonCore#computeAim},
 * then zero the spread (arg 7). The {@code projectile} argument is left untouched, so
 * the vanilla arrow (enchantments, tipped effects, damage) is preserved.</p>
 *
 * <p>When the toggle is off ({@code accuracy <= 0}) or the mob is not a ranged mob,
 * the vanilla arguments are left exactly as-is, restoring pure Java behaviour.</p>
 */
@Mixin(AbstractSkeleton.class)
public abstract class MixinSkeleton {

    @ModifyArgs(
            method = "performRangedAttack",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/Projectile;spawnProjectileUsingShoot(Lnet/minecraft/world/entity/projectile/Projectile;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;DDDFF)Lnet/minecraft/world/entity/projectile/Projectile;")
    )
    private void bedrockSkeleton$aim(Args args) {
        AbstractSkeleton self = (AbstractSkeleton) (Object) this;
        var key = BuiltInRegistries.ENTITY_TYPE.getKey(self.getType());
        String type = key == null ? "" : key.getPath();

        AccuracyConfig config = BedrockSkeletonCore.getConfig();
        if (!config.enabled || !BedrockSkeletonCore.isRangedMob(type)) {
            return;
        }
        float accuracy = config.getAccuracy(type);
        if (accuracy <= 0f) {
            return;
        }

        LivingEntity target = self.getTarget();
        if (target == null) {
            // No target reference available: at least tighten the spread on the vanilla direction.
            float vanillaInaccuracy = args.<Float>get(7);
            args.set(7, Math.max(0f, vanillaInaccuracy * (1f - (accuracy / 2f) * 0.92f)));
            return;
        }

        double sx = self.getX();
        double sy = self.getEyeY() - 0.1;
        double sz = self.getZ();
        double tx = target.getX();
        double ty = target.getY(0.3333333333333333);
        double tz = target.getZ();
        Vec3 tv = target.getDeltaMovement();

        BedrockSkeletonCore.AimResult aim = BedrockSkeletonCore.computeAim(
                config, type,
                sx, sy, sz,
                tx, ty, tz,
                tv.x, tv.y, tv.z,
                BedrockSkeletonCore.VANILLA_ARROW_SPEED);

        if (aim == null) {
            float vanillaInaccuracy = args.<Float>get(7);
            args.set(7, Math.max(0f, vanillaInaccuracy * (1f - (accuracy / 2f) * 0.92f)));
            return;
        }

        // Predicted-lead + gravity-compensated launch vector; spread already baked into the
        // vector by computeAim (zero at full accuracy), so drop the vanilla gaussian spread.
        args.set(3, aim.vx);
        args.set(4, aim.vy);
        args.set(5, aim.vz);
        args.set(7, 0.0f);
    }
}
