package elgatopro300.irlcal.gizmo;

import elgatopro300.irlcal.graphics.CalGlDraw;
import elgatopro300.irlcal.math.GizmoGeometryMath;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

import org.lwjgl.opengl.GL11;

/**
 * VBO-backed renderer for the round gizmo parts: occluded/tapered XYZ rotation arcs,
 * camera-facing view ring, and frosted trackball sphere (ported from CML 3.0 {@code GizmoRings}).
 */
public class GizmoRingsPass
{
    private static final float RING_TAPER_DEGREES = 22F;
    private static final Matrix4fStack IDENTITY = new Matrix4fStack(4);

    private final GizmoMeshPrimitives primitives;
    private final ArcSlot[] arcSlots = { new ArcSlot(), new ArcSlot(), new ArcSlot() };
    private final Vector2f arcScratch = new Vector2f();

    private CalGlDraw.Mesh ringMesh;
    private CalGlDraw.Mesh sphereMesh;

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

        Matrix4f matrix = new Matrix4f(modelView);

        if (radiusScale != 1F)
        {
            matrix.scale(radiusScale, radiusScale, radiusScale);
        }

        this.sphereMesh.draw(matrix, projection, r, g, b, a);
    }

    /**
     * Draws an axis rotation ring clipped to its camera-facing visible arc with tapered ends
     * (or full 360 degrees when enabled in settings).
     */
    public void drawOccluded(
        Matrix4fStack stack,
        Matrix4f projection,
        GizmoAxis axis,
        float radius,
        float thickness,
        float r,
        float g,
        float b,
        float a,
        GizmoSettingsSnapshot settings
    )
    {
        Vector3f camLocal = computeLocalCamera(stack);

        GizmoGeometryMath.visibleArc(camLocal, axis, settings, this.arcScratch);

        ArcSlot slot = this.arcSlots[axis.ordinal()];

        if (slot.mesh == null
            || Float.compare(slot.radius, radius) != 0
            || Float.compare(slot.thickness, thickness) != 0
            || Float.compare(slot.start, this.arcScratch.x) != 0
            || Float.compare(slot.sweep, this.arcScratch.y) != 0)
        {
            if (slot.mesh != null)
            {
                slot.mesh.close();
            }

            CalGlDraw.ColorBuffer builder = CalGlDraw.beginColor();
            float taper = this.arcScratch.y < 360F ? RING_TAPER_DEGREES : 0F;

            IDENTITY.clear();
            this.primitives.arc3D(builder, IDENTITY, GizmoAxis.Y, radius, thickness, 1F, 1F, 1F, 1F, this.arcScratch.x, this.arcScratch.y, 64, 12, taper);
            slot.mesh = builder.toMesh(GL11.GL_TRIANGLES);
            slot.radius = radius;
            slot.thickness = thickness;
            slot.start = this.arcScratch.x;
            slot.sweep = this.arcScratch.y;
        }

        Matrix4f matrix = new Matrix4f(stack);

        if (axis == GizmoAxis.X)
        {
            matrix.rotateZ((float) (Math.PI / 2D));
        }
        else if (axis == GizmoAxis.Z)
        {
            matrix.rotateX((float) (Math.PI / 2D));
        }

        slot.mesh.draw(matrix, projection, r, g, b, a);
    }

    /**
     * Draws the outer camera-facing gray view rotation ring using a cached full-circle VBO.
     */
    public void drawBillboard(Matrix4fStack stack, Matrix4f projection, float radius, float thickness, float r, float g, float b, float a)
    {
        this.ensureViewRing(radius, thickness);

        stack.pushMatrix();

        Vector3f toCamera = computeLocalCamera(stack);

        if (toCamera.lengthSquared() > 1.0E-8F)
        {
            toCamera.normalize();
            stack.rotate(new Quaternionf().rotationTo(0F, 1F, 0F, toCamera.x, toCamera.y, toCamera.z));
        }

        this.ringMesh.draw(stack, projection, r, g, b, a);
        stack.popMatrix();
    }

    private void ensureSphere(float axesScale)
    {
        if (this.sphereMesh == null || Float.compare(axesScale, this.lastSphereScale) != 0)
        {
            if (this.sphereMesh != null)
            {
                this.sphereMesh.close();
            }

            float radius = GizmoConstants.RING_RADIUS_BASE * axesScale;
            CalGlDraw.ColorBuffer builder = CalGlDraw.beginColor();

            IDENTITY.clear();
            this.primitives.sphere(builder, IDENTITY, radius, 24, 24, 1F, 1F, 1F, 1F);
            this.sphereMesh = builder.toMesh(GL11.GL_TRIANGLES);
            this.lastSphereScale = axesScale;
        }
    }

    private void ensureViewRing(float radius, float thickness)
    {
        if (this.ringMesh != null
            && Float.compare(radius, this.lastViewRadius) == 0
            && Float.compare(thickness, this.lastViewThickness) == 0)
        {
            return;
        }

        if (this.ringMesh != null)
        {
            this.ringMesh.close();
        }

        CalGlDraw.ColorBuffer builder = CalGlDraw.beginColor();

        IDENTITY.clear();
        this.primitives.arc3D(builder, IDENTITY, GizmoAxis.Y, radius, thickness, 1F, 1F, 1F, 1F, 0F, 360F, 64, 10, 0F);
        this.ringMesh = builder.toMesh(GL11.GL_TRIANGLES);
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
        CalGlDraw.Mesh mesh;
        float radius = -1F;
        float thickness;
        float start;
        float sweep;
    }
}
