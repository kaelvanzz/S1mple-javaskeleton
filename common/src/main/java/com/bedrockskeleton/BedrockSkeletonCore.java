package com.bedrockskeleton;

import com.bedrockskeleton.config.AccuracyConfig;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

public class BedrockSkeletonCore {
    public static final String MOD_ID = "bedrockskeleton";
    public static final String MOD_NAME = "Bedrock Skeleton";

    private static AccuracyConfig config;
    private static boolean initialized = false;

    private static final ConcurrentHashMap<String, Method> methodCache = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Field> fieldCache = new ConcurrentHashMap<>();
    private static Class<?> vec3Class;
    private static Boolean paperweight = null;

    public static void init(AccuracyConfig configData) {
        if (initialized) return;
        config = configData;
        initialized = true;
    }

    public static AccuracyConfig getConfig() {
        if (config == null) {
            config = new AccuracyConfig();
        }
        return config;
    }

    public static boolean isPaperweightServer() {
        if (paperweight != null) return paperweight;
        String[] paperClasses = {
            "io.papermc.paper.configuration.Configuration",
            "io.papermc.paper.command.PaperCommand",
            "net.minecraft.world.entity.projectile.Arrow"
        };
        for (String c : paperClasses) {
            try {
                Class.forName(c);
                paperweight = true;
                return true;
            } catch (ClassNotFoundException ignored) {
            }
        }
        paperweight = false;
        return false;
    }

    @Deprecated
    private static boolean isPaperweight() {
        return isPaperweightServer();
    }

    public static AimResult computeAim(AccuracyConfig cfg, float accuracy,
                                       double shooterX, double shooterY, double shooterZ,
                                       double targetX, double targetY, double targetZ,
                                       double tvx, double tvy, double tvz,
                                       float baseVelocity) {
        double dx0 = targetX - shooterX;
        double dy0 = targetY - shooterY;
        double dz0 = targetZ - shooterZ;
        double dist0 = Math.sqrt(dx0 * dx0 + dy0 * dy0 + dz0 * dz0);
        if (dist0 < 1e-4) return null;

        double targetSpeed = Math.sqrt(tvx * tvx + tvy * tvy + tvz * tvz);

        double interceptX = targetX, interceptY = targetY, interceptZ = targetZ;
        if (cfg.enableLeadPrediction && targetSpeed > 1e-3) {
            double t = dist0 / baseVelocity;
            if (t > 100) t = 100;
            double leadScale = cfg.predictionStrength;
            interceptX = targetX + tvx * t * leadScale;
            interceptY = targetY + tvy * t * leadScale;
            interceptZ = targetZ + tvz * t * leadScale;
        }

        double dx = interceptX - shooterX;
        double dy = interceptY - shooterY;
        double dz = interceptZ - shooterZ;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist < 1e-4) return null;

        if (cfg.enableGravityCompensation) {
            double flightTime = dist / baseVelocity;
            double gravityDrop = 0.5 * cfg.arrowGravity * flightTime * flightTime;
            dy += gravityDrop;
        }

        float inaccuracy = Math.max(0f, 1f - accuracy);

        return new AimResult(dx, dy, dz, baseVelocity, inaccuracy);
    }

    public static boolean reAimArrow(Object arrow, AimResult aim) {
        try {
            Object nmsArrow = getHandle(arrow);
            if (nmsArrow == null) return false;

            double len = Math.sqrt(aim.dx * aim.dx + aim.dy * aim.dy + aim.dz * aim.dz);
            if (len < 1e-6) return false;

            double vx = aim.dx / len;
            double vy = aim.dy / len;
            double vz = aim.dz / len;

            double finalVx = vx * aim.velocity;
            double finalVy = vy * aim.velocity;
            double finalVz = vz * aim.velocity;

            if (isPaperweightServer()) {
                boolean shootOk = tryShootMethod(nmsArrow, vx, vy, vz, aim.velocity, aim.inaccuracy);
                if (shootOk) {
                    forceVelocityFields(nmsArrow, finalVx, finalVy, finalVz);
                    return true;
                }
            }

            boolean setDelta = setDeltaMovement(nmsArrow, finalVx, finalVy, finalVz);
            int velocityFieldsSet = forceVelocityFields(nmsArrow, finalVx, finalVy, finalVz);
            boolean setDir = setDirectionField(nmsArrow, vx, vy, vz);

            return setDelta || velocityFieldsSet > 0 || setDir;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean tryShootMethod(Object nmsArrow, double dx, double dy, double dz, float velocity, float inaccuracy) {
        Class<?> arrowClass = nmsArrow.getClass();
        Method shoot = findShootMethod(arrowClass);
        if (shoot != null) {
            try {
                shoot.setAccessible(true);
                shoot.invoke(nmsArrow, dx, dy, dz, velocity, inaccuracy);
                return true;
            } catch (Exception ignored) {
            }
        }
        Method shootFromRot = findShootFromRotationMethod(arrowClass);
        if (shootFromRot != null) {
            try {
                shootFromRot.setAccessible(true);
                double yaw = Math.toDegrees(Math.atan2(-dx, dz));
                double pitch = Math.toDegrees(Math.asin(dy / Math.sqrt(dx * dx + dy * dy + dz * dz)));
                shootFromRot.invoke(nmsArrow, (float) yaw, (float) pitch, velocity, inaccuracy);
                return true;
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    private static Method findShootMethod(Class<?> arrowClass) {
        String[][] signatures = {
            {"double", "double", "double", "float", "float"},
            {"double", "double", "double", "float", "float", "boolean"},
        };
        for (String[] sig : signatures) {
            Class<?>[] params = new Class[sig.length];
            for (int i = 0; i < sig.length; i++) {
                params[i] = sig[i].equals("float") ? float.class : double.class;
            }
            Method m = getCachedMethod(arrowClass, "shoot", params);
            if (m != null) return m;
        }
        return null;
    }

    private static Method findShootFromRotationMethod(Class<?> arrowClass) {
        return getCachedMethod(arrowClass, "shootFromRotation",
                float.class, float.class, float.class, float.class);
    }

    private static Object getHandle(Object bukkitEntity) {
        try {
            String key = bukkitEntity.getClass().getName() + "#getHandle";
            Method m = methodCache.computeIfAbsent(key, k -> {
                try {
                    return bukkitEntity.getClass().getMethod("getHandle");
                } catch (NoSuchMethodException e) {
                    return null;
                }
            });
            if (m == null) return null;
            return m.invoke(bukkitEntity);
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean setDeltaMovement(Object nmsArrow, double vx, double vy, double vz) {
        Class<?> vec3 = getVec3Class();
        if (vec3 == null) return false;

        try {
            Method setDM = findSetDeltaMovement(nmsArrow.getClass(), vec3);
            if (setDM == null) return false;
            setDM.setAccessible(true);

            Object vec = vec3.getConstructor(double.class, double.class, double.class)
                    .newInstance(vx, vy, vz);
            setDM.invoke(nmsArrow, vec);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static Method findSetDeltaMovement(Class<?> cls, Class<?> vec3) {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            String key = c.getName() + "#setDeltaMovement";
            Method cached = methodCache.get(key);
            if (cached != null) return cached;
            try {
                Method m = c.getDeclaredMethod("setDeltaMovement", vec3);
                methodCache.put(key, m);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    private static int forceVelocityFields(Object nmsArrow, double vx, double vy, double vz) {
        String[][] fieldGroups = {
                {"xa", "ya", "za"},
                {"motX", "motY", "motZ"},
                {"dX", "dY", "dZ"},
                {"deltaX", "deltaY", "deltaZ"},
                {"dd"}
        };
        double[] vals = {vx, vy, vz};

        for (String[] group : fieldGroups) {
            try {
                Field fx = findField(nmsArrow.getClass(), group[0]);
                Field fy = findField(nmsArrow.getClass(), group[1]);
                Field fz = findField(nmsArrow.getClass(), group[2]);
                if (fx != null && fy != null && fz != null) {
                    fx.setAccessible(true);
                    fy.setAccessible(true);
                    fz.setAccessible(true);
                    fx.setDouble(nmsArrow, vals[0]);
                    fy.setDouble(nmsArrow, vals[1]);
                    fz.setDouble(nmsArrow, vals[2]);
                    return 1;
                }
            } catch (Throwable ignored) {
            }
        }
        return 0;
    }

    private static void forceAllVelocityFields(Object nmsArrow, double vx, double vy, double vz) {
        setDeltaMovement(nmsArrow, vx, vy, vz);
        forceVelocityFields(nmsArrow, vx, vy, vz);

        Class<?> vec3 = getVec3Class();
        if (vec3 != null) {
            try {
                Field deltaField = findField(nmsArrow.getClass(), "deltaMovement");
                if (deltaField != null) {
                    deltaField.setAccessible(true);
                    Object deltaVec = vec3.getConstructor(double.class, double.class, double.class)
                            .newInstance(vx, vy, vz);
                    deltaField.set(nmsArrow, deltaVec);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean setDirectionField(Object nmsArrow, double vx, double vy, double vz) {
        Class<?> vec3 = getVec3Class();
        if (vec3 == null) return false;
        try {
            Field dirField = findField(nmsArrow.getClass(), "dir");
            if (dirField != null) {
                dirField.setAccessible(true);
                Object dirVec = vec3.getConstructor(double.class, double.class, double.class)
                        .newInstance(vx, vy, vz);
                dirField.set(nmsArrow, dirVec);
                return true;
            }
        } catch (Throwable ignored) {
        }
        try {
            Field ddField = findField(nmsArrow.getClass(), "dd");
            if (ddField != null) {
                ddField.setAccessible(true);
                Object ddVec = vec3.getConstructor(double.class, double.class, double.class)
                        .newInstance(vx, vy, vz);
                ddField.set(nmsArrow, ddVec);
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static Field findField(Class<?> cls, String name) {
        String key = cls.getName() + "#" + name;
        Field cached = fieldCache.get(key);
        if (cached != null) return cached;
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                fieldCache.put(key, f);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }

    private static Method getCachedMethod(Class<?> cls, String name, Class<?>... params) {
        String key = cls.getName() + "#" + name;
        Method cached = methodCache.get(key);
        if (cached != null) return cached;
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                methodCache.put(key, m);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    private static Class<?> getVec3Class() {
        if (vec3Class != null) return vec3Class;
        for (String n : new String[]{
                "net.minecraft.world.phys.Vec3",
                "net.minecraft.core.Vec3",
                "net.minecraft.server.Vec3D"
        }) {
            try {
                vec3Class = Class.forName(n);
                return vec3Class;
            } catch (ClassNotFoundException ignored) {
            }
        }
        return null;
    }

    public static float readForce(Object event) {
        try {
            Method m = event.getClass().getMethod("getForce");
            Object v = m.invoke(event);
            if (v instanceof Number n) return n.floatValue();
        } catch (Throwable ignored) {
        }
        try {
            Method m = event.getClass().getMethod("getPower");
            Object v = m.invoke(event);
            if (v instanceof Number n) return n.floatValue();
        } catch (Throwable ignored) {
        }
        return 1.6f;
    }

    public static class AimResult {
        public final double dx, dy, dz;
        public final float velocity;
        public final float inaccuracy;

        public AimResult(double dx, double dy, double dz, float velocity, float inaccuracy) {
            this.dx = dx;
            this.dy = dy;
            this.dz = dz;
            this.velocity = velocity;
            this.inaccuracy = inaccuracy;
        }
    }
}
