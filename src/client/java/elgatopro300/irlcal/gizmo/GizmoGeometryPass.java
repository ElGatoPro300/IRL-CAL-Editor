package elgatopro300.irlcal.gizmo;

import elgatopro300.irlcal.graphics.CalGlDraw;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import org.lwjgl.opengl.GL11;

/**
 * Low-level OpenGL pass executor for occluded CML 3.0 gizmo handles, frosted trackball sphere,
 * and oriented infinite axis guide lines (ported from CML 3.0 {@code GizmoGeometryPass}).
 */
final class GizmoGeometryPass
{
    private GizmoGeometryPass()
    {}

    /**
     * Renders the gizmo handles using CML 3.0 two-pass depth occlusion (depth-range clear pre-pass
     * + LEQUAL blended pass), frosted trackball sphere, and rotation sweep pie.
     */
    static void drawOccludedGizmo(
        Matrix4fStack stack,
        LightGizmoState state,
        GizmoHandleLayout.Layout layout,
        GizmoSettingsSnapshot settings,
        GizmoRingsPass rings,
        GizmoMeshPrimitives primitives
    )
    {
        float opacity = settings.opacity;
        Matrix4f projection = state.lastProjectionMatrix;

        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_CULL_FACE);

        GL11.glDepthRange(1D, 1D);
        GL11.glDepthFunc(GL11.GL_ALWAYS);
        GL11.glColorMask(false, false, false, false);
        drawAxes(stack, projection, state, layout, settings, rings, primitives, 1F);

        GL11.glDepthRange(0D, 1D);
        GL11.glColorMask(true, true, true, true);
        GL11.glDepthFunc(GL11.GL_LEQUAL);

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        drawAxes(stack, projection, state, layout, settings, rings, primitives, opacity);

        if (layout.showSphere)
        {
            drawFrostedTrackball(stack, state, layout, settings, rings);
        }

        GL11.glDepthMask(false);
        GL11.glDepthFunc(GL11.GL_ALWAYS);
        GizmoPiePass.draw(stack, projection, state, layout);
        GL11.glDepthMask(true);

        GL11.glDepthFunc(GL11.GL_LEQUAL);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);
    }

    /**
     * Renders infinite axis guide lines aligned with the gizmo's coordinate basis while dragging.
     */
    static void drawInfiniteLines(
        Matrix4fStack stack,
        LightGizmoState state,
        GizmoSettingsSnapshot settings,
        GizmoMeshPrimitives primitives,
        Matrix3f basis
    )
    {
        if (!state.dragging || state.activeHandle == GizmoConstants.STENCIL_NONE)
        {
            return;
        }

        GizmoHandle handle = GizmoHandle.byIndex(state.activeHandle);

        if (handle == null || handle.axis == null)
        {
            return;
        }

        float size = 50F * settings.guideLength;
        float t = 0.0025F * settings.guideThickness;
        float alpha = settings.guideOpacity;
        boolean drawX = handle.axis == GizmoAxis.X || handle.axis2 == GizmoAxis.X;
        boolean drawY = handle.axis == GizmoAxis.Y || handle.axis2 == GizmoAxis.Y;
        boolean drawZ = handle.axis == GizmoAxis.Z || handle.axis2 == GizmoAxis.Z;

        stack.pushMatrix();
        stack.mul(new Matrix4f(basis));

        CalGlDraw.ColorBuffer builder = CalGlDraw.beginColor();

        if (drawX)
        {
            fillColoredBox(primitives, builder, stack, -size, -t, -t, size, t, t, GizmoConstants.COLOR_RED, alpha);
        }

        if (drawY)
        {
            fillColoredBox(primitives, builder, stack, -t, -size, -t, t, size, t, GizmoConstants.COLOR_GREEN, alpha);
        }

        if (drawZ)
        {
            fillColoredBox(primitives, builder, stack, -t, -t, -size, t, t, size, GizmoConstants.COLOR_BLUE, alpha);
        }

        if (!builder.isEmpty())
        {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDepthFunc(GL11.GL_ALWAYS);
            builder.draw(GL11.GL_TRIANGLES, state.lastProjectionMatrix, 1F, 1F, 1F, 1F);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
        }

        stack.popMatrix();
    }

    /**
     * Renders scale/range delta progress bar along the active axis.
     */
    static void drawDragProgress(
        Matrix4fStack stack,
        LightGizmoState state,
        GizmoMeshPrimitives primitives
    )
    {
        if (!state.dragProgressActive)
        {
            return;
        }

        float dx = state.dragProgressEnd.x - state.dragProgressStart.x;
        float dy = state.dragProgressEnd.y - state.dragProgressStart.y;
        float dz = state.dragProgressEnd.z - state.dragProgressStart.z;

        if (dx * dx + dy * dy + dz * dz < 1.0E-10F)
        {
            return;
        }

        CalGlDraw.ColorBuffer builder = CalGlDraw.beginColor();
        float t = 0.006F * state.lastDistanceScale * 2F;

        primitives.fillBoxTo(
            builder,
            stack,
            state.dragProgressStart.x,
            state.dragProgressStart.y,
            state.dragProgressStart.z,
            state.dragProgressEnd.x,
            state.dragProgressEnd.y,
            state.dragProgressEnd.z,
            t,
            1F,
            1F,
            1F,
            0.9F
        );

        builder.draw(GL11.GL_TRIANGLES, state.lastProjectionMatrix, 1F, 1F, 1F, 1F);
    }

    private static void drawAxes(
        Matrix4fStack stack,
        Matrix4f projection,
        LightGizmoState state,
        GizmoHandleLayout.Layout layout,
        GizmoSettingsSnapshot settings,
        GizmoRingsPass rings,
        GizmoMeshPrimitives primitives,
        float passOpacity
    )
    {
        if (layout.showRotate)
        {
            boolean constrained = state.dragging && layout.active != null && layout.active.op == GizmoHandle.Op.ROTATE;

            GizmoHandleLayout.collectRings(layout, new GizmoHandleLayout.RingSink()
            {
                @Override
                public void ring(GizmoHandle handle, GizmoAxis axis, float radius, float ringThickness, int baseColor)
                {
                    int col = state.resolveHandleColor(handle.index, baseColor);

                    rings.drawOccluded(
                        stack,
                        projection,
                        axis,
                        radius,
                        ringThickness,
                        dimmed(GizmoConstants.colorR(col), constrained),
                        dimmed(GizmoConstants.colorG(col), constrained),
                        dimmed(GizmoConstants.colorB(col), constrained),
                        passOpacity,
                        settings
                    );
                }

                @Override
                public void viewRing(GizmoHandle handle, int baseColor)
                {
                    int col = state.resolveHandleColor(handle.index, baseColor);
                    float alpha = GizmoConstants.colorA(col) * passOpacity * (constrained ? 0.35F : 1F);
                    float thickness = GizmoHandleLayout.RING_THICKNESS_FACTOR * layout.scale * layout.thickness;
                    float radius = layout.ringRadius * GizmoConstants.VIEW_RING_SCALE;

                    rings.drawBillboard(stack, projection, radius, thickness, GizmoConstants.colorR(col), GizmoConstants.colorG(col), GizmoConstants.colorB(col), alpha);
                }
            });
        }

        CalGlDraw.ColorBuffer builder = null;

        if (layout.showsBoxes())
        {
            final CalGlDraw.ColorBuffer b = CalGlDraw.beginColor();
            builder = b;

            GizmoHandleLayout.collectHandles(layout, new GizmoHandleLayout.HandleSink()
            {
                @Override
                public void box(GizmoHandle handle, float x1, float y1, float z1, float x2, float y2, float z2, int baseColor)
                {
                    int col = state.resolveHandleColor(handle.index, baseColor);
                    float alpha = isPlaneHandle(handle) ? state.pickPlaneAlpha(handle.index) : GizmoConstants.colorA(col);

                    fillColoredBox(primitives, b, stack, x1, y1, z1, x2, y2, z2, col, alpha);
                }

                @Override
                public void cone(GizmoHandle handle, float apexX, float apexY, float apexZ, float baseX, float baseY, float baseZ, float radius, int segments, int baseColor)
                {
                    int col = state.resolveHandleColor(handle.index, baseColor);

                    primitives.cone(
                        b,
                        stack,
                        apexX,
                        apexY,
                        apexZ,
                        baseX,
                        baseY,
                        baseZ,
                        radius,
                        segments,
                        GizmoConstants.colorR(col),
                        GizmoConstants.colorG(col),
                        GizmoConstants.colorB(col),
                        GizmoConstants.colorA(col)
                    );
                }
            });
        }

        if (layout.active == null && !layout.showMove && !(layout.showScale && !layout.showMove))
        {
            float centreHalf = GizmoHandleLayout.idleCentreHalf(layout);

            if (builder == null)
            {
                builder = CalGlDraw.beginColor();
            }

            fillColoredBox(primitives, builder, stack, -centreHalf, -centreHalf, -centreHalf, centreHalf, centreHalf, centreHalf, GizmoConstants.COLOR_WHITE, 1F);
        }

        if (builder != null && !builder.isEmpty())
        {
            builder.draw(GL11.GL_TRIANGLES, projection, 1F, 1F, 1F, passOpacity);
        }
    }

    private static void drawFrostedTrackball(
        Matrix4fStack stack,
        LightGizmoState state,
        GizmoHandleLayout.Layout layout,
        GizmoSettingsSnapshot settings,
        GizmoRingsPass rings
    )
    {
        float baseRing = GizmoConstants.RING_RADIUS_BASE * layout.scale;
        float trackballRadius = GizmoHandleLayout.trackballRadius(layout.mode, layout, settings);

        if (baseRing <= 1.0E-6F || trackballRadius <= 1.0E-6F)
        {
            return;
        }

        boolean lit = state.activeHandle == GizmoConstants.STENCIL_TRACKBALL
            || (state.activeHandle == GizmoConstants.STENCIL_NONE && state.hoveredHandle == GizmoConstants.STENCIL_TRACKBALL);
        float alpha = lit ? 0.48F : 0.14F;
        float shade = lit ? 1F : 0.92F;

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);
        rings.drawSphere(
            stack,
            state.lastProjectionMatrix,
            layout.scale,
            shade,
            shade,
            shade,
            alpha * settings.opacity,
            trackballRadius / baseRing
        );

        if (lit)
        {
            stack.pushMatrix();
            Vector3f toCam = new Vector3f(state.lastCamDir).normalize();
            stack.rotate(new Quaternionf().rotationTo(0F, 1F, 0F, toCam.x, toCam.y, toCam.z));
            rings.drawBillboard(stack, state.lastProjectionMatrix, trackballRadius * 1.02F, 0.008F * layout.scale * layout.thickness, 1F, 1F, 1F, 0.75F * settings.opacity);
            stack.popMatrix();
        }

        GL11.glDepthMask(true);
    }

    private static void fillColoredBox(
        GizmoMeshPrimitives primitives,
        CalGlDraw.ColorBuffer builder,
        Matrix4f mat,
        float x1,
        float y1,
        float z1,
        float x2,
        float y2,
        float z2,
        int argb,
        float alpha
    )
    {
        primitives.fillBox(
            builder,
            mat,
            x1,
            y1,
            z1,
            x2,
            y2,
            z2,
            GizmoConstants.colorR(argb),
            GizmoConstants.colorG(argb),
            GizmoConstants.colorB(argb),
            alpha
        );
    }

    private static boolean isPlaneHandle(GizmoHandle handle)
    {
        return handle == GizmoHandle.MOVE_XZ
            || handle == GizmoHandle.MOVE_XY
            || handle == GizmoHandle.MOVE_ZY
            || handle == GizmoHandle.SCALE_XZ
            || handle == GizmoHandle.SCALE_XY
            || handle == GizmoHandle.SCALE_ZY;
    }

    private static float dimmed(float channel, boolean constrained)
    {
        return constrained ? channel * 0.25F + 0.3F : channel;
    }
}
