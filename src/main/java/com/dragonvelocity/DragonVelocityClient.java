package com.dragonvelocity;

import com.dragonvelocity.client.RadialBlurRenderer;
import com.dragonvelocity.client.DebugHUD;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = DragonVelocity.MODID, dist = Dist.CLIENT)
public class DragonVelocityClient {

    public DragonVelocityClient(
            IEventBus modEventBus,
            ModContainer container
    ) {

        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                ConfigurationScreen::new
        );

        modEventBus.addListener(
                RadialBlurRenderer::registerShaders
        );

        NeoForge.EVENT_BUS.addListener(
                RadialBlurRenderer::render
        );

        NeoForge.EVENT_BUS.addListener(
                DebugHUD::render
        );

        DragonVelocity.LOGGER.info(
                "Dragon Velocity client initialized"
        );

        DragonVelocity.LOGGER.info(
                "Dragon Velocity debug HUD registered"
        );
    }
}