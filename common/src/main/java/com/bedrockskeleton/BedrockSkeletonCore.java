package com.bedrockskeleton;

import com.bedrockskeleton.config.AccuracyConfig;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public final class BedrockSkeletonCore {
    public static final String MOD_ID = "bedrockskeleton";
    public static final String MOD_NAME = "Bedrock Skeleton";

    public static final Set<String> RANGED_MOBS = Set.of(
            "skeleton", "stray", "bogged", "wither_skeleton",
            "illusioner", "pillager"
    );

    public static final float VANILLA_ARROW_SPEED = 1.6f;
    public static final float ARROW_GRAVITY = 0.05f;
    public static final float ARROW_DRAG = 0.99f;

    private static AccuracyConfig config = new AccuracyConfig();

    private BedrockSkeletonCore() {}

    public static void init(AccuracyConfig cfg) {
        config = cfg != null ? cfg : new AccuracyConfig();
    }

    public static AccuracyConfig getConfig() {
        return config;
    }

    public static boolean isRangedMob(String entityType) {
        return entityType != null && RANGED_MOBS.contains(entityType.toLowerCase());
    }

    public static AimResult computeAim(
            AccuracyConfig cfg,
            String entityType,
            double shooterX, double shooterY, double shooterZ,
            double targetX, double targetY, double targetZ,
            double tvx, double tvy, double tvz,
            double arrowSpeed
    ) {
        if (cfg == null || !cfg.enabled) return null;
        float accuracy = cfg.getAccuracy(entityType);
        if (accuracy <= 0f) return null;

        double speed = arrowSpeed > 1e-4 ? arrowSpeed : VANILLA_ARROW_SPEED;
        double dx = targetX - shooterX;
        double dy = targetY - shooterY;
        double dz = targetZ - shooterZ;
        double horiz = Math.hypot(dx, dz);
        if (horiz < 1e-4 && Math.abs(dy) < 1e-4) return null;

        double ux = tvx, uy = tvy, uz = tvz;
        if (!cfg.enableLeadPrediction) {
            ux = uy = uz = 0;
        }

        double lead = clamp(cfg.predictionStrength, 0.0, 2.0) * (accuracy / 2.0);
        if (horiz < 5.0) {
            lead *= horiz / 5.0;
        }

        double interceptX = targetX;
        double interceptY = targetY;
        double interceptZ = targetZ;
        double flightTime = estimateFlightTime(horiz, dy, speed);

        if (lead > 1e-4) {
            interceptX += ux * flightTime * lead;
            interceptY += uy * flightTime * lead;
            interceptZ += uz * flightTime * lead;
            dx = interceptX - shooterX;
            dy = interceptY - shooterY;
            dz = interceptZ - shooterZ;
            horiz = Math.hypot(dx, dz);
            flightTime = estimateFlightTime(horiz, dy, speed);
        }

        if (cfg.enableGravityCompensation && flightTime > 0.4 && horiz > 3.0) {
            dy += 0.5 * ARROW_GRAVITY * flightTime * flightTime;
        }

        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1e-6) return null;

        double vx = dx / len * speed;
        double vy = dy / len * speed;
        double vz = dz / len * speed;

        float inaccuracy = Math.max(0f, (2.0f - accuracy) * 1.5f);
        if (inaccuracy > 0f) {
            ThreadLocalRandom rng = ThreadLocalRandom.current();
            double spread = inaccuracy * 0.0175;
            vx += rng.nextGaussian() * spread * speed;
            vy += rng.nextGaussian() * spread * speed;
            vz += rng.nextGaussian() * spread * speed;
            double n = Math.sqrt(vx * vx + vy * vy + vz * vz);
            if (n > 1e-6) {
                vx = vx / n * speed;
                vy = vy / n * speed;
                vz = vz / n * speed;
            }
        }

        return new AimResult(vx, vy, vz, (float) speed, inaccuracy, flightTime);
    }

    public static double estimateFlightTime(double horiz, double dy, double speed) {
        if (speed < 1e-4) return 1.0;
        double dist = Math.sqrt(horiz * horiz + dy * dy);
        double t = dist / speed;
        t *= 1.0 / Math.max(0.5, ARROW_DRAG);
        return clamp(t, 0.1, 40.0);
    }

    public static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    public static final class AimResult {
        public final double vx, vy, vz;
        public final float velocity;
        public final float inaccuracy;
        public final double flightTime;

        public AimResult(double vx, double vy, double vz, float velocity, float inaccuracy, double flightTime) {
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.velocity = velocity;
            this.inaccuracy = inaccuracy;
            this.flightTime = flightTime;
        }
    }
}
