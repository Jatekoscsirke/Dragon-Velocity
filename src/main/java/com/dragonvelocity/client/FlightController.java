package com.dragonvelocity.client;

import com.dragonvelocity.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public class FlightController {

    private static float intensity = 0.0F;
    private static float extremeIntensity = 0.0F;
    private static double speed = 0.0;
    private static long lastFrame = 0L;

    public static float update() {

        Minecraft mc = Minecraft.getInstance();

        long now = System.nanoTime();

        float deltaTime = lastFrame == 0L
                ? 0.016F
                : Math.min(
                (now - lastFrame) / 1_000_000_000.0F,
                0.1F
        );

        lastFrame = now;

        float target = 0.0F;
        float extremeTarget = 0.0F;
        speed = 0.0;

        if (Config.ENABLED.get()) {

            if (Config.TEST_MODE.get()) {

                target = 1.0F;

            } else if (mc.player != null) {

                Entity vehicle = mc.player.getVehicle();

                if (vehicle != null && isDragon(vehicle)) {

                    speed = vehicle.getDeltaMovement()
                            .length() * 20.0;

                    if (isFlying(vehicle)) {

                        double minSpeed = Config.MIN_SPEED.get();

                        double maxSpeed = Math.max(
                                minSpeed + 0.1,
                                Config.MAX_SPEED.get()
                        );

                        double normalized = Math.clamp(
                                (speed - minSpeed) /
                                        (maxSpeed - minSpeed),
                                0.0,
                                1.0
                        );

                        if (Config.EXTREME_ENABLED.get()) {
                            double threshold = Config.EXTREME_THRESHOLD.get();
                            double maximum = Math.max(threshold + 0.1, Config.EXTREME_MAXIMUM.get());
                            double progress = Math.clamp((speed - threshold) / (maximum - threshold), 0.0, 1.0);
                            extremeTarget = (float) Math.pow(progress, Config.EXTREME_EXPONENT.get());
                        }

                        target = (float) Math.pow(
                                normalized,
                                Config.CURVE_EXPONENT.get()
                        );
                    }
                }
            }
        }

        float response = target > intensity
                ? 8.0F
                : 5.0F;

        float smoothing = 1.0F -
                (float) Math.exp(-response * deltaTime);

        intensity += (target - intensity) * smoothing;

        if (intensity < 0.001F) {
            intensity = 0.0F;
        }

        float extremeResponse = extremeTarget > extremeIntensity ? 12.0F : 8.0F;
        extremeIntensity += (extremeTarget - extremeIntensity)
                * (1.0F - (float) Math.exp(-extremeResponse * deltaTime));
        if (extremeIntensity < 0.001F || !Config.EXTREME_ENABLED.get()) {
            extremeIntensity = 0.0F;
        }

        return intensity;
    }

    private static boolean isDragon(Entity entity) {

        Class<?> type = entity.getClass();

        while (type != null) {

            if (type.getName().equals(
                    "net.magister.bookofdragons.entity.base.dragon.DragonBase"
            )) {
                return true;
            }

            type = type.getSuperclass();
        }

        return false;
    }

    private static boolean isFlying(Entity entity) {

        try {
            return Boolean.TRUE.equals(
                    entity.getClass()
                            .getMethod("isFlying")
                            .invoke(entity)
            );
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    public static float getExtremeIntensity() {
        return extremeIntensity;
    }

    public static float getBlurStrength() {
        return Config.BLUR_STRENGTH.get().floatValue() * intensity
                + Config.EXTREME_BOOST.get().floatValue() * extremeIntensity;
    }

    public static float getCenterRadius() {
        float normal = Config.CENTER_RADIUS.get().floatValue();
        float extreme = Math.min(normal, Config.EXTREME_RADIUS.get().floatValue());
        return normal + (extreme - normal) * extremeIntensity;
    }

    public static double getSpeed() {
        return speed;
    }

    public static float getIntensity() {
        return intensity;
    }
}