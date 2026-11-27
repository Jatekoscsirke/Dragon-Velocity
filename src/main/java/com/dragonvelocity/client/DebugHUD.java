package com.dragonvelocity.client;

import com.dragonvelocity.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import java.util.Locale;

public class DebugHUD {

    public static void render(RenderGuiEvent.Post event) {

        if (!Config.DEBUG_HUD.get()) return;

        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null)
            return;

        Entity vehicle = mc.player.getVehicle();

        String vehicleName = "None";
        String flying = "N/A";
        double rawSpeed = 0.0;
        boolean dragon = false;

        if (vehicle != null) {

            vehicleName = vehicle.getClass().getName();

            rawSpeed = vehicle.getDeltaMovement()
                    .length() * 20.0;

            Class<?> type = vehicle.getClass();

            while (type != null) {

                if (type.getSimpleName().equals("DragonBase")) {
                    dragon = true;
                    break;
                }

                type = type.getSuperclass();
            }

            try {
                flying = String.valueOf(
                        vehicle.getClass()
                                .getMethod("isFlying")
                                .invoke(vehicle)
                );
            } catch (Exception e) {
                flying = "ERROR: " +
                        e.getClass().getSimpleName();
            }
        }

        String[] lines = {
                "DRAGON VELOCITY DEBUG",
                "Vehicle: " + vehicleName,
                "Dragon detected: " + dragon,
                "Flying: " + flying,
                String.format(Locale.ROOT,
                        "Raw speed: %.2f b/s", rawSpeed),
                String.format(Locale.ROOT,
                        "Controller speed: %.2f b/s",
                        FlightController.getSpeed()),
                String.format(Locale.ROOT,
                        "Blur intensity: %.1f%%",
                        FlightController.getIntensity() * 100.0F),
                String.format(Locale.ROOT, "Extreme intensity: %.1f%%", FlightController.getExtremeIntensity() * 100.0F),
                String.format(Locale.ROOT, "Actual blur strength: %.3f", FlightController.getBlurStrength()),
                String.format(Locale.ROOT, "Center radius: %.3f", FlightController.getCenterRadius())
        };

        int y = 40;

        for (String line : lines) {

            event.getGuiGraphics().drawString(
                    mc.font,
                    line,
                    10,
                    y,
                    0xFFFFFF,
                    true
            );

            y += 12;
        }
    }
}