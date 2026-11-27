package com.dragonvelocity.client;

import com.dragonvelocity.Config;
import com.dragonvelocity.DragonVelocity;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.io.IOException;

public class RadialBlurRenderer {

    private static ShaderInstance shader;
    private static TextureTarget copyTarget;

    public static void registerShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(
                    new ShaderInstance(
                            event.getResourceProvider(),
                            ResourceLocation.fromNamespaceAndPath(
                                    DragonVelocity.MODID,
                                    "radial_blur"
                            ),
                            DefaultVertexFormat.POSITION_TEX
                    ),
                    instance -> {
                        shader = instance;
                        DragonVelocity.LOGGER.info(
                                "Radial blur shader loaded successfully"
                        );
                    }
            );
        } catch (IOException e) {
            DragonVelocity.LOGGER.error(
                    "Failed to load radial blur shader", e
            );
        }
    }

    public static void render(RenderGuiEvent.Pre event) {

        Minecraft mc = Minecraft.getInstance();

        if (shader == null || mc.level == null || mc.player == null)
            return;

        // Update dynamic flight intensity.
        float intensity = FlightController.update();

        // Skip rendering when the effect is inactive.
        if (!Config.ENABLED.get() || (intensity < 0.001F && FlightController.getExtremeIntensity() < 0.001F))
            return;

        RenderTarget main = mc.getMainRenderTarget();

        int width = main.width;
        int height = main.height;

        if (copyTarget == null) {
            copyTarget = new TextureTarget(
                    width, height, false, Minecraft.ON_OSX
            );
        }

        if (copyTarget.width != width ||
                copyTarget.height != height) {

            copyTarget.resize(
                    width, height, Minecraft.ON_OSX
            );
        }

        GL30.glBindFramebuffer(
                GL30.GL_READ_FRAMEBUFFER,
                main.frameBufferId
        );

        GL30.glBindFramebuffer(
                GL30.GL_DRAW_FRAMEBUFFER,
                copyTarget.frameBufferId
        );

        GL30.glBlitFramebuffer(
                0, 0, width, height,
                0, 0, width, height,
                GL11.GL_COLOR_BUFFER_BIT,
                GL11.GL_NEAREST
        );

        main.bindWrite(true);

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();

        RenderSystem.setShaderTexture(
                0,
                copyTarget.getColorTextureId()
        );

        float blurStrength =
                FlightController.getBlurStrength();

        shader.safeGetUniform("BlurStrength").set(
                blurStrength
        );

        shader.safeGetUniform("CenterRadius").set(
                FlightController.getCenterRadius()
        );

        shader.safeGetUniform("ExtremeIntensity").set(FlightController.getExtremeIntensity());

        RenderSystem.setShader(() -> shader);

        BufferBuilder buffer = Tesselator.getInstance().begin(
                VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_TEX
        );

        buffer.addVertex(-1, -1, 0).setUv(0, 0);
        buffer.addVertex( 1, -1, 0).setUv(1, 0);
        buffer.addVertex( 1,  1, 0).setUv(1, 1);
        buffer.addVertex(-1,  1, 0).setUv(0, 1);

        BufferUploader.drawWithShader(buffer.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
    }
}