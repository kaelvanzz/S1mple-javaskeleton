package com.bedrockskeleton.purpur;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.projectiles.ProjectileSource;

public class BrskEventListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityShootBow(EntityShootBowEvent event) {
        var config = BedrockSkeletonPurpur.getInstance().getAccuracyConfig();
        if (config.accuracyLevel <= 0f) return;

        String entityType = event.getEntity().getType().getKey().getKey();
        float accuracy = config.getAccuracy(entityType);
        if (accuracy <= 0f) return;

        if (config.showDebugMessages) {
            event.getEntity().sendMessage("§7[Debug] 射击: " + entityType + " 精度: " + String.format("%.1f", accuracy));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onProjectileHit(ProjectileHitEvent event) {
        var config = BedrockSkeletonPurpur.getInstance().getAccuracyConfig();
        if (config.showDebugMessages && config.accuracyLevel > 0f) {
            ProjectileSource shooter = event.getEntity().getShooter();
            if (shooter != null && shooter instanceof org.bukkit.entity.LivingEntity living) {
                String type = living.getType().getKey().getKey();
                event.getEntity().getWorld().spawnParticle(
                    org.bukkit.Particle.CRIT,
                    event.getEntity().getLocation(),
                    5, 0.1, 0.1, 0.1, 0.01
                );
            }
        }
    }
}