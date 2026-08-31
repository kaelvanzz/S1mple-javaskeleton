package com.bedrockskeleton.fabric.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes {@link Mob}'s {@code protected final goalSelector} so the Fabric-API
 * entity-load hook can swap the skeleton's ranged-attack goal at runtime.
 */
@Mixin(Mob.class)
public interface MobGoalSelectorAccessor {
    @Accessor("goalSelector")
    GoalSelector bedrockSkeleton$getGoalSelector();
}
