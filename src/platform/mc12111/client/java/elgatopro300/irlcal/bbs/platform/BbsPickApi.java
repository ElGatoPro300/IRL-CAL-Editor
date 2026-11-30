package elgatopro300.irlcal.bbs.platform;

import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.forms.CustomVertexConsumerProvider;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.graphics.Draw;
import mchorse.bbs_mod.graphics.Framebuffer;
import mchorse.bbs_mod.graphics.ImmediateDraw;
import mchorse.bbs_mod.graphics.ShaderDrawScope;
import mchorse.bbs_mod.utils.colors.Color;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.BufferBuilder;

import org.joml.Matrix4f;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;

/** BBS-only picking and guide rendering helpers for Minecraft 1.21.11. */
public final class BbsPickApi
{
    private BbsPickApi()
    {}

    public static void projection(Matrix4f matrix)
    {
        BBSRendering.setProjectionMatrix(matrix, ProjectionType.PERSPECTIVE);
    }

    public static final class ProjectionState implements AutoCloseable
    {
        private final GpuBufferSlice slice = RenderSystem.getProjectionMatrixBuffer();
        private final ProjectionType type = RenderSystem.getProjectionType();

        @Override
        public void close()
        {
            RenderSystem.setProjectionMatrix(this.slice, this.type);
        }
    }

    public static Matrix4f projectionMatrix()
    {
        return BBSRendering.getProjectionMatrix();
    }

    public static void bindMain()
    {
        Framebuffer.bindMinecraft(MinecraftClient.getInstance().getFramebuffer());
    }

    public static void flushEntityBuffers()
    {
        MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers().draw();
    }

    public static void drawColor(BufferBuilder builder, boolean stencil)
    {
        ImmediateDraw.draw(builder.end(), (stencil ? Draw.getPositionColorNoDepthLayer() : Draw.getPositionColorLayer()).getRenderPipeline());
    }

    public static void drawTextured(BufferBuilder builder)
    {
        ImmediateDraw.draw(builder.end(), RenderPipelines.GUI_TEXTURED);
    }

    public static final class ColorState implements AutoCloseable
    {
        private final float[] color = ShaderDrawScope.getColorArray();

        @Override
        public void close()
        {
            ShaderDrawScope.setColor(this.color[0], this.color[1], this.color[2], this.color[3]);
        }
    }

    public static void setShaderColor(float r, float g, float b, float a)
    {
        ShaderDrawScope.setColor(r, g, b, a);
    }

    public static void pickBox(FormRenderingContext context, Color color, Runnable configure)
    {
        CustomVertexConsumerProvider.hijackVertexFormat(layer -> configure.run());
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
