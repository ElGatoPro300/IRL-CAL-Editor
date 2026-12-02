package elgatopro300.irlcal.gizmo;

import elgatopro300.irlcal.manager.LightInstance;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;

/**
 * Pure Domain scoped state for the 3D light gizmo, handle interaction, and active modal gestures.
 */
public class LightGizmoState
{
    public final Matrix4f lastProjectionMatrix = new Matrix4f();
    public final Matrix4f capturedModelView = new Matrix4f();
    public final Matrix3f currentBasis = new Matrix3f();
    public final Matrix3f dragStartBasis = new Matrix3f();
    public final Vector3f lastCamDir = new Vector3f(0F, 1F, 0F);
    public final Vector3f dragProgressStart = new Vector3f();
    public final Vector3f dragProgressEnd = new Vector3f();
    public final StringBuilder numericBuffer = new StringBuilder();

    public boolean renderLightIcons = true;
    public boolean snapToGrid;

    public LightInstance selectedLight;
    public GizmoMode mode = GizmoMode.COMBINED;
    public GizmoSpace space = GizmoSpace.GLOBAL;

    public int activeHandle = GizmoConstants.STENCIL_NONE;
    public int hoveredHandle = GizmoConstants.STENCIL_NONE;
    public boolean dragging;
    public boolean modalGesture;
    public boolean finePrecision;
    public boolean captured;

    public float lastDistanceScale = 1F;
    public float lastSx = 1F;
    public float lastSy = 1F;
    public float lastSz = 1F;

    public double dragStartMouseX;
    public double dragStartMouseY;
    public double lastMouseX;
    public double lastMouseY;
    public Vector3d dragStartMousePos;
    public double dragStartMouseAngle;
    public double dragStart3DAngle;

    public Vector3d dragStartLightPos;
    public final Quaternionf dragStartQuat = new Quaternionf();
    public float dragTotalAngle;
    public float dragStartRx;
    public float dragStartRy;
    public float dragStartRz;
    public float dragStartDx;
    public float dragStartDy;
    public float dragStartDz;
    public float dragStartRadius = 6F;
    public float dragStartDistance = 12F;

    public boolean arcActive;
    public boolean arcView;
    public GizmoAxis arcAxis = GizmoAxis.Y;
    public float arcStartU;
    public float arcSweep;

    public boolean dragProgressActive;

    /**
     * Resets all interactive drag and gesture fields without discarding user mode/space selection.
     */
    public void resetInteraction()
    {
        this.activeHandle = GizmoConstants.STENCIL_NONE;
        this.hoveredHandle = GizmoConstants.STENCIL_NONE;
        this.dragging = false;
        this.modalGesture = false;
        this.finePrecision = false;
        this.arcActive = false;
        this.arcView = false;
        this.arcSweep = 0F;
        this.dragProgressActive = false;
        this.numericBuffer.setLength(0);
    }

    /**
     * Returns whether the given handle should render according to hide-inactive preference.
     */
    public boolean showHandle(int handleId, GizmoSettingsSnapshot settings)
    {
        if (settings != null && !settings.hideInactiveHandles)
        {
            return true;
        }

        return this.activeHandle == GizmoConstants.STENCIL_NONE || this.activeHandle == handleId;
    }

    /**
     * Resolves whether an ARGB color should brighten on hover or turn white while active.
     */
    public int resolveHandleColor(int handleId, int baseArgb)
    {
        if (this.activeHandle == handleId)
        {
            return GizmoConstants.COLOR_WHITE;
        }

        if (this.activeHandle == GizmoConstants.STENCIL_NONE && this.hoveredHandle == handleId)
        {
            int r = Math.min(255, Math.round(((baseArgb >> 16) & 0xFF) * 1.25F + 25F));
            int g = Math.min(255, Math.round(((baseArgb >> 8) & 0xFF) * 1.25F + 25F));
            int b = Math.min(255, Math.round((baseArgb & 0xFF) * 1.25F + 25F));

            return (baseArgb & 0xFF000000) | (r << 16) | (g << 8) | b;
        }

        return baseArgb;
    }

    /**
     * Computes plane fill opacity for idle, hovered, and active states.
     */
    public float pickPlaneAlpha(int handleId)
    {
        if (this.activeHandle == handleId)
        {
            return 0.95F;
        }

        if (this.activeHandle == GizmoConstants.STENCIL_NONE && this.hoveredHandle == handleId)
        {
            return 0.80F;
        }

        return 0.55F;
    }

    /**
     * Returns true when a numeric value has been typed during the current modal gesture.
     */
    public boolean isNumericActive()
    {
        return this.numericBuffer.length() > 0;
    }
}
