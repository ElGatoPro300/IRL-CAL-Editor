package elgatopro300.irlcal.math;

import elgatopro300.irlcal.gizmo.GizmoAxis;
import elgatopro300.irlcal.gizmo.GizmoConstants;
import elgatopro300.irlcal.gizmo.GizmoMode;
import elgatopro300.irlcal.gizmo.GizmoSettingsSnapshot;
import elgatopro300.irlcal.gizmo.GizmoSpace;
import elgatopro300.irlcal.manager.LightInstance;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * Pure Java/JOML math for gizmo distance scaling, FOV compensation, axis flip hysteresis,
 * visible ring arc computation, and local/global basis orientation. Zero Minecraft or OpenGL imports.
 */
public final class GizmoGeometryMath
{
    private static final float BASE = 1.4F;
    private static final float FIXED_DISTANCE_FACTOR = 0.5F;
    private static final float DISTANCE_FACTOR = 0.12F;
    private static final float MIN_DEPTH_RATIO = 0.25F;
    private static final float REF_HALF_FOV_TAN = (float) Math.tan(Math.toRadians(70D) * 0.5D);
    private static final float RING_FACE_ON_BIAS = 0.18F;

    private GizmoGeometryMath()
    {
    }

    /**
     * Computes uniform world-space gizmo scale matching CML 3.0 {@code GizmoSize.getScale},
     * accounting for view depth, minimum floor, and active camera FOV compensation.
     */
    public static float getScale(Matrix4fc modelView, Matrix4fc projection, GizmoSettingsSnapshot settings)
    {
        if (settings != null && !settings.keepScreenSize)
        {
            return BASE * FIXED_DISTANCE_FACTOR;
        }

        float dist = depthToCamera(modelView);
        float minFloor = settings == null ? 0.5F : settings.keepScreenSizeMin;
        float distanceFactor = dist * DISTANCE_FACTOR;
        float scale = minFloor <= 0F
            ? BASE * distanceFactor
            : BASE * Math.max(minFloor, distanceFactor);

        return scale * fovCompensation(projection);
    }

    /**
     * Scales the gizmo according to projection FOV relative to the 70-degree reference FOV.
     */
    public static float fovCompensation(Matrix4fc projection)
    {
        if (projection == null || REF_HALF_FOV_TAN <= 1.0E-6F)
        {
            return 1F;
        }

        float m11 = Math.abs(projection.m11());

        if (m11 <= 1.0E-6F)
        {
            return 1F;
        }

        float tanHalf = 1F / m11;
        float factor = tanHalf / REF_HALF_FOV_TAN;

        if (!Float.isFinite(factor) || factor < 0.25F || factor > 4F)
        {
            return 1F;
        }

        return factor;
    }

    /**
     * Computes view-depth distance along Z from model-view matrix to prevent perspective edge growth.
     */
    public static float depthToCamera(Matrix4fc modelView)
    {
        float dist = distanceToCamera(modelView);

        if (modelView == null || dist <= 0F)
        {
            return dist;
        }

        Vector3f translation = modelView.getTranslation(new Vector3f());
        float length = translation.length();

        if (length <= 1.0E-6F)
        {
            return dist;
        }

        return dist * Math.min(1F, Math.max(MIN_DEPTH_RATIO, Math.abs(translation.z) / length));
    }

    /**
     * Computes Euclidean eye-to-gizmo distance using the inverse model-view translation.
     */
    public static float distanceToCamera(Matrix4fc modelView)
    {
        if (modelView == null)
        {
            return 0F;
        }

        Matrix4f inv = new Matrix4f(modelView).invert();
        Vector4f camPos = new Vector4f(0F, 0F, 0F, 1F).mul(inv);
        float distSq = camPos.x * camPos.x + camPos.y * camPos.y + camPos.z * camPos.z;

        return distSq > 0F ? (float) Math.sqrt(distSq) : 0F;
    }

    /**
     * Flips axis sign (+1 / -1) with a deadband hysteresis to eliminate chatter at grazing angles.
     */
    public static float flipSignWithHysteresis(float camComponent, float previous, float band)
    {
        if (camComponent > band)
        {
            return 1F;
        }

        if (camComponent < -band)
        {
            return -1F;
        }

        return previous;
    }

    /**
     * Computes inner handle length factor (0.6 when rotate rings surround the handles, 1.0 otherwise).
     */
    public static float innerScale(GizmoMode mode, GizmoSettingsSnapshot settings)
    {
        return settings.isVisible(mode, GizmoMode.Element.ROTATE) ? GizmoConstants.INNER_SCALE : 1F;
    }

    /**
     * Computes the orthonormal world basis of the gizmo for the given coordinate space.
     * Matches {@link LightOrientationMath#directionFromEuler(float, float, float)} rotation order (X -> Y -> Z).
     */
    public static Matrix3f basisForLight(LightInstance light, GizmoSpace space)
    {
        Matrix3f basis = new Matrix3f();

        if (light == null || space == GizmoSpace.GLOBAL)
        {
            return basis;
        }

        float radX = (float) Math.toRadians(light.rx);
        float radY = (float) Math.toRadians(light.ry);
        float radZ = (float) Math.toRadians(light.rz);

        return basis.rotationZ(radZ).rotateY(radY).rotateX(radX);
    }

    /**
     * Returns a unit axis vector from a coordinate basis.
     */
    public static Vector3f axisVector(Matrix3f basis, GizmoAxis axis)
    {
        return basis.getColumn(axis.ordinal(), new Vector3f()).normalize();
    }

    /**
     * Returns the unit orientation {@link Quaternionf} of a light matching {@link #basisForLight}.
     */
    public static Quaternionf quaternionForLight(LightInstance light)
    {
        if (light == null)
        {
            return new Quaternionf();
        }

        return new Quaternionf().setFromNormalized(basisForLight(light, GizmoSpace.LOCAL)).normalize();
    }

    /**
     * Applies a unit {@link Quaternionf} directly to a light's Euler rotation and spot direction vector.
     */
    public static void applyQuaternionToLight(LightInstance light, Quaternionf q)
    {
        if (light == null || q == null)
        {
            return;
        }

        Matrix3f rot = new Matrix3f().rotation(new Quaternionf(q).normalize());

        setEulerFromMatrix(light, rot);
        LightOrientationMath.applyEulerToSpotDirection(light);
    }

    /**
     * Applies an incremental world-space axis-angle rotation to a spotlight and synchronizes Euler + direction.
     */
    public static void applyWorldAxisRotation(LightInstance light, Vector3f axisDir, float angleDeg)
    {
        if (light == null || axisDir == null || axisDir.lengthSquared() < 1.0E-8F)
        {
            return;
        }

        Vector3f normalized = new Vector3f(axisDir).normalize();
        Quaternionf delta = new Quaternionf().rotationAxis((float) Math.toRadians(angleDeg), normalized.x, normalized.y, normalized.z);
        Quaternionf result = delta.mul(quaternionForLight(light)).normalize();

        applyQuaternionToLight(light, result);
    }

    /**
     * Decomposes {@code Rz * Ry * Rx} column-major JOML {@link Matrix3f} back into degrees (rx, ry, rz).
     * In JOML {@code m<col><row>}: R[2][0] = m02 = -sin(ry), R[2][1] = m12 = sin(rx)*cos(ry),
     * R[2][2] = m22 = cos(rx)*cos(ry), R[1][0] = m01 = cos(ry)*sin(rz), R[0][0] = m00 = cos(ry)*cos(rz).
     */
    public static void setEulerFromMatrix(LightInstance light, Matrix3f m)
    {
        double sy = -m.m02();
        double clampedSy = Math.max(-1D, Math.min(1D, sy));
        double ry = Math.asin(clampedSy);
        double cosY = Math.cos(ry);
        double rx;
        double rz;

        if (Math.abs(cosY) > 1.0E-4D)
        {
            rx = Math.atan2(m.m12(), m.m22());
            rz = Math.atan2(m.m01(), m.m00());
        }
        else
        {
            rx = Math.atan2(-m.m21(), m.m11());
            rz = 0D;
        }

        light.rx = (float) Math.toDegrees(rx);
        light.ry = (float) Math.toDegrees(ry);
        light.rz = (float) Math.toDegrees(rz);
    }

    /**
     * Computes visible start and sweep degrees for a rotation ring facing the camera in gizmo-local space,
     * matching CML 3.0 {@code GizmoRings#visibleArc}.
     */
    public static void visibleArc(Vector3f localCamPos, GizmoAxis axis, GizmoSettingsSnapshot settings, Vector2f out)
    {
        if (settings != null && settings.fullRotationRings)
        {
            out.set(0F, 360F);
            return;
        }

        if (settings != null && !settings.flipAxes)
        {
            out.set(0F, 180F);
            return;
        }

        Vector3f cam = new Vector3f(localCamPos);
        Quaternionf rot = new Quaternionf();

        if (axis == GizmoAxis.X)
        {
            rot.rotationZ((float) (Math.PI / 2D));
        }
        else if (axis == GizmoAxis.Z)
        {
            rot.rotationX((float) (Math.PI / 2D));
        }

        rot.conjugate().transform(cam);

        float length = cam.length();
        float bias = length > 1.0E-6F ? RING_FACE_ON_BIAS * (cam.y * cam.y) / length : 0F;
        float inPlane = (float) Math.hypot(cam.x, cam.z);

        if (inPlane <= bias || length <= 1.0E-6F)
        {
            out.set(0F, 360F);
            return;
        }

        double center = Math.atan2(cam.z, cam.x);
        double halfSweep = Math.acos(-bias / inPlane);
        float start = (float) Math.toDegrees(center - halfSweep);

        out.set((start % 360F + 360F) % 360F, (float) Math.toDegrees(2D * halfSweep));
    }

    /**
     * Checks whether a ring angle in degrees falls within the visible arc range {@code (startDeg, sweepDeg)}.
     */
    public static boolean isAngleInArc(float deg, float startDeg, float sweepDeg)
    {
        if (sweepDeg >= 359.9F)
        {
            return true;
        }

        float delta = ((deg - startDeg) % 360F + 360F) % 360F;

        return delta <= sweepDeg;
    }
}
