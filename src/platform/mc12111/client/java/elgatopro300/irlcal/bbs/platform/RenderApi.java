package elgatopro300.irlcal.bbs.platform;

import elgatopro300.irlcal.bbs.client.diag.VlProfiler;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;

import org.lwjgl.opengl.GL11;

/** Mapping-sensitive standalone-safe drawing operations for Minecraft 1.21.11. */
public final class RenderApi
{
    private RenderApi()
    {}

    public static Identifier identifier(String namespace, String path)
    {
        return Identifier.of(namespace, path);
    }

    public static BufferBuilder begin(VertexFormat format)
    {
        return Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, format);
    }

    public static void colorVertex(BufferBuilder builder, Matrix4f matrix, float x, float y, float z, float r, float g, float b, float a)
    {
        builder.vertex(matrix, x, y, z).color(r, g, b, a);
    }

    public static void textureVertex(BufferBuilder builder, Matrix4f matrix, float x, float y, float z, float u, float v, float r, float g, float b)
    {
        builder.vertex(matrix, x, y, z).texture(u, v).color(r, g, b, 1F);
    }

    public static void pushModelView()
    {
        RenderSystem.getModelViewStack().pushMatrix();
    }

    public static void popModelView()
    {
        RenderSystem.getModelViewStack().popMatrix();
    }

    public static void modelView(Matrix4f matrix)
    {
        RenderSystem.getModelViewStack().set(matrix);
    }

    public static int overlay(LivingEntity entity, float tickDelta)
    {
        return OverlayTexture.getUv(0F, entity.hurtTime > 0 || entity.deathTime > 0);
    }

    public static void classicDepth()
    {
        GlStateManager._enableDepthTest();
        GlStateManager._depthFunc(GL11.GL_LEQUAL);
    }

    public static void enableBlend()
    {
        GlStateManager._enableBlend();
    }

    public static void disableBlend()
    {
        GlStateManager._disableBlend();
    }

    public static void defaultBlendFunc()
    {
        GlStateManager._blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    public static void enableDepthTest()
    {
        GlStateManager._enableDepthTest();
    }

    public static void disableDepthTest()
    {
        GlStateManager._disableDepthTest();
    }

    public static void enableCull()
    {
        GlStateManager._enableCull();
    }

    public static void disableCull()
    {
        GlStateManager._disableCull();
    }

    public static void depthMask(boolean value)
    {
        GlStateManager._depthMask(value);
    }

    public static Vec3d cameraPosition(Camera camera)
    {
        return camera.getCameraPos();
    }

    public static Quaternionf cameraRotation(Camera camera)
    {
        return new Quaternionf(camera.getRotation());
    }

    public static Camera camera()
    {
        return MinecraftClient.getInstance().gameRenderer.getCamera();
    }

    public static Screen screen()
    {
        return MinecraftClient.getInstance().currentScreen;
    }

    public static Matrix4f modelViewMatrix()
    {
        return new Matrix4f(RenderSystem.getModelViewMatrix());
    }

    public static void flushEntityBuffers()
    {
        MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers().draw();
    }

    public static void rotateYaw(MatrixStack stack, float yaw)
    {
        stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
    }

    public static int fullLight()
    {
        return LightmapTextureManager.pack(15, 15);
    }

    public static void registerProfilerHud()
    {
        HudRenderCallback.EVENT.register((context, delta) ->
            VlProfiler.renderHud((message, x, y, color) ->
                context.drawText(MinecraftClient.getInstance().textRenderer, message, x, y, color, true)));
    }

    public static void chat(String message)
    {
        MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.literal(message));
    }
}
