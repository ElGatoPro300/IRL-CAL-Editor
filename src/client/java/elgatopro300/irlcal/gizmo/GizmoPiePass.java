package elgatopro300.irlcal.gizmo;

import elgatopro300.irlcal.graphics.CalGlDraw;

import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;

import org.lwjgl.opengl.GL11;

/**
 * Sweep pie visualization rendered during active rotation drags (ported from CML 3.0 {@code GizmoPie}).
 */
public final class GizmoPiePass
{
    private GizmoPiePass()
    {}

    /**
     * Draws the translucent angular sweep pie and outline arc on top of the gizmo during rotation.
     */
    public static void draw(
        Matrix4fStack stack,
        Matrix4f projection,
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
            drawViewPie(stack, projection, state, layout);
        }
        else
        {
            drawAxisPie(stack, projection, state, layout);
        }
    }

    private static void drawAxisPie(Matrix4fStack stack, Matrix4f projection, LightGizmoState state, GizmoHandleLayout.Layout layout)
    {
        float radius = layout.ringRadius;
        float startDeg = state.arcStartU;
        float sweepDeg = state.arcSweep;
        int color = state.arcAxis == GizmoAxis.X
            ? GizmoConstants.COLOR_RED
            : (state.arcAxis == GizmoAxis.Y ? GizmoConstants.COLOR_GREEN : GizmoConstants.COLOR_BLUE);

        stack.pushMatrix();

        if (state.arcAxis == GizmoAxis.X)
        {
            stack.rotate(new Quaternionf().rotationZ((float) (Math.PI / 2D)));
        }
        else if (state.arcAxis == GizmoAxis.Z)
        {
            stack.rotate(new Quaternionf().rotationX((float) (Math.PI / 2D)));
        }

        renderFanAndRim(stack, projection, radius, startDeg, sweepDeg, color);
        stack.popMatrix();
    }

    private static void drawViewPie(Matrix4fStack stack, Matrix4f projection, LightGizmoState state, GizmoHandleLayout.Layout layout)
    {
        float radius = layout.ringRadius * GizmoConstants.VIEW_RING_SCALE;

        stack.pushMatrix();
        stack.rotate(new Quaternionf().rotationTo(0F, 1F, 0F, state.lastCamDir.x, state.lastCamDir.y, state.lastCamDir.z));
        renderFanAndRim(stack, projection, radius, state.arcStartU, state.arcSweep, GizmoConstants.COLOR_WHITE);
        stack.popMatrix();
    }

    private static void renderFanAndRim(Matrix4f mat, Matrix4f projection, float radius, float startDeg, float sweepDeg, int color)
    {
        float r = GizmoConstants.colorR(color);
        float g = GizmoConstants.colorG(color);
        float b = GizmoConstants.colorB(color);
        float fanAlpha = 0.25F;

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthFunc(GL11.GL_ALWAYS);
        GL11.glDisable(GL11.GL_CULL_FACE);

        CalGlDraw.ColorBuffer fan = CalGlDraw.beginColor();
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

            fan.vertex(mat, 0F, 0F, 0F, r, g, b, fanAlpha);
            fan.vertex(mat, x1, 0F, z1, r, g, b, fanAlpha);
            fan.vertex(mat, x2, 0F, z2, r, g, b, fanAlpha);
        }

        fan.draw(GL11.GL_TRIANGLES, projection, 1F, 1F, 1F, 1F);

        CalGlDraw.ColorBuffer rim = CalGlDraw.beginColor();

        rim.vertex(mat, 0F, 0F, 0F, r, g, b, 0.85F);

        for (int i = 0; i <= segments; i++)
        {
            float a = (float) Math.toRadians(startDeg + step * i);

            rim.vertex(mat, (float) Math.cos(a) * radius, 0F, (float) Math.sin(a) * radius, r, g, b, 0.85F);
        }

        rim.vertex(mat, 0F, 0F, 0F, r, g, b, 0.85F);
        rim.draw(GL11.GL_LINE_STRIP, projection, 1F, 1F, 1F, 1F);
    }
}
