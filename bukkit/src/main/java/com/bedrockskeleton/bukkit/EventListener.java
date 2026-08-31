package com.bedrockskeleton.bukkit;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.util.Vector;

public class EventListener implements Listener {

    private final BedrockSkeletonPlugin plugin;

    public EventListener(BedrockSkeletonPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        Projectile proj = event.getEntity();
        if (!(proj instanceof AbstractArrow arrow)) return;
        if (!(arrow.getShooter() instanceof LivingEntity shooter)) return;
        if (shooter instanceof Player) return;
        if (!(shooter instanceof Mob mob)) return;

        String entityType = shooter.getType().getKey().getKey();
        if (!BedrockSkeletonCore.isRangedMob(entityType)) return;

        AccuracyConfig config = plugin.getAccuracyConfig();
        if (!config.enabled) return;

        LivingEntity target = mob.getTarget();
        if (target == null || !target.isValid()) return;

        Vector orig = arrow.getVelocity();
        double speed = orig.length();
        if (speed < 0.05) speed = BedrockSkeletonCore.VANILLA_ARROW_SPEED;

        BedrockSkeletonCore.AimResult aim = BedrockSkeletonCore.computeAim(
                config, entityType,
                shooter.getEyeLocation().getX(),
                shooter.getEyeLocation().getY(),
                shooter.getEyeLocation().getZ(),
                target.getEyeLocation().getX(),
                target.getEyeLocation().getY(),
                target.getEyeLocation().getZ(),
                target.getVelocity().getX(),
                target.getVelocity().getY(),
                target.getVelocity().getZ(),
                speed
        );
        if (aim == null) return;

        arrow.setVelocity(new Vector(aim.vx, aim.vy, aim.vz));

        if (config.showDebugMessages) {
            plugin.getLogger().info("[BRSK] " + entityType
                    + " speed=" + String.format("%.2f", speed)
                    + " t=" + String.format("%.2f", aim.flightTime)
                    + " vx=" + String.format("%.2f", aim.vx)
                    + " vy=" + String.format("%.2f", aim.vy)
                    + " vz=" + String.format("%.2f", aim.vz));
        }
    }
}
