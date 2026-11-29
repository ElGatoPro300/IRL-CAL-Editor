package elgatopro300.cal_lights.gizmo;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;

import org.lwjgl.opengl.GL11;

/**
 * Low-level OpenGL pass executor for occluded CML 3.0 gizmo handles, frosted trackball sphere,
 * and oriented infinite axis guide lines (ported from CML 3.0 {@code GizmoGeometryPass}).
 */
final class GizmoGeometryPass
{
    private GizmoGeometryPass()
    {
    }

    /**
     * Renders the gizmo handles using CML 3.0 two-pass depth occlusion (depth-range clear pre-pass
     * + LEQUAL blended pass), frosted trackball sphere, and rotation sweep pie.
     */
    static void drawOccludedGizmo(
        MatrixStack stack,
        LightGizmoState state,
        GizmoHandleLayout.Layout layout,
        GizmoSettingsSnapshot settings,
        GizmoRingsPass rings,
        GizmoMeshPrimitives primitives
    )
    {
        float opacity = settings.opacity;

        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableCull();

        GL11.glDepthRange(1D, 1D);
        RenderSystem.depthFunc(GL11.GL_ALWAYS);
        RenderSystem.colorMask(false, false, false, false);
        drawAxes(stack, state, layout, settings, rings, primitives, 1F);

        GL11.glDepthRange(0D, 1D);
        RenderSystem.colorMask(true, true, true, true);
        RenderSystem.depthFunc(GL11.GL_LEQUAL);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1F, 1F, 1F, opacity);
        drawAxes(stack, state, layout, settings, rings, primitives, opacity);

        if (layout.showSphere)
        {
            drawFrostedTrackball(stack, state, layout, settings, rings);
        }

        RenderSystem.depthMask(false);
        RenderSystem.depthFunc(GL11.GL_ALWAYS);
        RenderSystem.setShaderColor(1F, 1F, 1F, opacity);
        GizmoPiePass.draw(stack, state, layout);
        RenderSystem.depthMask(true);

        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.disableDepthTest();
        RenderSystem.enableCull();
    }

    /**
     * Renders infinite axis guide lines aligned with the gizmo's coordinate basis while dragging.
     */
    static void drawInfiniteLines(
        MatrixStack stack,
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

        stack.push();

        Matrix4f mat = stack.peek().getPositionMatrix();
        Vector3f translation = mat.getTranslation(new Vector3f());

        mat.set(new Matrix4f(basis).setTranslation(translation));

        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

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

        BuiltBuffer built = builder.endNullable();

        if (built != null)
        {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
            RenderSystem.depthFunc(GL11.GL_ALWAYS);
            BufferRenderer.drawWithGlobalProgram(built);
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
        }

        stack.pop();
    }

    /**
     * Renders scale/range delta progress bar along the active axis.
     */
    static void drawDragProgress(
        MatrixStack stack,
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

        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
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

        BuiltBuffer built = builder.endNullable();

        if (built != null)
        {
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            BufferRenderer.drawWithGlobalProgram(built);
        }
    }

    private static void drawAxes(
        MatrixStack stack,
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
                        axis,
                        radius,
                        ringThickness,
                        dimmed(GizmoConstants.colorR(col), constrained),
                        dimmed(GizmoConstants.colorG(col), constrained),
                        dimmed(GizmoConstants.colorB(col), constrained),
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

                    rings.drawBillboard(stack, radius, thickness, GizmoConstants.colorR(col), GizmoConstants.colorG(col), GizmoConstants.colorB(col), alpha);
                }
            });
        }

        BufferBuilder builder = null;
        boolean building = false;

        if (layout.showsBoxes())
        {
            builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
            building = true;

            final BufferBuilder b = builder;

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

            if (!building)
            {
                builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
                building = true;
            }

            fillColoredBox(primitives, builder, stack, -centreHalf, -centreHalf, -centreHalf, centreHalf, centreHalf, centreHalf, GizmoConstants.COLOR_WHITE, 1F);
        }

        if (building && builder != null)
        {
            BuiltBuffer built = builder.endNullable();

            if (built != null)
            {
                RenderSystem.setShaderColor(1F, 1F, 1F, passOpacity);
                RenderSystem.setShader(GameRenderer::getPositionColorProgram);
                BufferRenderer.drawWithGlobalProgram(built);
            }
        }
    }

    private static void drawFrostedTrackball(
        MatrixStack stack,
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

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        rings.drawSphere(
            stack.peek().getPositionMatrix(),
            RenderSystem.getProjectionMatrix(),
            layout.scale,
            shade,
            shade,
            shade,
            alpha * settings.opacity,
            trackballRadius / baseRing
        );

        if (lit)
        {
            stack.push();
            Vector3f toCam = new Vector3f(state.lastCamDir).normalize();
            stack.multiply(new Quaternionf().rotationTo(0F, 1F, 0F, toCam.x, toCam.y, toCam.z));
            rings.drawBillboard(stack, trackballRadius * 1.02F, 0.008F * layout.scale * layout.thickness, 1F, 1F, 1F, 0.75F * settings.opacity);
            stack.pop();
        }

        RenderSystem.depthMask(true);
    }

    private static void fillColoredBox(
        GizmoMeshPrimitives primitives,
        BufferBuilder builder,
        MatrixStack stack,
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
            stack,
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
