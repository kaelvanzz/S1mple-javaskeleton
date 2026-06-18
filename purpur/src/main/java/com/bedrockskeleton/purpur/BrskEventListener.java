package com.bedrockskeleton.purpur;

import com.bedrockskeleton.config.AccuracyConfig;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BrskEventListener implements Listener {

    private static final float ARROW_SPEED = 3.0f;
    private static final float ARROW_GRAVITY = 0.05f;
    private static final Set<UUID> PROCESSING = ConcurrentHashMap.newKeySet();

    private final BedrockSkeletonPurpur plugin;
    private final Random random = new Random();

    public BrskEventListener(BedrockSkeletonPurpur plugin) {
        this.plugin = plugin;
    }

    private LivingEntity getTarget(LivingEntity shooter) {
        try {
            Object nms = shooter.getClass().getMethod("getHandle").invoke(shooter);
            if (nms == null) return null;
            Object nmsTarget = nms.getClass().getMethod("getTarget").invoke(nms);
            if (nmsTarget == null) return null;
            return (LivingEntity) nmsTarget.getClass().getMethod("getBukkitEntity").invoke(nmsTarget);
        } catch (Exception ignored) {
        }
        return null;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (event.isCancelled()) return;

        Projectile proj = event.getEntity();
        if (!(proj instanceof Arrow)) return;
        if (!(proj.getShooter() instanceof LivingEntity shooter)) return;
        if (shooter instanceof org.bukkit.entity.Player) return;
        if (!PROCESSING.add(proj.getUniqueId())) return;

        try {
            AccuracyConfig config = plugin.getAccuracyConfig();
            if (config.accuracyLevel <= 0f) return;

            String entityType = shooter.getType().getKey().getKey();
            float accuracy = config.getAccuracy(entityType);
            if (accuracy <= 0f) return;

            LivingEntity target = getTarget(shooter);
            if (target == null || !target.isValid()) return;

            Vector tv = target.getVelocity();
            double sx = shooter.getEyeLocation().getX();
            double sy = shooter.getEyeLocation().getY();
            double sz = shooter.getEyeLocation().getZ();
            double tx = target.getEyeLocation().getX();
            double ty = target.getEyeLocation().getY();
            double tz = target.getEyeLocation().getZ();

            double dx = tx - sx;
            double dy = ty - sy;
            double dz = tz - sz;
            double hDist = Math.sqrt(dx * dx + dz * dz);
            if (hDist < 0.01) return;

            double flightTime = hDist / ARROW_SPEED;
            if (flightTime > 100) flightTime = 100;

            double leadScale = config.enableLeadPrediction
                    ? Math.min(1.0, Math.max(0.0, config.predictionStrength)) : 0.0;
            double ax = tx + tv.getX() * flightTime * leadScale;
            double ay = ty + tv.getY() * flightTime * leadScale;
            double az = tz + tv.getZ() * flightTime * leadScale;

            if (config.enableGravityCompensation) {
                double gravityDrop = 0.5 * ARROW_GRAVITY * flightTime * flightTime;
                ay += gravityDrop;
            }

            double vx = ax - sx;
            double vy = ay - sy;
            double vz = az - sz;
            double len = Math.sqrt(vx * vx + vy * vy + vz * vz);
            if (len < 0.01) return;

            if (accuracy < 2.0f) {
                double spread = (2.0 - accuracy) * 0.08;
                double yawOffset = random.nextGaussian() * spread;
                double pitchOffset = random.nextGaussian() * spread;

                double rawYaw = Math.atan2(vz, vx);
                double rawPitch = Math.asin(vy / len);
                double newYaw = rawYaw + yawOffset;
                double newPitch = rawPitch + pitchOffset;
                newPitch = Math.max(-Math.PI / 2 + 0.01, Math.min(Math.PI / 2 - 0.01, newPitch));

                vx = Math.cos(newPitch) * Math.cos(newYaw);
                vy = Math.sin(newPitch);
                vz = Math.cos(newPitch) * Math.sin(newYaw);
                len = Math.sqrt(vx * vx + vy * vy + vz * vz);
            }

            vx = vx / len * ARROW_SPEED;
            vy = vy / len * ARROW_SPEED;
            vz = vz / len * ARROW_SPEED;

            proj.setVelocity(new Vector(vx, vy, vz));

            if (!config.enableGravityCompensation) {
                ((Arrow) proj).setGravity(false);
            }
        } finally {
            PROCESSING.remove(proj.getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onProjectileHit(ProjectileHitEvent event) {
        AccuracyConfig config = plugin.getAccuracyConfig();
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