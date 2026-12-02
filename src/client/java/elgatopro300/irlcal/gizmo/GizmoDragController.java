package elgatopro300.irlcal.gizmo;

import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.UndoManager;
import elgatopro300.irlcal.math.GizmoGeometryMath;
import elgatopro300.irlcal.math.GizmoRayMath;

import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector2d;
import org.joml.Vector3d;
import org.joml.Vector3f;

/**
 * Pure Domain controller executing CML 3.0 drag strategies (translate, screen move, ring rotate,
 * trackball, view rotate, scale/range) and modal G/R/S + X/Y/Z + numeric gestures.
 * Zero Minecraft or OpenGL imports.
 */
public final class GizmoDragController
{
    private static final float TRACKBALL_SENSITIVITY = 0.4F;
    private static final float FINE_FACTOR = 0.1F;

    private GizmoDragController()
    {
    }

    /**
     * Captures the initial light snapshot and drag basis when starting a handle or modal gesture.
     */
    public static void beginDrag(
        LightGizmoState state,
        int handleId,
        boolean modal,
        Vector3d rayStart,
        Vector3d rayDir,
        Vector3f camForward,
        Vector2d lightScreenCenter,
        double mouseX,
        double mouseY
    )
    {
        LightInstance selected = state.selectedLight;

        if (selected == null)
        {
            return;
        }

        if (!state.dragging)
        {
            UndoManager.pushState();
            snapshotStartValues(state, selected);
        }

        state.activeHandle = handleId;
        state.dragging = true;
        state.modalGesture = modal;
        state.dragStartMouseX = mouseX;
        state.dragStartMouseY = mouseY;
        state.lastMouseX = mouseX;
        state.lastMouseY = mouseY;
        state.dragStartBasis.set(GizmoGeometryMath.basisForLight(selected, state.space));
        state.arcActive = false;
        state.arcSweep = 0F;
        state.dragProgressActive = false;

        if (GizmoConstants.isTranslateHandle(handleId))
        {
            state.dragStartMousePos = projectTranslateHandle(state, handleId, rayStart, rayDir, camForward);
        }
        else if (GizmoConstants.isRotateHandle(handleId))
        {
            beginRotateState(state, handleId, rayStart, rayDir, lightScreenCenter, mouseX, mouseY);
        }
        else if (GizmoConstants.isScaleHandle(handleId))
        {
            GizmoHandle handle = GizmoHandle.byIndex(handleId);
            Vector3f axisDir = handle != null && handle.axis != null
                ? GizmoGeometryMath.axisVector(state.dragStartBasis, handle.axis)
                : camForward;

            state.dragStartMousePos = GizmoRayMath.projectMouseOnAxis(rayStart, rayDir, state.dragStartLightPos, axisDir);
            state.dragProgressActive = true;
            state.dragProgressStart.set(0F, 0F, 0F);
            state.dragProgressEnd.set(0F, 0F, 0F);
        }
    }

    /**
     * Restores the initial snapshot prior to the current gesture and ends interaction cleanly.
     */
    public static void cancelDrag(LightGizmoState state)
    {
        LightInstance selected = state.selectedLight;

        if (selected != null && state.dragging && state.dragStartLightPos != null)
        {
            selected.x = state.dragStartLightPos.x;
            selected.y = state.dragStartLightPos.y;
            selected.z = state.dragStartLightPos.z;
            selected.rx = state.dragStartRx;
            selected.ry = state.dragStartRy;
            selected.rz = state.dragStartRz;
            selected.dx = state.dragStartDx;
            selected.dy = state.dragStartDy;
            selected.dz = state.dragStartDz;
            selected.radius = state.dragStartRadius;
            selected.distance = state.dragStartDistance;
        }

        state.resetInteraction();
    }

    /**
     * Confirms the active gesture, leaving the undo state in place.
     */
    public static void commitDrag(LightGizmoState state)
    {
        state.resetInteraction();
    }

    /**
     * Updates the selected light while dragging by mouse ray + screen delta.
     */
    public static void updateDrag(
        LightGizmoState state,
        Vector3d rayStart,
        Vector3d rayDir,
        Vector3f camForward,
        Vector3f camRight,
        Vector3f camUp,
        Vector2d lightScreenCenter,
        double mouseX,
        double mouseY
    )
    {
        if (!state.dragging || state.selectedLight == null || state.activeHandle == GizmoConstants.STENCIL_NONE || state.isNumericActive())
        {
            return;
        }

        double dx = mouseX - state.lastMouseX;
        double dy = mouseY - state.lastMouseY;

        state.lastMouseX = mouseX;
        state.lastMouseY = mouseY;

        if (GizmoConstants.isTranslateHandle(state.activeHandle))
        {
            updateTranslate(state, rayStart, rayDir, camForward);
        }
        else if (GizmoConstants.isRotateHandle(state.activeHandle))
        {
            updateRotate(state, rayStart, rayDir, camForward, camRight, camUp, lightScreenCenter, mouseX, mouseY, dx, dy);
        }
        else if (GizmoConstants.isScaleHandle(state.activeHandle))
        {
            updateScale(state, rayStart, rayDir, camRight, mouseX);
        }
    }

    /**
     * Handles modal constraint switching (X / Y / Z, Shift+X/Y/Z plane, G/R/S repeat) during an active gesture.
     */
    public static void switchModalConstraint(
        LightGizmoState state,
        int targetHandle,
        Vector3d rayStart,
        Vector3d rayDir,
        Vector3f camForward,
        Vector2d lightScreenCenter,
        double mouseX,
        double mouseY
    )
    {
        if (state.selectedLight == null || !state.dragging)
        {
            return;
        }

        restoreStartValuesOnly(state);
        state.numericBuffer.setLength(0);
        beginDrag(state, targetHandle, true, rayStart, rayDir, camForward, lightScreenCenter, mouseX, mouseY);
    }

    /**
     * Applies an exact numeric buffer entry (e.g. "2.5", "-45") to the currently constrained gesture.
     */
    public static void applyNumericInput(LightGizmoState state, Vector3f camForward)
    {
        LightInstance selected = state.selectedLight;

        if (selected == null || !state.dragging)
        {
            return;
        }

        restoreStartValuesOnly(state);

        if (state.numericBuffer.length() == 0)
        {
            return;
        }

        double value;

        try
        {
            String raw = state.numericBuffer.toString();

            if (raw.equals("-") || raw.equals(".") || raw.equals("-."))
            {
                return;
            }

            value = Double.parseDouble(raw);
        }
        catch (NumberFormatException ignored)
        {
            return;
        }

        GizmoHandle handle = GizmoHandle.byIndex(state.activeHandle);

        if (handle == null)
        {
            return;
        }

        if (GizmoConstants.isTranslateHandle(state.activeHandle))
        {
            applyNumericTranslate(state, selected, handle, camForward, value);
        }
        else if (GizmoConstants.isRotateHandle(state.activeHandle))
        {
            applyNumericRotate(state, selected, handle, camForward, (float) value);
        }
        else if (GizmoConstants.isScaleHandle(state.activeHandle))
        {
            if (!selected.isSpot)
            {
                selected.radius = (float) Math.max(0.1D, state.dragStartRadius + value);
            }
            else
            {
                selected.distance = (float) Math.max(0.5D, state.dragStartDistance + value);
            }
        }
    }

    private static void snapshotStartValues(LightGizmoState state, LightInstance selected)
    {
        state.dragStartLightPos = new Vector3d(selected.x, selected.y, selected.z);
        state.dragStartQuat.set(GizmoGeometryMath.quaternionForLight(selected));
        state.dragTotalAngle = 0F;
        state.dragStartRx = selected.rx;
        state.dragStartRy = selected.ry;
        state.dragStartRz = selected.rz;
        state.dragStartDx = selected.dx;
        state.dragStartDy = selected.dy;
        state.dragStartDz = selected.dz;
        state.dragStartRadius = selected.radius;
        state.dragStartDistance = selected.distance;
    }

    private static void restoreStartValuesOnly(LightGizmoState state)
    {
        LightInstance selected = state.selectedLight;

        if (selected == null || state.dragStartLightPos == null)
        {
            return;
        }

        selected.x = state.dragStartLightPos.x;
        selected.y = state.dragStartLightPos.y;
        selected.z = state.dragStartLightPos.z;
        selected.rx = state.dragStartRx;
        selected.ry = state.dragStartRy;
        selected.rz = state.dragStartRz;
        selected.dx = state.dragStartDx;
        selected.dy = state.dragStartDy;
        selected.dz = state.dragStartDz;
        selected.radius = state.dragStartRadius;
        selected.distance = state.dragStartDistance;
        state.arcSweep = 0F;
    }

    private static void beginRotateState(
        LightGizmoState state,
        int handleId,
        Vector3d rayStart,
        Vector3d rayDir,
        Vector2d lightScreenCenter,
        double mouseX,
        double mouseY
    )
    {
        state.arcActive = true;
        state.arcSweep = 0F;

        if (handleId == GizmoConstants.STENCIL_ROTATE_X)
        {
            state.arcAxis = GizmoAxis.X;
            state.arcView = false;
        }
        else if (handleId == GizmoConstants.STENCIL_ROTATE_Y)
        {
            state.arcAxis = GizmoAxis.Y;
            state.arcView = false;
        }
        else if (handleId == GizmoConstants.STENCIL_ROTATE_Z)
        {
            state.arcAxis = GizmoAxis.Z;
            state.arcView = false;
        }
        else
        {
            state.arcAxis = GizmoAxis.Y;
            state.arcView = handleId == GizmoConstants.STENCIL_VIEW;
        }

        if (handleId == GizmoConstants.STENCIL_VIEW || handleId == GizmoConstants.STENCIL_TRACKBALL)
        {
            state.dragStartMouseAngle = screenAngleAroundCenter(mouseX, mouseY, lightScreenCenter);
            state.arcStartU = (float) state.dragStartMouseAngle;
        }
        else
        {
            state.dragStart3DAngle = GizmoRayMath.compute3DRingAngle(
                rayStart,
                rayDir,
                state.dragStartLightPos,
                state.dragStartBasis,
                state.arcAxis
            );
            state.arcStartU = (float) state.dragStart3DAngle;
        }
    }

    private static Vector3d projectTranslateHandle(
        LightGizmoState state,
        int handleId,
        Vector3d rayStart,
        Vector3d rayDir,
        Vector3f camForward
    )
    {
        GizmoHandle handle = GizmoHandle.byIndex(handleId);

        if (handle == null)
        {
            return new Vector3d(state.dragStartLightPos);
        }

        if (handle.op == GizmoHandle.Op.SCREEN)
        {
            return GizmoRayMath.projectMouseOnPlane(rayStart, rayDir, state.dragStartLightPos, camForward);
        }

        if (handle.axis != null && handle.axis2 != null)
        {
            Vector3f a = GizmoGeometryMath.axisVector(state.dragStartBasis, handle.axis);
            Vector3f b = GizmoGeometryMath.axisVector(state.dragStartBasis, handle.axis2);
            Vector3f normal = a.cross(b, new Vector3f()).normalize();

            return GizmoRayMath.projectMouseOnPlane(rayStart, rayDir, state.dragStartLightPos, normal);
        }

        if (handle.axis != null)
        {
            Vector3f axisDir = GizmoGeometryMath.axisVector(state.dragStartBasis, handle.axis);

            return GizmoRayMath.projectMouseOnAxis(rayStart, rayDir, state.dragStartLightPos, axisDir);
        }

        return new Vector3d(state.dragStartLightPos);
    }

    private static void updateTranslate(LightGizmoState state, Vector3d rayStart, Vector3d rayDir, Vector3f camForward)
    {
        Vector3d currentProj = projectTranslateHandle(state, state.activeHandle, rayStart, rayDir, camForward);

        if (currentProj == null || state.dragStartMousePos == null)
        {
            return;
        }

        double precision = state.finePrecision ? FINE_FACTOR : 1D;
        Vector3d delta = new Vector3d(currentProj).sub(state.dragStartMousePos).mul(precision);
        double nx = state.dragStartLightPos.x + delta.x;
        double ny = state.dragStartLightPos.y + delta.y;
        double nz = state.dragStartLightPos.z + delta.z;

        if (state.snapToGrid)
        {
            nx = Math.round(nx * 2D) / 2D;
            ny = Math.round(ny * 2D) / 2D;
            nz = Math.round(nz * 2D) / 2D;
        }

        state.selectedLight.x = nx;
        state.selectedLight.y = ny;
        state.selectedLight.z = nz;
    }

    private static void updateRotate(
        LightGizmoState state,
        Vector3d rayStart,
        Vector3d rayDir,
        Vector3f camForward,
        Vector3f camRight,
        Vector3f camUp,
        Vector2d lightScreenCenter,
        double mouseX,
        double mouseY,
        double dx,
        double dy
    )
    {
        LightInstance light = state.selectedLight;
        double precision = state.finePrecision ? FINE_FACTOR : 1D;

        if (state.activeHandle == GizmoConstants.STENCIL_VIEW)
        {
            double currentAngle = screenAngleAroundCenter(mouseX, mouseY, lightScreenCenter);
            double deltaDeg = GizmoRayMath.normalizeAngleDelta(currentAngle - state.dragStartMouseAngle) * precision;

            state.dragStartMouseAngle = currentAngle;
            state.dragTotalAngle += (float) deltaDeg;
            float applied = state.snapToGrid ? Math.round(state.dragTotalAngle / 15F) * 15F : state.dragTotalAngle;

            state.arcSweep = applied;
            /* +camForward points into the screen, so positive right-hand rotation matches clockwise screen drag. */
            Vector3f viewAxis = new Vector3f(camForward.x, camForward.y, camForward.z).normalize();
            Quaternionf qDelta = new Quaternionf().rotationAxis((float) Math.toRadians(applied), viewAxis.x, viewAxis.y, viewAxis.z);

            GizmoGeometryMath.applyQuaternionToLight(light, qDelta.mul(new Quaternionf(state.dragStartQuat)).normalize());
            return;
        }

        if (state.activeHandle == GizmoConstants.STENCIL_TRACKBALL)
        {
            double scale = TRACKBALL_SENSITIVITY * precision;
            Quaternionf qY = new Quaternionf().rotationAxis((float) Math.toRadians(dx * scale), camUp.x, camUp.y, camUp.z);
            Quaternionf qX = new Quaternionf().rotationAxis((float) Math.toRadians(dy * scale), camRight.x, camRight.y, camRight.z);
            Quaternionf current = GizmoGeometryMath.quaternionForLight(light);
            Quaternionf rotated = qX.mul(qY).mul(current).normalize();

            GizmoGeometryMath.applyQuaternionToLight(light, rotated);
            return;
        }

        double currentAngle = GizmoRayMath.compute3DRingAngle(rayStart, rayDir, state.dragStartLightPos, state.dragStartBasis, state.arcAxis);
        double deltaDeg = GizmoRayMath.normalizeAngleDelta(currentAngle - state.dragStart3DAngle) * precision;

        state.dragStart3DAngle = currentAngle;
        state.dragTotalAngle += (float) deltaDeg;
        float applied = state.snapToGrid ? Math.round(state.dragTotalAngle / 15F) * 15F : state.dragTotalAngle;

        state.arcSweep = applied;
        Vector3f rotAxis = state.space == GizmoSpace.GLOBAL
            ? GizmoGeometryMath.axisVector(new Matrix3f(), state.arcAxis)
            : GizmoGeometryMath.axisVector(state.dragStartBasis, state.arcAxis);
        Quaternionf qDelta = new Quaternionf().rotationAxis((float) Math.toRadians(applied), rotAxis.x, rotAxis.y, rotAxis.z);

        GizmoGeometryMath.applyQuaternionToLight(light, qDelta.mul(new Quaternionf(state.dragStartQuat)).normalize());
    }

    private static void updateScale(
        LightGizmoState state,
        Vector3d rayStart,
        Vector3d rayDir,
        Vector3f camRight,
        double mouseX
    )
    {
        LightInstance light = state.selectedLight;
        GizmoHandle handle = GizmoHandle.byIndex(state.activeHandle);
        double precision = state.finePrecision ? FINE_FACTOR : 1D;
        double signedDelta;

        if (handle == null || handle.op == GizmoHandle.Op.SCALE_ALL)
        {
            signedDelta = (mouseX - state.dragStartMouseX) * 0.05D * precision;
        }
        else
        {
            Vector3f axisDir = handle.axis != null
                ? GizmoGeometryMath.axisVector(state.dragStartBasis, handle.axis)
                : camRight;
            Vector3d currentProj = GizmoRayMath.projectMouseOnAxis(rayStart, rayDir, state.dragStartLightPos, axisDir);

            if (currentProj == null || state.dragStartMousePos == null)
            {
                return;
            }

            Vector3d deltaVec = new Vector3d(currentProj).sub(state.dragStartMousePos).mul(precision);

            signedDelta = deltaVec.dot(axisDir.x, axisDir.y, axisDir.z);

            float guideScale = 0.3F;

            state.dragProgressEnd.set(
                (float) deltaVec.x * guideScale,
                (float) deltaVec.y * guideScale,
                (float) deltaVec.z * guideScale
            );
        }

        if (!light.isSpot)
        {
            light.radius = (float) Math.max(0.1D, state.dragStartRadius + signedDelta * 2D);
        }
        else
        {
            light.distance = (float) Math.max(0.5D, state.dragStartDistance + signedDelta * 3D);
        }
    }

    private static void applyNumericTranslate(
        LightGizmoState state,
        LightInstance light,
        GizmoHandle handle,
        Vector3f camForward,
        double value
    )
    {
        Vector3f dir;

        if (handle.op == GizmoHandle.Op.SCREEN)
        {
            dir = new Vector3f(camForward).normalize();
        }
        else if (handle.axis != null)
        {
            dir = GizmoGeometryMath.axisVector(state.dragStartBasis, handle.axis);
        }
        else
        {
            return;
        }

        light.x = state.dragStartLightPos.x + dir.x * value;
        light.y = state.dragStartLightPos.y + dir.y * value;
        light.z = state.dragStartLightPos.z + dir.z * value;
    }

    private static void applyNumericRotate(
        LightGizmoState state,
        LightInstance light,
        GizmoHandle handle,
        Vector3f camForward,
        float degrees
    )
    {
        Vector3f axisDir;

        if (handle == GizmoHandle.VIEW)
        {
            axisDir = new Vector3f(camForward.x, camForward.y, camForward.z);
        }
        else if (handle.axis != null)
        {
            axisDir = GizmoGeometryMath.axisVector(state.dragStartBasis, handle.axis);
        }
        else
        {
            return;
        }

        state.arcSweep = degrees;
        GizmoGeometryMath.applyWorldAxisRotation(light, axisDir, degrees);
    }

    private static double screenAngleAroundCenter(double mouseX, double mouseY, Vector2d center)
    {
        if (center == null)
        {
            return 0D;
        }

        return Math.toDegrees(Math.atan2(mouseY - center.y, mouseX - center.x));
    }
}
