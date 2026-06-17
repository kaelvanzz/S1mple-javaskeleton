package com.bedrockskeleton.leaves;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import org.bukkit.Location;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Creature;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public class BrskEventListener implements Listener {

    private final BedrockSkeletonLeaves plugin;

    public BrskEventListener(BedrockSkeletonLeaves plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityShootBow(EntityShootBowEvent event) {
        AccuracyConfig config = plugin.getAccuracyConfig();
        if (config.accuracyLevel <= 0f) return;

        LivingEntity entity = event.getEntity();
        if (entity instanceof org.bukkit.entity.Player) return;
        if (!(entity instanceof Creature creature)) return;

        LivingEntity target = creature.getTarget();
        if (target == null || !target.isValid()) return;

        String entityType = entity.getType().getKey().getKey();
        float accuracy = config.getAccuracy(entityType);
        if (accuracy <= 0f) {
            if (config.showDebugMessages) {
                BedrockSkeletonLeaves.getInstance().getLogger().info("[Debug] " + entityType + " skipped - accuracy=0");
            }
            return;
        }

        if (!(event.getProjectile() instanceof Arrow)) return;

        float baseVelocity = 1.6f;

        double shooterX = entity.getEyeLocation().getX();
        double shooterY = entity.getEyeLocation().getY();
        double shooterZ = entity.getEyeLocation().getZ();

        double targetX = target.getEyeLocation().getX();
        double targetY = target.getEyeLocation().getY();
        double targetZ = target.getEyeLocation().getZ();

        Vector tv = target.getVelocity();

        double dx = targetX - shooterX;
        double dy = targetY - shooterY;
        double dz = targetZ - shooterZ;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double targetSpeed = Math.sqrt(tv.getX() * tv.getX() + tv.getY() * tv.getY() + tv.getZ() * tv.getZ());

        BedrockSkeletonCore.AimResult aim = BedrockSkeletonCore.computeAim(
                config, accuracy,
                shooterX, shooterY, shooterZ,
                targetX, targetY, targetZ,
                tv.getX(), tv.getY(), tv.getZ(),
                baseVelocity);

        if (aim == null) return;

        double aimLen = Math.sqrt(aim.dx * aim.dx + aim.dy * aim.dy + aim.dz * aim.dz);
        double aimYaw = Math.toDegrees(Math.atan2(-aim.dx, aim.dz));
        double aimPitch = Math.toDegrees(Math.asin(aim.dy / aimLen));

        boolean spawnOk = spawnAccurateArrow(entity, aim);

        event.setCancelled(true);

        if (config.showDebugMessages) {
            BedrockSkeletonLeaves.getInstance().getLogger().info("[Debug] " + entityType
                    + " dist=" + String.format("%.1f", dist)
                    + " targetSpeed=" + String.format("%.3f", targetSpeed)
                    + " aimDir=[" + String.format("%.2f", aim.dx/aimLen) + "," + String.format("%.2f", aim.dy/aimLen) + "," + String.format("%.2f", aim.dz/aimLen) + "]"
                    + " aimYaw=" + String.format("%.1f", aimYaw) + " aimPitch=" + String.format("%.1f", aimPitch)
                    + " inaccuracy=" + String.format("%.3f", aim.inaccuracy)
                    + " velocity=" + String.format("%.2f", aim.velocity)
                    + " spawnArrow=" + spawnOk);
        }
    }

    private boolean spawnAccurateArrow(LivingEntity shooter, BedrockSkeletonCore.AimResult aim) {
        try {
            Location startLoc = shooter.getEyeLocation().clone();
            double aimLen = Math.sqrt(aim.dx * aim.dx + aim.dy * aim.dy + aim.dz * aim.dz);
            double yaw = Math.toDegrees(Math.atan2(-aim.dx, aim.dz));
            double pitch = Math.toDegrees(Math.asin(aim.dy / aimLen));
            startLoc.setYaw((float) yaw);
            startLoc.setPitch((float) pitch);

            Arrow arrow = (Arrow) shooter.getWorld().spawnEntity(startLoc, org.bukkit.entity.EntityType.ARROW);

            if (shooter instanceof ProjectileSource) {
                arrow.setShooter((ProjectileSource) shooter);
            }

            double len = Math.sqrt(aim.dx * aim.dx + aim.dy * aim.dy + aim.dz * aim.dz);
            double vx = aim.dx / len * aim.velocity;
            double vy = aim.dy / len * aim.velocity;
            double vz = aim.dz / len * aim.velocity;
            Vector velocity = new Vector(vx, vy, vz);
            arrow.setVelocity(velocity);

            BedrockSkeletonLeaves.getInstance().getLogger().info("[ArrowDebug] Spawned at " + startLoc
                    + " vel=" + String.format("%.3f,%.3f,%.3f", vx, vy, vz)
                    + " aimDir=" + String.format("%.3f,%.3f,%.3f", aim.dx/len, aim.dy/len, aim.dz/len));

            return true;
        } catch (Exception e) {
            BedrockSkeletonLeaves.getInstance().getLogger().warning("Failed to spawn accurate arrow: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        AccuracyConfig config = plugin.getAccuracyConfig();
        if (config.accuracyLevel <= 0f) return;
        if (config.showDebugMessages) {
            plugin.getLogger().info("[Debug] ProjectileLaunchEvent: " + event.getEntity().getClass().getSimpleName()
                    + " shooter=" + event.getEntity().getShooter());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onProjectileHit(ProjectileHitEvent event) {
        AccuracyConfig config = BedrockSkeletonLeaves.getInstance().getAccuracyConfig();
        if (!config.showDebugMessages || config.accuracyLevel <= 0f) return;

        ProjectileSource shooter = event.getEntity().getShooter();
        if (shooter instanceof LivingEntity living && !(living instanceof org.bukkit.entity.Player)) {
            event.getEntity().getWorld().spawnParticle(
                    org.bukkit.Particle.CRIT,
                    event.getEntity().getLocation(),
                    5, 0.1, 0.1, 0.1, 0.01);
        }
    }
}