package com.dragonvelocity;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {

    private static final ModConfigSpec.Builder BUILDER =
            new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLED =
            BUILDER.define("enabled", true);

    public static final ModConfigSpec.BooleanValue TEST_MODE =
            BUILDER.comment("Enable blur without riding a dragon")
                    .define("testMode", false);

    public static final ModConfigSpec.DoubleValue BLUR_STRENGTH =
            BUILDER.comment("Maximum radial blur strength")
                    .defineInRange("blurStrength", 0.32, 0.0, 0.5);

    public static final ModConfigSpec.DoubleValue CENTER_RADIUS =
            BUILDER.comment("Size of the sharp screen center")
                    .defineInRange("centerRadius", 0.25, 0.0, 0.9);

    public static final ModConfigSpec.DoubleValue MIN_SPEED =
            BUILDER.comment("Speed at which blur starts in blocks per second")
                    .defineInRange("minSpeed", 12.0, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue MAX_SPEED =
            BUILDER.comment("Speed at which blur reaches maximum intensity")
                    .defineInRange("maxSpeed", 45.0, 1.0, 150.0);

    public static final ModConfigSpec.DoubleValue CURVE_EXPONENT =
            BUILDER.comment("Higher values reduce blur at lower speeds")
                    .defineInRange("curveExponent", 2.0, 0.5, 5.0);

    public static final ModConfigSpec.BooleanValue EXTREME_ENABLED =
            BUILDER.define("extremeSpeedEnabled", true);
    public static final ModConfigSpec.DoubleValue EXTREME_THRESHOLD =
            BUILDER.defineInRange("extremeSpeedThreshold", 40.0, 0.0, 150.0);
    public static final ModConfigSpec.DoubleValue EXTREME_MAXIMUM =
            BUILDER.defineInRange("extremeSpeedMaximum", 45.0, 0.1, 150.0);
    public static final ModConfigSpec.DoubleValue EXTREME_BOOST =
            BUILDER.defineInRange("extremeBlurBoost", 0.40, 0.0, 0.5);
    public static final ModConfigSpec.DoubleValue EXTREME_EXPONENT =
            BUILDER.defineInRange("extremeCurveExponent", 2.0, 0.5, 5.0);
    public static final ModConfigSpec.DoubleValue EXTREME_RADIUS =
            BUILDER.defineInRange("extremeCenterRadius", 0.08, 0.0, 0.9);

    public static final ModConfigSpec.BooleanValue DEBUG_HUD =
            BUILDER.comment("Show flight diagnostics on screen")
                    .define("debugHud", false);

    public static final ModConfigSpec SPEC = BUILDER.build();
}