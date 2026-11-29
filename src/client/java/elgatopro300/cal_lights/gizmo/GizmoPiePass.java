package elgatopro300.cal_lights.gizmo;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import com.mojang.blaze3d.systems.RenderSystem;

import org.lwjgl.opengl.GL11;

/**
 * Sweep pie visualization rendered during active rotation drags (ported from CML 3.0 {@code GizmoPie}).
 */
public final class GizmoPiePass
{
    private GizmoPiePass()
    {
    }

    /**
     * Draws the translucent angular sweep pie and outline arc on top of the gizmo during rotation.
     */
    public static void draw(
        MatrixStack stack,
        LightGizmoState state,
        GizmoHandleLayout.Layout layout
    )
    {
        if (!state.arcActive || Math.abs(state.arcSweep) <= 0.05F)
        {
            return;
        }

        if (state.arcView)
        {
            drawViewPie(stack, state, layout);
        }
        else
        {
            drawAxisPie(stack, state, layout);
        }
    }

    private static void drawAxisPie(MatrixStack stack, LightGizmoState state, GizmoHandleLayout.Layout layout)
    {
        float radius = layout.ringRadius;
        float startDeg = state.arcStartU;
        float sweepDeg = state.arcSweep;
        int color = state.arcAxis == GizmoAxis.X
            ? GizmoConstants.COLOR_RED
            : (state.arcAxis == GizmoAxis.Y ? GizmoConstants.COLOR_GREEN : GizmoConstants.COLOR_BLUE);

        stack.push();

        if (state.arcAxis == GizmoAxis.X)
        {
            stack.multiply(RotationAxis.POSITIVE_Z.rotation((float) (Math.PI / 2D)));
        }
        else if (state.arcAxis == GizmoAxis.Z)
        {
            stack.multiply(RotationAxis.POSITIVE_X.rotation((float) (Math.PI / 2D)));
        }

        renderFanAndRim(stack.peek().getPositionMatrix(), radius, startDeg, sweepDeg, color);
        stack.pop();
    }

    private static void drawViewPie(MatrixStack stack, LightGizmoState state, GizmoHandleLayout.Layout layout)
    {
        float radius = layout.ringRadius * GizmoConstants.VIEW_RING_SCALE;

        stack.push();
        stack.multiply(new Quaternionf().rotationTo(0F, 1F, 0F, state.lastCamDir.x, state.lastCamDir.y, state.lastCamDir.z));
        renderFanAndRim(stack.peek().getPositionMatrix(), radius, state.arcStartU, state.arcSweep, GizmoConstants.COLOR_WHITE);
        stack.pop();
    }

    private static void renderFanAndRim(Matrix4f mat, float radius, float startDeg, float sweepDeg, int color)
    {
        float r = GizmoConstants.colorR(color);
        float g = GizmoConstants.colorG(color);
        float b = GizmoConstants.colorB(color);
        float fanAlpha = 0.25F;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.depthFunc(GL11.GL_ALWAYS);
        RenderSystem.disableCull();

        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        int segments = Math.max(12, (int) (Math.abs(sweepDeg) / 360F * 64F));
        float step = sweepDeg / segments;

        for (int i = 0; i < segments; i++)
        {
            float a1 = (float) Math.toRadians(startDeg + step * i);
            float a2 = (float) Math.toRadians(startDeg + step * (i + 1));

            float x1 = (float) Math.cos(a1) * radius;
            float z1 = (float) Math.sin(a1) * radius;
            float x2 = (float) Math.cos(a2) * radius;
            float z2 = (float) Math.sin(a2) * radius;

            builder.vertex(mat, 0F, 0F, 0F).color(r, g, b, fanAlpha);
            builder.vertex(mat, x1, 0F, z1).color(r, g, b, fanAlpha);
            builder.vertex(mat, x2, 0F, z2).color(r, g, b, fanAlpha);
        }

        BuiltBuffer fanBuilt = builder.endNullable();

        if (fanBuilt != null)
        {
            BufferRenderer.drawWithGlobalProgram(fanBuilt);
        }

        BufferBuilder lineBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);

        lineBuilder.vertex(mat, 0F, 0F, 0F).color(r, g, b, 0.85F);

        for (int i = 0; i <= segments; i++)
        {
            float a = (float) Math.toRadians(startDeg + step * i);

            lineBuilder.vertex(mat, (float) Math.cos(a) * radius, 0F, (float) Math.sin(a) * radius).color(r, g, b, 0.85F);
        }

        lineBuilder.vertex(mat, 0F, 0F, 0F).color(r, g, b, 0.85F);

        BuiltBuffer rimBuilt = lineBuilder.endNullable();

        if (rimBuilt != null)
        {
            BufferRenderer.drawWithGlobalProgram(rimBuilt);
        }
    }
}
