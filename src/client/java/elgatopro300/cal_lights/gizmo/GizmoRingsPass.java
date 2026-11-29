package elgatopro300.cal_lights.gizmo;

import elgatopro300.cal_lights.math.GizmoGeometryMath;

import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;

/**
 * VBO-backed renderer for the round gizmo parts: occluded/tapered XYZ rotation arcs,
 * camera-facing view ring, and frosted trackball sphere (ported from CML 3.0 {@code GizmoRings}).
 */
public class GizmoRingsPass
{
    private static final float RING_TAPER_DEGREES = 22F;
    private static final MatrixStack IDENTITY = new MatrixStack();

    private final GizmoMeshPrimitives primitives;
    private final ArcSlot[] arcSlots = { new ArcSlot(), new ArcSlot(), new ArcSlot() };
    private final Vector2f arcScratch = new Vector2f();

    private VertexBuffer ringVbo;
    private VertexBuffer sphereVbo;

    private float lastSphereScale = -1F;
    private float lastViewRadius = -1F;
    private float lastViewThickness = -1F;

    public GizmoRingsPass(GizmoMeshPrimitives primitives)
    {
        this.primitives = primitives;
    }

    /**
     * Draws the frosted trackball sphere scaled relative to {@code 0.22F * axesScale}.
     */
    public void drawSphere(Matrix4f modelView, Matrix4f projection, float axesScale, float r, float g, float b, float a, float radiusScale)
    {
        this.ensureSphere(axesScale);

        float[] shaderColor = RenderSystem.getShaderColor();
        float pr = shaderColor[0];
        float pg = shaderColor[1];
        float pb = shaderColor[2];
        float pa = shaderColor[3];

        Matrix4f matrix = new Matrix4f(modelView);

        if (radiusScale != 1F)
        {
            matrix.scale(radiusScale, radiusScale, radiusScale);
        }

        RenderSystem.setShaderColor(r, g, b, a);
        this.sphereVbo.bind();
        this.sphereVbo.draw(matrix, projection, GameRenderer.getPositionColorProgram());
        VertexBuffer.unbind();
        RenderSystem.setShaderColor(pr, pg, pb, pa);
    }

    /**
     * Draws an axis rotation ring clipped to its camera-facing visible arc with tapered ends
     * (or full 360 degrees when enabled in settings).
     */
    public void drawOccluded(
        MatrixStack stack,
        GizmoAxis axis,
        float radius,
        float thickness,
        float r,
        float g,
        float b,
        GizmoSettingsSnapshot settings
    )
    {
        Vector3f camLocal = computeLocalCamera(stack.peek().getPositionMatrix());

        GizmoGeometryMath.visibleArc(camLocal, axis, settings, this.arcScratch);

        ArcSlot slot = this.arcSlots[axis.ordinal()];

        if (slot.vbo == null
            || Float.compare(slot.radius, radius) != 0
            || Float.compare(slot.thickness, thickness) != 0
            || Float.compare(slot.start, this.arcScratch.x) != 0
            || Float.compare(slot.sweep, this.arcScratch.y) != 0)
        {
            if (slot.vbo == null)
            {
                slot.vbo = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
            }

            BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
            float taper = this.arcScratch.y < 360F ? RING_TAPER_DEGREES : 0F;

            this.primitives.arc3D(builder, IDENTITY, GizmoAxis.Y, radius, thickness, 1F, 1F, 1F, 1F, this.arcScratch.x, this.arcScratch.y, 64, 12, taper);
            slot.vbo.bind();
            slot.vbo.upload(builder.end());
            VertexBuffer.unbind();

            slot.radius = radius;
            slot.thickness = thickness;
            slot.start = this.arcScratch.x;
            slot.sweep = this.arcScratch.y;
        }

        Matrix4f matrix = new Matrix4f(stack.peek().getPositionMatrix());

        if (axis == GizmoAxis.X)
        {
            matrix.rotateZ((float) (Math.PI / 2D));
        }
        else if (axis == GizmoAxis.Z)
        {
            matrix.rotateX((float) (Math.PI / 2D));
        }

        float[] shaderColor = RenderSystem.getShaderColor();
        float pr = shaderColor[0];
        float pg = shaderColor[1];
        float pb = shaderColor[2];
        float pa = shaderColor[3];

        RenderSystem.setShaderColor(r, g, b, pa);
        slot.vbo.bind();
        slot.vbo.draw(matrix, RenderSystem.getProjectionMatrix(), GameRenderer.getPositionColorProgram());
        VertexBuffer.unbind();
        RenderSystem.setShaderColor(pr, pg, pb, pa);
    }

    /**
     * Draws the outer camera-facing gray view rotation ring using a cached full-circle VBO.
     */
    public void drawBillboard(MatrixStack stack, float radius, float thickness, float r, float g, float b, float a)
    {
        this.ensureViewRing(radius, thickness);

        stack.push();

        Matrix4f matrix = stack.peek().getPositionMatrix();
        Vector3f toCamera = computeLocalCamera(matrix);

        if (toCamera.lengthSquared() > 1.0E-8F)
        {
            toCamera.normalize();
            stack.multiply(new Quaternionf().rotationTo(0F, 1F, 0F, toCamera.x, toCamera.y, toCamera.z));
        }

        float[] shaderColor = RenderSystem.getShaderColor();
        float pr = shaderColor[0];
        float pg = shaderColor[1];
        float pb = shaderColor[2];
        float pa = shaderColor[3];

        RenderSystem.setShaderColor(r, g, b, a);
        this.ringVbo.bind();
        this.ringVbo.draw(stack.peek().getPositionMatrix(), RenderSystem.getProjectionMatrix(), GameRenderer.getPositionColorProgram());
        VertexBuffer.unbind();
        RenderSystem.setShaderColor(pr, pg, pb, pa);

        stack.pop();
    }

    private void ensureSphere(float axesScale)
    {
        if (this.sphereVbo == null || Float.compare(axesScale, this.lastSphereScale) != 0)
        {
            if (this.sphereVbo != null)
            {
                this.sphereVbo.close();
            }

            this.sphereVbo = new VertexBuffer(VertexBuffer.Usage.STATIC);

            float radius = GizmoConstants.RING_RADIUS_BASE * axesScale;
            BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

            this.primitives.sphere(builder, IDENTITY, radius, 24, 24, 1F, 1F, 1F, 1F);
            this.sphereVbo.bind();
            this.sphereVbo.upload(builder.end());
            VertexBuffer.unbind();

            this.lastSphereScale = axesScale;
        }
    }

    private void ensureViewRing(float radius, float thickness)
    {
        if (this.ringVbo != null
            && Float.compare(radius, this.lastViewRadius) == 0
            && Float.compare(thickness, this.lastViewThickness) == 0)
        {
            return;
        }

        if (this.ringVbo != null)
        {
            this.ringVbo.close();
        }

        this.ringVbo = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);

        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        this.primitives.arc3D(builder, IDENTITY, GizmoAxis.Y, radius, thickness, 1F, 1F, 1F, 1F, 0F, 360F, 64, 10, 0F);
        this.ringVbo.bind();
        this.ringVbo.upload(builder.end());
        VertexBuffer.unbind();

        this.lastViewRadius = radius;
        this.lastViewThickness = thickness;
    }

    private static Vector3f computeLocalCamera(Matrix4f modelViewMatrix)
    {
        Vector3f cam = modelViewMatrix.getTranslation(new Vector3f()).negate();
        Matrix3f inv = modelViewMatrix.get3x3(new Matrix3f());

        if (Float.isFinite(inv.determinant()) && Math.abs(inv.determinant()) > 1.0E-8F)
        {
            inv.invert().transform(cam);
        }

        return cam;
    }

    private static class ArcSlot
    {
        VertexBuffer vbo;
        float radius = -1F;
        float thickness;
        float start;
        float sweep;
    }
}
