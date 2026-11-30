package elgatopro300.irlcal.bbs.platform;

import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.forms.CustomVertexConsumerProvider;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.graphics.Draw;
import mchorse.bbs_mod.utils.colors.Color;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;

import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;

/** BBS-only picking and guide rendering helpers isolated from standalone {@link RenderApi}. */
public final class BbsPickApi
{
    private BbsPickApi()
    {}

    public static void colorShader()
    {
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
    }

    public static void textureShader()
    {
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
    }

    public static void pickerShader()
    {
        RenderSystem.setShader(BBSShaders::getPickerModelsProgram);
    }

    public static void restoreShader(ShaderProgram shader)
    {
        RenderSystem.setShader(() -> shader);
    }

    public static void projection(Matrix4f matrix)
    {
        RenderSystem.setProjectionMatrix(matrix, VertexSorter.BY_Z);
    }

    public static final class ProjectionState implements AutoCloseable
    {
        private final Matrix4f matrix = new Matrix4f(RenderSystem.getProjectionMatrix());
        private final VertexSorter sorting = RenderSystem.getVertexSorting();

        @Override
        public void close()
        {
            RenderSystem.setProjectionMatrix(this.matrix, this.sorting);
        }
    }

    public static Matrix4f projectionMatrix()
    {
        return RenderSystem.getProjectionMatrix();
    }

    public static void bindMain()
    {
        MinecraftClient.getInstance().getFramebuffer().beginWrite(true);
    }

    public static void flushEntityBuffers()
    {
        MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers().draw();
    }

    public static void drawColor(BufferBuilder builder, boolean stencil)
    {
        colorShader();
        BufferRenderer.drawWithGlobalProgram(builder.end());
    }

    public static void drawTextured(BufferBuilder builder)
    {
        textureShader();
        BufferRenderer.drawWithGlobalProgram(builder.end());
    }

    public static final class ColorState implements AutoCloseable
    {
        private final float[] color = RenderSystem.getShaderColor().clone();

        @Override
        public void close()
        {
            RenderSystem.setShaderColor(this.color[0], this.color[1], this.color[2], this.color[3]);
        }
    }

    public static void setShaderColor(float r, float g, float b, float a)
    {
        RenderSystem.setShaderColor(r, g, b, a);
    }

    public static void pickBox(FormRenderingContext context, Color color, Runnable configure)
    {
        CustomVertexConsumerProvider.hijackVertexFormat(layer ->
        {
            configure.run();
            pickerShader();
        });
        try
        {
            Draw.renderBox(context.stack, 0D, 0D, 0D, 0.5D, 0.5D, 0.5D, color.r, color.g, color.b);
        }
        finally
        {
            CustomVertexConsumerProvider.clearRunnables();
            RenderApi.enableDepthTest();
        }
    }
}
