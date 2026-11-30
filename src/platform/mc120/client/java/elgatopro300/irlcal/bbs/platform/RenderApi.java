package elgatopro300.irlcal.bbs.platform;

import elgatopro300.irlcal.bbs.client.diag.VlProfiler;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import com.mojang.blaze3d.systems.RenderSystem;

/** Mapping-sensitive standalone drawing and engine access for Minecraft 1.20.1 / 1.20.4. */
public final class RenderApi
{
    private RenderApi()
    {}

    public static Identifier identifier(String namespace, String path)
    {
        return new Identifier(namespace, path);
    }

    public static BufferBuilder begin(VertexFormat format)
    {
        BufferBuilder builder = Tessellator.getInstance().getBuffer();
        builder.begin(VertexFormat.DrawMode.TRIANGLES, format);
        return builder;
    }

    public static void colorVertex(BufferBuilder builder, Matrix4f matrix, float x, float y, float z, float r, float g, float b, float a)
    {
        builder.vertex(matrix, x, y, z).color(r, g, b, a).next();
    }

    public static void textureVertex(BufferBuilder builder, Matrix4f matrix, float x, float y, float z, float u, float v, float r, float g, float b)
    {
        builder.vertex(matrix, x, y, z).texture(u, v).color(r, g, b, 1F).next();
    }

    public static void pushModelView()
    {
        RenderSystem.getModelViewStack().push();
    }

    public static void popModelView()
    {
        RenderSystem.getModelViewStack().pop();
    }

    public static void modelView(Matrix4f matrix)
    {
        RenderSystem.getModelViewStack().peek().getPositionMatrix().set(matrix);
        RenderSystem.applyModelViewMatrix();
    }

    public static int overlay(LivingEntity entity, float tickDelta)
    {
        return LivingEntityRenderer.getOverlay(entity, 0F);
    }

    public static void renderEntity(Entity entity, double x, double y, double z, float yaw, float tickDelta, MatrixStack stack, VertexConsumerProvider.Immediate buffers, int light)
    {
        MinecraftClient.getInstance().getEntityRenderDispatcher().render(entity, x, y, z, yaw, tickDelta, stack, buffers, light);
    }

    public static void enableBlend()
    {
        RenderSystem.enableBlend();
    }

    public static void disableBlend()
    {
        RenderSystem.disableBlend();
    }

    public static void defaultBlendFunc()
    {
        RenderSystem.defaultBlendFunc();
    }

    public static void enableDepthTest()
    {
        RenderSystem.enableDepthTest();
    }

    public static void disableDepthTest()
    {
        RenderSystem.disableDepthTest();
    }

    public static void enableCull()
    {
        RenderSystem.enableCull();
    }

    public static void disableCull()
    {
        RenderSystem.disableCull();
    }

    public static void depthMask(boolean value)
    {
        RenderSystem.depthMask(value);
    }

    public static Vec3d cameraPosition(Camera camera)
    {
        return camera.getPos();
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
