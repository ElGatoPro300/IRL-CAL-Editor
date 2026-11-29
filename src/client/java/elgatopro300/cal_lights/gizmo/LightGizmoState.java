package elgatopro300.cal_lights.gizmo;

import elgatopro300.cal_lights.manager.LightInstance;

import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;

/**
 * Pure Java scoped state for the 3D light gizmo controller and renderer.
 */
public class LightGizmoState
{
    public final Matrix4f lastProjectionMatrix = new Matrix4f();
    public final Matrix4f capturedModelView = new Matrix4f();
    public final Vector3f lastCamDir = new Vector3f(0F, 1F, 0F);
    public final Vector3f dragProgressStart = new Vector3f();
    public final Vector3f dragProgressEnd = new Vector3f();

    public boolean renderLightIcons = true;
    public boolean snapToGrid;

    public LightInstance selectedLight;
    public LightGizmo.Mode mode = LightGizmo.Mode.COMBINED;

    public int activeHandle = GizmoConstants.STENCIL_NONE;
    public int hoveredHandle = GizmoConstants.STENCIL_NONE;
    public boolean dragging;
    public boolean captured;

    public float lastSx = 1F;
    public float lastSy = 1F;
    public float lastSz = 1F;

    public Vector3d dragStartMousePos;
    public double dragStartMouseAngle;
    public double dragStart3DAngle;
    public Vector3d dragStartLightPos;
    public float dragStartRadius = 6F;
    public float dragStartDistance = 12F;

    public boolean arcActive;
    public boolean arcView;
    public LightGizmo.Axis arcAxis = LightGizmo.Axis.Y;
    public float arcStartU;
    public float arcSweep;

    public boolean dragProgressActive;

    public void resetInteraction()
    {
        this.activeHandle = GizmoConstants.STENCIL_NONE;
        this.hoveredHandle = GizmoConstants.STENCIL_NONE;
        this.dragging = false;
        this.arcActive = false;
        this.dragProgressActive = false;
    }

    public boolean showHandle(int handleId)
    {
        return this.activeHandle == GizmoConstants.STENCIL_NONE || this.activeHandle == handleId;
    }

    public float[] pickColor(int handleId, float[] idle, float[] hover)
    {
        if (this.activeHandle == handleId)
        {
            return GizmoConstants.COLOR_ACTIVE;
        }

        if (this.activeHandle == GizmoConstants.STENCIL_NONE && this.hoveredHandle == handleId)
        {
            return hover;
        }

        return idle;
    }

    public float pickPlaneAlpha(int handleId)
    {
        if (this.activeHandle == handleId)
        {
            return GizmoConstants.PLANE_ALPHA_ACTIVE;
        }

        if (this.activeHandle == GizmoConstants.STENCIL_NONE && this.hoveredHandle == handleId)
        {
            return GizmoConstants.PLANE_ALPHA_HOVER;
        }

        return GizmoConstants.PLANE_ALPHA_IDLE;
    }
}
