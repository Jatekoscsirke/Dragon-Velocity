package com.dragonvelocity;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;

@Mod(DragonVelocity.MODID)
public class DragonVelocity {

    public static final String MODID = "dragonvelocity";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DragonVelocity(ModContainer container) {
        container.registerConfig(
                ModConfig.Type.CLIENT, Config.SPEC
        );

        LOGGER.info("Dragon Velocity initialized");
    }
}